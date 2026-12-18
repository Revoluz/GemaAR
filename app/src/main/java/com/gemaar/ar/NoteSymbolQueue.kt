package com.gemaar.ar

/** Satu simbol nada yang sedang tampil di atas bagian alat (F-10). */
data class ActiveNoteSymbol(
    val id: Int,
    val modelIndex: Int,
    val target: NoteSymbolTarget,
)

/**
 * Antrean simbol nada aktif (F-10).
 *
 * Aturan batas node dan giliran tiga simbol dipisah dari `ArController` supaya
 * bisa diuji tanpa perangkat/ARCore (T006): 20 nada cepat tidak boleh
 * menumpuk lebih dari [NoteSymbolPlacement.MAX_ACTIVE] node.
 */
object NoteSymbolQueue {
    /**
     * Tambah satu simbol baru; simbol tertua dibuang bila melebihi [maxActive].
     *
     * @param sequence nomor urut nada, dipakai memilih simbol bergiliran.
     * @param modelCount jumlah GLB simbol yang tersedia.
     */
    fun push(
        current: List<ActiveNoteSymbol>,
        id: Int,
        target: NoteSymbolTarget,
        sequence: Int,
        modelCount: Int,
        maxActive: Int = NoteSymbolPlacement.MAX_ACTIVE,
    ): List<ActiveNoteSymbol> {
        if (modelCount <= 0 || maxActive <= 0) return current
        val modelIndex = sequence % modelCount
        return (current + ActiveNoteSymbol(id, modelIndex, target)).takeLast(maxActive)
    }

    /** Buang satu simbol, mis. saat model simbolnya gagal dimuat. */
    fun remove(current: List<ActiveNoteSymbol>, id: Int): List<ActiveNoteSymbol> =
        current.filterNot { it.id == id }
}
