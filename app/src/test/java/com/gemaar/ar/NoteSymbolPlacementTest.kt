package com.gemaar.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteSymbolPlacementTest {
    private val scale = 0.1932f

    @Test
    fun `saron places the symbol above the played bar`() {
        val left = NoteSymbolPlacement.targetFor("saron", 0, scale)
        val middle = NoteSymbolPlacement.targetFor("saron", 3, scale)
        val right = NoteSymbolPlacement.targetFor("saron", 6, scale)
        assertNotNull(left)
        assertNotNull(middle)
        assertNotNull(right)
        assertTrue(left!!.x < middle!!.x)
        assertTrue(middle.x < right!!.x)
        assertEquals(0f, left.z, 0.0001f)
        assertTrue(left.y > 0.343f * scale)
    }

    @Test
    fun `non saron instruments are not mapped in the pilot yet`() {
        listOf(
            "slenthem",
            "gender_barung",
            "bonang",
            "gong_kempul",
            "kendang",
            "angklung",
            "talempong",
        ).forEach { id ->
            assertNull("belum dipetakan: $id", NoteSymbolPlacement.targetFor(id, 0, scale))
        }
    }

    @Test
    fun `out of range saron index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("saron", 99, scale))
        assertNull(NoteSymbolPlacement.targetFor("saron", -1, scale))
    }
}
