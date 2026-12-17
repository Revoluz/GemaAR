package com.gemaar.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CreditCatalogTest {
    @Test
    fun `catalog only contains models and audio`() {
        assertEquals(
            setOf(CreditCategory.MODEL_3D, CreditCategory.AUDIO),
            CreditCatalog.entries.map { it.category }.toSet(),
        )
    }

    @Test
    fun `every entry has name creator and license`() {
        CreditCatalog.entries.forEach { entry ->
            assertTrue("name empty", entry.name.isNotBlank())
            assertTrue("creator empty for ${entry.name}", entry.creator.isNotBlank())
            assertTrue("license empty for ${entry.name}", entry.license.isNotBlank())
        }
    }

    @Test
    fun `required models and audio are listed`() {
        val names = CreditCatalog.entries.map { it.name }
        listOf(
            "GAMELAN JAWA",
            "Angklung",
            "Talempong",
            "Musical Symbols / Notes",
            "CDM Gamelan Sample Library",
            "Angklung Sound",
        ).forEach { assertTrue("missing $it", it in names) }
    }

    @Test
    fun `model authors and licenses are final`() {
        val angklung = CreditCatalog.entries.first { it.name == "Angklung" }
        val talempong = CreditCatalog.entries.first { it.name == "Talempong" }
        assertEquals("Muhamad Ardyan Yulianto", angklung.creator)
        assertEquals("CC BY 4.0", angklung.license)
        assertEquals("Ahmad Fadhil Fanani", talempong.creator)
        assertEquals("CC BY 4.0", talempong.license)
        assertTrue(angklung.source.contains("cgntm6891"))
        assertTrue(talempong.source.contains("cgntm6891"))
    }

    @Test
    fun `external entries have a source`() {
        CreditCatalog.entries
            .filter { it.license != "Aset proyek" }
            .forEach { assertTrue("source empty for ${it.name}", it.source.isNotBlank()) }
    }

    @Test
    fun `entries are unique`() {
        val keys = CreditCatalog.entries.map { it.name to it.category }
        assertEquals(keys.size, keys.toSet().size)
        assertFalse(CreditCatalog.entries.isEmpty())
    }
}
