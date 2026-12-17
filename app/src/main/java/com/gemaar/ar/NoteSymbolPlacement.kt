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
 * **Pilot saat ini: Saron.** Alat lain belum dipetakan (handoff):
 * Slenthem, Gender Barung, Bonang, Gong & Kempul, Kendang, Angklung.
 * Talempong tidak punya audio sehingga tidak punya simbol.
 *
 * Cara menambah alat (lihat plan.md bagian Pilot & handoff):
 * 1. Hitung pusat bagian x/z dari `InstrumentTapMap` / `NoteIndex`.
 * 2. Tambahkan rasio tinggi modelnya (tinggi / dimensi terbesar).
 * 3. Kembalikan [NoteSymbolTarget] dengan y di atas bagian + tinggi simbol.
 */
object NoteSymbolPlacement {
    const val SYMBOL_SIZE_RATIO = 0.22f
    const val RISE_RATIO = 0.35f
    const val LIFETIME_MS = 1_000L
    const val MAX_ACTIVE = 8

    private const val SYMBOL_MARGIN_RATIO = 0.02f
    private const val SARON_HEIGHT_RATIO = 0.343f

    fun symbolSize(modelScale: Float): Float = modelScale * SYMBOL_SIZE_RATIO

    fun riseDistance(modelScale: Float): Float = symbolSize(modelScale) * RISE_RATIO

    fun targetFor(
        instrumentId: String,
        noteIndex: Int,
        modelScale: Float,
    ): NoteSymbolTarget? {
        if (instrumentId != "saron") return null
        val x = NoteIndex.markerLocalCenterX(noteIndex, modelScale) ?: return null
        val size = symbolSize(modelScale)
        val topY = SARON_HEIGHT_RATIO * modelScale
        val y = topY + size * 0.5f + modelScale * SYMBOL_MARGIN_RATIO
        return NoteSymbolTarget(x = x, y = y, z = 0f)
    }
}
