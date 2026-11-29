package com.gemaar.data

/** Kelompok yang ditampilkan di panel Kredit & Lisensi. */
enum class CreditCategory {
    MODEL_3D,
    AUDIO,
}

/**
 * Satu aset yang dipakai aplikasi dan lisensinya.
 *
 * Panel kredit hanya memuat model 3D dan audio; font, ilustrasi AI, dan
 * pustaka perangkat lunak tidak ditampilkan (keputusan F-09).
 */
data class CreditEntry(
    val name: String,
    val creator: String,
    val license: String,
    val source: String,
    val category: CreditCategory,
)
