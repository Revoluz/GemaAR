package com.gemaar.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InstrumentTapMapTest {
    private val slenthemScale = 0.3f / 0.8447165f
    private val genderScale = 0.5f / 1.444458f
    private val gongScale = 0.5f / 2.5320467f

    @Test
    fun `slenthem taps hit the measured bar centers`() {
        val centers = floatArrayOf(
            -0.322f, -0.217f, -0.112f, -0.006f, 0.099f, 0.204f, 0.310f,
        )
        centers.forEachIndexed { index, center ->
            assertEquals(
                index,
                InstrumentTapMap.noteIndexFor(
                    "slenthem",
                    center * slenthemScale,
                    0f,
                    0.3f,
                ),
            )
        }
    }

    @Test
    fun `slenthem chooses the nearest bar at the boundary`() {
        // Batas antara bilah 4 dan 5 ada di x = 0,0465 * scale.
        val boundary = 0.0465f * slenthemScale
        assertEquals(
            3,
            InstrumentTapMap.noteIndexFor("slenthem", boundary - 0.004f, 0f, 0.3f),
        )
        assertEquals(
            4,
            InstrumentTapMap.noteIndexFor("slenthem", boundary + 0.004f, 0f, 0.3f),
        )
    }

    @Test
    fun `bonang maps the front row to low notes and back row to high notes`() {
        // allNotes: 0–5 = 1h–6h (atas), 6–11 = 1–6 (bawah).
        // +Z = baris depan model = nada bawah.
        assertEquals(6, InstrumentTapMap.noteIndexFor("bonang", -0.25f, 0.05f, 0.5f))
        assertEquals(11, InstrumentTapMap.noteIndexFor("bonang", 0.25f, 0.05f, 0.5f))
        // -Z = baris belakang model = nada atas.
        assertEquals(0, InstrumentTapMap.noteIndexFor("bonang", -0.25f, -0.05f, 0.5f))
        assertEquals(5, InstrumentTapMap.noteIndexFor("bonang", 0.25f, -0.05f, 0.5f))
    }

    @Test
    fun `gender taps hit all fourteen bar centers in one row`() {
        val centers = floatArrayOf(
            -0.629f, -0.535f, -0.441f, -0.347f, -0.253f, -0.159f, -0.065f,
            0.029f, 0.123f, 0.217f, 0.311f, 0.406f, 0.500f, 0.594f,
        )
        centers.forEachIndexed { index, center ->
            assertEquals(
                index,
                InstrumentTapMap.noteIndexFor(
                    "gender_barung",
                    center * genderScale,
                    0f,
                    0.5f,
                ),
            )
        }
    }

    @Test
    fun `gender 1h maps to the eighth bar and 7h stays on the last bar`() {
        val eighthBar = 0.029f * genderScale
        val lastBar = 0.594f * genderScale
        val rightOrnament = 0.688f * genderScale

        assertEquals(
            7,
            InstrumentTapMap.noteIndexFor("gender_barung", eighthBar, 0f, 0.5f),
        )
        assertEquals(
            13,
            InstrumentTapMap.noteIndexFor("gender_barung", lastBar, 0f, 0.5f),
        )
        // Ornamen ujung kanan bukan bilah; tap terdekat tetap bilah 14.
        assertEquals(
            13,
            InstrumentTapMap.noteIndexFor("gender_barung", rightOrnament, 0f, 0.5f),
        )
    }

    @Test
    fun `gong taps hit all nine measured gongs`() {
        val centers = floatArrayOf(
            -1.100f, -0.720f, -0.443f, -0.180f, 0.018f,
            0.180f, 0.454f, 0.656f, 1.042f,
        )
        centers.forEachIndexed { index, center ->
            assertEquals(
                index,
                InstrumentTapMap.noteIndexFor(
                    "gong_kempul",
                    center * gongScale,
                    0f,
                    0.5f,
                ),
            )
        }
    }

    @Test
    fun `angklung model tap plays the first note`() {
        assertEquals(0, InstrumentTapMap.noteIndexFor("angklung", 0f, 0f, 0.5f))
        assertEquals(0, InstrumentTapMap.noteIndexFor("angklung", 0.2f, 0.1f, 0.5f))
    }

    @Test
    fun `kendang maps seven pads`() {
        assertEquals(0, InstrumentTapMap.noteIndexFor("kendang", -0.15f, 0f, 0.3f))
        assertEquals(6, InstrumentTapMap.noteIndexFor("kendang", 0.15f, 0f, 0.3f))
    }

    @Test
    fun `slenthem marker local centers follow measured bars`() {
        val centers = floatArrayOf(
            -0.322f, -0.217f, -0.112f, -0.006f, 0.099f, 0.204f, 0.310f,
        )
        val scale = 0.3f
        val width = 0.8447165f
        centers.forEachIndexed { index, center ->
            assertEquals(
                center * (scale / width),
                InstrumentTapMap.markerLocalCenterX("slenthem", index, scale)!!,
                0.0001f,
            )
        }
        assertEquals(
            centers[0] * (0.5f / width),
            InstrumentTapMap.markerLocalCenterX("slenthem", 0, 0.5f)!!,
            0.0001f,
        )
        assertNull(InstrumentTapMap.markerLocalCenterX("slenthem", 7, scale))
        assertNull(InstrumentTapMap.markerLocalCenterX("slenthem", -1, scale))
        assertNull(InstrumentTapMap.markerLocalCenterX("saron", 0, scale))
    }

    @Test
    fun `gender barung marker local centers follow measured bars`() {
        val centers = floatArrayOf(
            -0.629f, -0.535f, -0.441f, -0.347f, -0.253f, -0.159f, -0.065f,
            0.029f, 0.123f, 0.217f, 0.311f, 0.406f, 0.500f, 0.594f,
        )
        val width = 1.444458f
        centers.forEachIndexed { index, center ->
            assertEquals(
                center * (0.5f / width),
                InstrumentTapMap.markerLocalCenterX("gender_barung", index, 0.5f)!!,
                0.0001f,
            )
        }
        assertNull(InstrumentTapMap.markerLocalCenterX("gender_barung", 14, 0.5f))
        assertNull(InstrumentTapMap.markerLocalCenterX("gender_barung", -1, 0.5f))
    }

    @Test
    fun `bonang marker local centers follow measured pencon rows`() {
        val backCenters = floatArrayOf(
            -0.7088f, -0.4286f, -0.1220f, 0.1220f, 0.4286f, 0.7088f,
        )
        val frontCenters = floatArrayOf(
            -0.7029f, -0.4218f, -0.1231f, 0.1231f, 0.4218f, 0.7029f,
        )
        val scale = 0.5f
        val width = 1.7906f
        val factor = scale / width

        backCenters.forEachIndexed { column, center ->
            val part = InstrumentTapMap.markerLocalCenter("bonang", column, scale)!!
            assertEquals(center * factor, part.x, 0.0001f)
            assertEquals(-0.1106f * factor, part.z, 0.0001f)
        }
        frontCenters.forEachIndexed { column, center ->
            val part = InstrumentTapMap.markerLocalCenter("bonang", 6 + column, scale)!!
            assertEquals(center * factor, part.x, 0.0001f)
            assertEquals(0.1238f * factor, part.z, 0.0001f)
        }
        assertNull(InstrumentTapMap.markerLocalCenter("bonang", 12, scale))
        assertNull(InstrumentTapMap.markerLocalCenter("bonang", -1, scale))
    }

    @Test
    fun `gong kempul marker local centers follow measured gongs`() {
        val centers = floatArrayOf(
            -1.100f, -0.720f, -0.443f, -0.180f, 0.018f,
            0.180f, 0.454f, 0.656f, 1.042f,
        )
        val width = 2.5320467f
        centers.forEachIndexed { index, center ->
            val part = InstrumentTapMap.markerLocalCenter("gong_kempul", index, 0.5f)!!
            assertEquals(center * (0.5f / width), part.x, 0.0001f)
            assertEquals(0f, part.z, 0.0001f)
        }
        assertNull(InstrumentTapMap.markerLocalCenter("gong_kempul", 9, 0.5f))
        assertNull(InstrumentTapMap.markerLocalCenter("gong_kempul", -1, 0.5f))
    }

    @Test
    fun `kendang marker local centers follow the three sides`() {
        val scale = 0.3f
        listOf(0, 1, 2).forEach { index ->
            val part = InstrumentTapMap.markerLocalCenter("kendang", index, scale)!!
            assertEquals(-0.25f * scale, part.x, 0.0001f)
            assertEquals(0f, part.z, 0.0001f)
        }
        assertEquals(
            0f,
            InstrumentTapMap.markerLocalCenter("kendang", 3, scale)!!.x,
            0.0001f,
        )
        listOf(4, 5, 6).forEach { index ->
            val part = InstrumentTapMap.markerLocalCenter("kendang", index, scale)!!
            assertEquals(0.25f * scale, part.x, 0.0001f)
        }
        assertNull(InstrumentTapMap.markerLocalCenter("kendang", 7, scale))
        assertNull(InstrumentTapMap.markerLocalCenter("kendang", -1, scale))
    }

    @Test
    fun `angklung marker local center is the model center for every note`() {
        (0 until 8).forEach { index ->
            val part = InstrumentTapMap.markerLocalCenter("angklung", index, 0.5f)!!
            assertEquals(0f, part.x, 0.0001f)
            assertEquals(0f, part.z, 0.0001f)
        }
        assertNull(InstrumentTapMap.markerLocalCenter("angklung", 8, 0.5f))
        assertNull(InstrumentTapMap.markerLocalCenter("angklung", -1, 0.5f))
    }
}
