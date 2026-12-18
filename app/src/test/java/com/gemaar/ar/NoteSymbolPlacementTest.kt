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
    fun `slenthem places the symbol above the played bar`() {
        // Slenthem 7 bilah: pusat diukur dari mesh.
        val centers = floatArrayOf(
            -0.322f, -0.217f, -0.112f, -0.006f, 0.099f, 0.204f, 0.310f,
        )
        val width = 0.8447165f
        val left = NoteSymbolPlacement.targetFor("slenthem", 0, scale)!!
        val middle = NoteSymbolPlacement.targetFor("slenthem", 3, scale)!!
        val right = NoteSymbolPlacement.targetFor("slenthem", 6, scale)!!
        assertTrue(left.x < middle.x)
        assertTrue(middle.x < right.x)
        assertEquals(centers[0] * (scale / width), left.x, 0.0001f)
        assertEquals(centers[3] * (scale / width), middle.x, 0.0001f)
        assertEquals(centers[6] * (scale / width), right.x, 0.0001f)
        assertEquals(0f, middle.z, 0.0001f)
        assertTrue(left.y > 0.680f * scale)
        assertTrue(right.y > 0.680f * scale)
    }

    @Test
    fun `out of range slenthem index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("slenthem", 7, scale))
        assertNull(NoteSymbolPlacement.targetFor("slenthem", -1, scale))
    }

    @Test
    fun `non mapped instruments have no symbol in the pilot yet`() {
        listOf(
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
