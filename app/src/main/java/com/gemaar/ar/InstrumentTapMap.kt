package com.gemaar.ar

import kotlin.math.abs

/**
 * Pemetaan tap model ke indeks di `InstrumentAudio.allNotes`.
 *
 * Pusat bilah/gong diukur dari mesh GLB (satuan model, sebelum `scaleToUnits`).
 * SceneView men-scale model dengan `units / dimensiTerbesar`, jadi pusat di
 * ruang marker = `pusatModel * (modelScale / dimensiModel)`.
 *
 * Memakai pusat terdekat — bukan membagi lebar model rata — karena jarak antar
 * bilah tidak selalu sama dan pembagian rata membuat tap bilah 5 berbunyi 4.
 *
 * Bonang tetap dua baris: sumbu X = kolom, sumbu Z = baris.
 */
object InstrumentTapMap {
    // Slenthem: 7 bilah, lebar model 0,8447165 m.
    private val SLENTHEM_CENTERS = floatArrayOf(
        -0.322f, -0.217f, -0.112f, -0.006f, 0.099f, 0.204f, 0.310f,
    )
    private const val SLENTHEM_MODEL_WIDTH = 0.8447165f

    // Gender Barung: 14 bilah satu deret, lebar model 1,444458 m.
    // Bilah pertama ada di -0,629; 0,688 adalah ornamen kuningan ujung kanan,
    // bukan bilah (dulu ikut terpakai sehingga 7h jatuh di luar logam).
    private val GENDER_CENTERS = floatArrayOf(
        -0.629f, -0.535f, -0.441f, -0.347f, -0.253f, -0.159f, -0.065f,
        0.029f, 0.123f, 0.217f, 0.311f, 0.406f, 0.500f, 0.594f,
    )
    private const val GENDER_MODEL_WIDTH = 1.444458f

    // Gong & Kempul: 9 gong, lebar model 2,5320467 m.
    // Kiri ke kanan: Gong Ageng, Kempul 1–7, Suwukan.
    private val GONG_CENTERS = floatArrayOf(
        -1.100f, -0.720f, -0.443f, -0.180f, 0.018f,
        0.180f, 0.454f, 0.656f, 1.042f,
    )
    private const val GONG_MODEL_WIDTH = 2.5320467f

    private fun column(x: Float, halfWidth: Float, count: Int): Int {
        if (count <= 1) return 0
        val fraction = ((x + halfWidth) / (halfWidth * 2f)).coerceIn(0f, 1f)
        return (fraction * count).toInt().coerceIn(0, count - 1)
    }

    /**
     * Baris kontrol Bonang sekarang: atas 1h–6h, bawah 1–6.
     * Di model, +Z adalah baris depan (nada bawah), -Z baris belakang
     * (nada atas), jadi indeks baris dibalik agar tap 3D tidak berubah.
     */
    private fun bonangRow(z: Float): Int = if (z >= 0f) 1 else 0

    private fun nearestCenter(x: Float, centers: FloatArray, scale: Float): Int {
        var bestIndex = 0
        var bestDistance = Float.MAX_VALUE
        for (index in centers.indices) {
            val distance = abs(x - centers[index] * scale)
            if (distance < bestDistance) {
                bestDistance = distance
                bestIndex = index
            }
        }
        return bestIndex
    }

    private fun measuredCenterX(
        centers: FloatArray,
        modelWidth: Float,
        noteIndex: Int,
        modelScale: Float,
    ): Float? {
        if (noteIndex !in centers.indices) return null
        return centers[noteIndex] * (modelScale / modelWidth)
    }

    /**
     * Pusat X lokal marker untuk satu bagian yang bisa dimainkan (F-10).
     *
     * @return null bila alat belum dipetakan atau [noteIndex] di luar jangkauan.
     */
    fun markerLocalCenterX(
        instrumentId: String,
        noteIndex: Int,
        modelScale: Float,
    ): Float? = when (instrumentId) {
        "slenthem" -> measuredCenterX(
            SLENTHEM_CENTERS,
            SLENTHEM_MODEL_WIDTH,
            noteIndex,
            modelScale,
        )
        "gender_barung" -> measuredCenterX(
            GENDER_CENTERS,
            GENDER_MODEL_WIDTH,
            noteIndex,
            modelScale,
        )
        else -> null
    }

    fun noteIndexFor(
        instrumentId: String,
        x: Float,
        z: Float,
        modelScale: Float,
    ): Int = when (instrumentId) {
        "saron" -> NoteIndex.forMarkerLocalX(x, modelScale)
        "slenthem" -> nearestCenter(
            x,
            SLENTHEM_CENTERS,
            modelScale / SLENTHEM_MODEL_WIDTH,
        )
        "bonang" -> {
            val columns = 6
            val row = bonangRow(z)
            row * columns + column(x, 0.25f * (modelScale / 0.5f), columns)
        }
        "gender_barung" -> nearestCenter(
            x,
            GENDER_CENTERS,
            modelScale / GENDER_MODEL_WIDTH,
        )
        "gong_kempul" -> nearestCenter(
            x,
            GONG_CENTERS,
            modelScale / GONG_MODEL_WIDTH,
        )
        "kendang" -> column(x, 0.15f * (modelScale / 0.3f), 7)
        // Model Angklung 3 unit; tap model memakai nada pertama. Pemilihan nada
        // lengkap lewat note bar 8 nada.
        "angklung" -> 0
        else -> 0
    }
}
