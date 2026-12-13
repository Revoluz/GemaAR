package com.gemaar.data

/**
 * Marker/AR display helpers.
 *
 * Models are stored in real-world meters. For the MVP we normalize each model
 * so its largest dimension fits on a small marker.
 */
object ModelScale {
    const val DEFAULT_TARGET_METERS = 0.5f

    /** Lebar marker cetak (21 cm). */
    const val FIT_TO_MARKER_METERS = 0.21f

    /**
     * Pengali skala tampilan AR. `0,8` = 20% lebih kecil dari fit-to-marker.
     * Ubah satu nilai ini untuk menyetel ukuran semua alat.
     */
    const val MODEL_SCALE_MULTIPLIER = 0.8f

    /** Skala seragam semua alat di AR: 0,21 m × 0,8 = 0,168 m. */
    const val AR_TARGET_METERS = FIT_TO_MARKER_METERS * MODEL_SCALE_MULTIPLIER

    /**
     * Alat yang tampil 10% lebih besar dari target seragam. Saron, Bonang,
     * Gong & Kempul, dan Gender Barung terasa lebih kecil karena proporsinya
     * memanjang di marker.
     */
    private val LARGER_INSTRUMENTS = setOf(
        "saron",
        "bonang",
        "gong_kempul",
        "gender_barung",
    )
    const val LARGER_INSTRUMENT_MULTIPLIER = 1.15f

    /** Skala AR untuk alat tertentu: target seragam × pengali khusus. */
    fun arTargetMeters(instrumentId: String): Float =
        AR_TARGET_METERS *
            if (instrumentId in LARGER_INSTRUMENTS) LARGER_INSTRUMENT_MULTIPLIER else 1f

    fun factorFor(
        modelMaxMeters: Float,
        targetMeters: Float = DEFAULT_TARGET_METERS,
    ): Float {
        if (modelMaxMeters <= 0f || targetMeters <= 0f) return 1f
        return targetMeters / modelMaxMeters
    }
}
