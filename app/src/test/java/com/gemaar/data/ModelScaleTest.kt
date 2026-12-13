package com.gemaar.data

import org.junit.Assert.assertEquals
import org.junit.Test

class ModelScaleTest {
    @Test
    fun `uniform AR target is 80 percent of the marker width`() {
        assertEquals(0.168f, ModelScale.AR_TARGET_METERS, 0.0001f)
    }

    @Test
    fun `saron bonang gong and gender are 10 percent larger`() {
        val larger = listOf("saron", "bonang", "gong_kempul", "gender_barung")
        larger.forEach { id ->
            assertEquals(
                "skala $id",
                0.1848f,
                ModelScale.arTargetMeters(id),
                0.0001f,
            )
        }
    }

    @Test
    fun `other instruments keep the uniform target`() {
        val uniform = listOf("angklung", "kendang", "slenthem", "talempong")
        uniform.forEach { id ->
            assertEquals(
                "skala $id",
                0.168f,
                ModelScale.arTargetMeters(id),
                0.0001f,
            )
        }
    }
}
