package com.gemaar.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    @Test
    fun `catalog has eight instruments`() {
        assertEquals(8, Catalog.instruments.size)
    }

    @Test
    fun `instrument ids are unique`() {
        val ids = Catalog.instruments.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
    }

    @Test
    fun `all instruments except talempong have audio`() {
        assertTrue(
            Catalog.instruments
                .filter { it.id != "talempong" }
                .all { it.audioAvailable },
        )
        assertFalse(Catalog.byId("talempong").audioAvailable)
    }

    @Test
    fun `unknown id falls back to saron`() {
        assertEquals("saron", Catalog.byId("unknown").id)
        assertEquals("saron", Catalog.byId(null).id)
    }

    @Test
    fun `bonang and angklung are audio available`() {
        assertTrue(Catalog.byId("bonang").audioAvailable)
        assertTrue(Catalog.byId("angklung").audioAvailable)
    }

    @Test
    fun `kendang slenthem and talempong use a smaller display scale`() {
        assertEquals(0.3f, Catalog.byId("kendang").modelScale, 0.0001f)
        assertEquals(0.3f, Catalog.byId("slenthem").modelScale, 0.0001f)
        assertEquals(0.3f, Catalog.byId("talempong").modelScale, 0.0001f)
        assertEquals(
            ModelScale.DEFAULT_TARGET_METERS,
            Catalog.byId("saron").modelScale,
            0.0001f,
        )
    }
}
