package com.gemaar.data

/**
 * Daftar kredit yang ditampilkan di aplikasi.
 *
 * Sumber hukum tetap `CREDITS.md` dan `app/src/main/assets/audio/NOTICE.md`.
 * Daftar ini sengaja hanya memuat model 3D dan audio.
 */
object CreditCatalog {
    const val AI_ASSET_NOTE =
        "Ikon dan ilustrasi dibuat dengan AI untuk tim GemaAR."

    val entries: List<CreditEntry> = listOf(
        CreditEntry(
            name = "GAMELAN JAWA",
            creator = "eventdesignws",
            license = "CC BY 4.0",
            source = "https://skfb.ly/pzsLX",
            category = CreditCategory.MODEL_3D,
        ),
        CreditEntry(
            name = "Angklung",
            creator = "Muhamad Ardyan Yulianto",
            license = "CC BY 4.0",
            source = "Referensi tutorial: CGNTM — " +
                "https://www.youtube.com/@cgntm6891",
            category = CreditCategory.MODEL_3D,
        ),
        CreditEntry(
            name = "Talempong",
            creator = "Ahmad Fadhil Fanani",
            license = "CC BY 4.0",
            source = "Referensi tutorial: CGNTM — " +
                "https://www.youtube.com/@cgntm6891",
            category = CreditCategory.MODEL_3D,
        ),
        CreditEntry(
            name = "Musical Symbols / Notes",
            creator = "assetfactory",
            license = "Free Standard",
            source = "https://sketchfab.com/3d-models/" +
                "musical-symbols-notes-21650103fd294ba8b84cf0e91a9c23e4",
            category = CreditCategory.MODEL_3D,
        ),
        CreditEntry(
            name = "Marker AR GemaAR",
            creator = "Tim GemaAR",
            license = "Aset proyek",
            source = "",
            category = CreditCategory.MODEL_3D,
        ),
        CreditEntry(
            name = "CDM Gamelan Sample Library",
            creator = "Digitopia / Casa da Música",
            license = "Artistic License 2.0",
            source = "https://github.com/Digitopia/CDM-GAMELAN-SAMPLE-LIBRARY",
            category = CreditCategory.AUDIO,
        ),
        CreditEntry(
            name = "Angklung Sound",
            creator = "Freddie I. Hofman",
            license = "Public Domain Mark 1.0",
            source = "https://archive.org/details/angklung_Sdo1",
            category = CreditCategory.AUDIO,
        ),
    )

    fun forCategory(category: CreditCategory): List<CreditEntry> =
        entries.filter { it.category == category }
}
