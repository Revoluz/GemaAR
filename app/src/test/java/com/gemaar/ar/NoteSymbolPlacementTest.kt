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
    fun `gender barung places the symbol above the played bar`() {
        // Gender Barung 14 bilah satu deret: pusat diukur dari mesh.
        val centers = floatArrayOf(
            -0.629f, -0.535f, -0.441f, -0.347f, -0.253f, -0.159f, -0.065f,
            0.029f, 0.123f, 0.217f, 0.311f, 0.406f, 0.500f, 0.594f,
        )
        val width = 1.444458f
        var previousX = Float.NEGATIVE_INFINITY
        centers.forEachIndexed { index, center ->
            val target = NoteSymbolPlacement.targetFor("gender_barung", index, scale)!!
            assertEquals(center * (scale / width), target.x, 0.0001f)
            assertTrue(target.x > previousX)
            assertEquals(0f, target.z, 0.0001f)
            assertTrue(target.y > 0.398f * scale)
            previousX = target.x
        }
    }

    @Test
    fun `out of range gender barung index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("gender_barung", 14, scale))
        assertNull(NoteSymbolPlacement.targetFor("gender_barung", -1, scale))
    }

    @Test
    fun `bonang places the symbol above the played pencon in both rows`() {
        // 0-5 = 1h-6h (belakang, z < 0), 6-11 = 1-6 (depan, z > 0).
        val backCenters = floatArrayOf(
            -0.7088f, -0.4286f, -0.1220f, 0.1220f, 0.4286f, 0.7088f,
        )
        val frontCenters = floatArrayOf(
            -0.7029f, -0.4218f, -0.1231f, 0.1231f, 0.4218f, 0.7029f,
        )
        val width = 1.7906f
        val factor = scale / width

        backCenters.forEachIndexed { column, center ->
            val target = NoteSymbolPlacement.targetFor("bonang", column, scale)!!
            assertEquals(center * factor, target.x, 0.0001f)
            assertEquals(-0.1106f * factor, target.z, 0.0001f)
            assertTrue(target.y > 0.307f * scale)
        }
        frontCenters.forEachIndexed { column, center ->
            val target = NoteSymbolPlacement.targetFor("bonang", 6 + column, scale)!!
            assertEquals(center * factor, target.x, 0.0001f)
            assertEquals(0.1238f * factor, target.z, 0.0001f)
            assertTrue(target.y > 0.307f * scale)
        }
        // Baris belakang di belakang (-Z), baris depan di depan (+Z).
        assertTrue(
            NoteSymbolPlacement.targetFor("bonang", 0, scale)!!.z <
                NoteSymbolPlacement.targetFor("bonang", 6, scale)!!.z,
        )
        // Kolom 1-6 naik dari kiri ke kanan di tiap baris.
        assertTrue(
            NoteSymbolPlacement.targetFor("bonang", 0, scale)!!.x <
                NoteSymbolPlacement.targetFor("bonang", 5, scale)!!.x,
        )
        assertTrue(
            NoteSymbolPlacement.targetFor("bonang", 6, scale)!!.x <
                NoteSymbolPlacement.targetFor("bonang", 11, scale)!!.x,
        )
    }

    @Test
    fun `out of range bonang index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("bonang", 12, scale))
        assertNull(NoteSymbolPlacement.targetFor("bonang", -1, scale))
    }

    @Test
    fun `gong kempul places the symbol above the played gong`() {
        // Urutan allNotes = urutan kiri ke kanan: Gong Ageng, K1-K7, Suwukan.
        val centers = floatArrayOf(
            -1.100f, -0.720f, -0.443f, -0.180f, 0.018f,
            0.180f, 0.454f, 0.656f, 1.042f,
        )
        val width = 2.5320467f
        val factor = scale / width
        var previousX = Float.NEGATIVE_INFINITY
        centers.forEachIndexed { index, center ->
            val target = NoteSymbolPlacement.targetFor("gong_kempul", index, scale)!!
            assertEquals(center * factor, target.x, 0.0001f)
            assertEquals(0f, target.z, 0.0001f)
            assertTrue(target.y > 0.577f * scale)
            assertTrue(target.x > previousX)
            previousX = target.x
        }
    }

    @Test
    fun `out of range gong kempul index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("gong_kempul", 9, scale))
        assertNull(NoteSymbolPlacement.targetFor("gong_kempul", -1, scale))
    }

    @Test
    fun `kendang places the symbol on the played side`() {
        // Pad 0-2 kiri, 3 tengah, 4-6 kanan.
        val left = NoteSymbolPlacement.targetFor("kendang", 0, scale)!!
        val center = NoteSymbolPlacement.targetFor("kendang", 3, scale)!!
        val right = NoteSymbolPlacement.targetFor("kendang", 6, scale)!!
        assertEquals(-0.25f * scale, left.x, 0.0001f)
        assertEquals(0f, center.x, 0.0001f)
        assertEquals(0.25f * scale, right.x, 0.0001f)
        assertEquals(0f, left.z, 0.0001f)
        assertTrue(left.y > 0.789f * scale)
        // Semua pad di sisi yang sama memakai titik yang sama.
        listOf(1, 2).forEach { index ->
            assertEquals(
                left.x,
                NoteSymbolPlacement.targetFor("kendang", index, scale)!!.x,
                0.0001f,
            )
        }
        listOf(4, 5).forEach { index ->
            assertEquals(
                right.x,
                NoteSymbolPlacement.targetFor("kendang", index, scale)!!.x,
                0.0001f,
            )
        }
    }

    @Test
    fun `out of range kendang index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("kendang", 7, scale))
        assertNull(NoteSymbolPlacement.targetFor("kendang", -1, scale))
    }

    @Test
    fun `angklung places every note above the model center`() {
        (0 until 8).forEach { index ->
            val target = NoteSymbolPlacement.targetFor("angklung", index, scale)!!
            assertEquals(0f, target.x, 0.0001f)
            assertEquals(0f, target.z, 0.0001f)
            assertTrue(target.y > 1.000f * scale)
        }
    }

    @Test
    fun `out of range angklung index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("angklung", 8, scale))
        assertNull(NoteSymbolPlacement.targetFor("angklung", -1, scale))
    }

    @Test
    fun `talempong has no symbol because it has no audio`() {
        assertNull(NoteSymbolPlacement.targetFor("talempong", 0, scale))
    }

    @Test
    fun `out of range saron index has no symbol`() {
        assertNull(NoteSymbolPlacement.targetFor("saron", 99, scale))
        assertNull(NoteSymbolPlacement.targetFor("saron", -1, scale))
    }
}
