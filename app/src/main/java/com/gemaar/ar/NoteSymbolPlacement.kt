package com.gemaar.ar

/**
 * Pemicu nada dari UI ke controller AR (F-10).
 *
 * [token] naik setiap kali nada dipicu supaya nada yang sama tetap memunculkan
 * simbol baru. [noteIndex] adalah indeks nada di `InstrumentAudio.allNotes`.
 */
data class NotePlayEvent(
    val token: Int = 0,
    val noteIndex: Int = 0,
)

/** Posisi lokal marker untuk satu simbol nada. */
data class NoteSymbolTarget(
    val x: Float,
    val y: Float,
    val z: Float,
)

/**
 * Menentukan posisi simbol nada di atas bagian alat yang dimainkan (F-10).
 *
 * **Pilot: Saron.** Sudah dipetakan: Slenthem, Gender Barung, Bonang,
 * Gong & Kempul, Kendang, Angklung. Talempong tidak punya audio sehingga
 * tidak punya simbol.
 *
 * Cara menambah alat (lihat plan.md bagian Pilot & handoff):
 * 1. Hitung pusat bagian x/z dari `InstrumentTapMap` / `NoteIndex`.
 * 2. Tambahkan rasio tinggi modelnya (tinggi / dimensi terbesar).
 * 3. Kembalikan [NoteSymbolTarget] dengan y di atas bagian + tinggi simbol.
 */
object NoteSymbolPlacement {
    const val SYMBOL_SIZE_RATIO = 0.14f
    const val RISE_RATIO = 1.8f
    const val LIFETIME_MS = 1_500L
    const val MAX_ACTIVE = 8

    private const val SYMBOL_MARGIN_RATIO = 0.08f
    private const val SARON_HEIGHT_RATIO = 0.343f
    private const val SLENTHEM_HEIGHT_RATIO = 0.680f
    private const val GENDER_HEIGHT_RATIO = 0.398f
    private const val BONANG_HEIGHT_RATIO = 0.307f
    private const val GONG_HEIGHT_RATIO = 0.577f
    private const val KENDANG_HEIGHT_RATIO = 0.789f
    private const val ANGKLUNG_HEIGHT_RATIO = 1.000f

    fun symbolSize(modelScale: Float): Float = modelScale * SYMBOL_SIZE_RATIO

    fun riseDistance(modelScale: Float): Float = symbolSize(modelScale) * RISE_RATIO

    fun targetFor(
        instrumentId: String,
        noteIndex: Int,
        modelScale: Float,
        modelTopY: Float? = null,
    ): NoteSymbolTarget? {
        val heightRatio = when (instrumentId) {
            "saron" -> SARON_HEIGHT_RATIO
            "slenthem" -> SLENTHEM_HEIGHT_RATIO
            "gender_barung" -> GENDER_HEIGHT_RATIO
            "bonang" -> BONANG_HEIGHT_RATIO
            "gong_kempul" -> GONG_HEIGHT_RATIO
            "kendang" -> KENDANG_HEIGHT_RATIO
            "angklung" -> ANGKLUNG_HEIGHT_RATIO
            else -> return null
        }
        val center = when (instrumentId) {
            "saron" -> NoteIndex.markerLocalCenterX(noteIndex, modelScale)
                ?.let { PartCenter(it, 0f) }
            else -> InstrumentTapMap.markerLocalCenter(
                instrumentId,
                noteIndex,
                modelScale,
            )
        } ?: return null
        val size = symbolSize(modelScale)
        // Utamakan tinggi model sebenarnya dari node; rasio hanya fallback.
        val topY = modelTopY ?: (heightRatio * modelScale)
        val y = topY + size * 0.5f + modelScale * SYMBOL_MARGIN_RATIO
        return NoteSymbolTarget(x = center.x, y = y, z = center.z)
    }
}
