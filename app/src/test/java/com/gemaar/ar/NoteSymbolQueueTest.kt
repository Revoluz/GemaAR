package com.gemaar.ar

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NoteSymbolQueueTest {
    private val target = NoteSymbolTarget(x = 0f, y = 0.1f, z = 0f)

    @Test
    fun `twenty fast notes keep at most eight active symbols`() {
        var active = emptyList<ActiveNoteSymbol>()
        repeat(20) { index ->
            active = NoteSymbolQueue.push(
                current = active,
                id = index + 1,
                target = target,
                sequence = index,
                modelCount = 3,
            )
        }
        assertEquals(NoteSymbolPlacement.MAX_ACTIVE, active.size)
        // Simbol tertua dibuang lebih dulu: yang tersisa adalah 8 nada terakhir.
        assertEquals((13..20).toList(), active.map { it.id })
    }

    @Test
    fun `symbol models cycle in a fixed order`() {
        var active = emptyList<ActiveNoteSymbol>()
        repeat(7) { index ->
            active = NoteSymbolQueue.push(
                current = active,
                id = index + 1,
                target = target,
                sequence = index,
                modelCount = 3,
            )
        }
        assertEquals(listOf(0, 1, 2, 0, 1, 2, 0), active.map { it.modelIndex })
    }

    @Test
    fun `max active is configurable`() {
        var active = emptyList<ActiveNoteSymbol>()
        repeat(5) { index ->
            active = NoteSymbolQueue.push(
                current = active,
                id = index + 1,
                target = target,
                sequence = index,
                modelCount = 3,
                maxActive = 3,
            )
        }
        assertEquals(listOf(3, 4, 5), active.map { it.id })
    }

    @Test
    fun `no symbol models means no change`() {
        val current = listOf(ActiveNoteSymbol(1, 0, target))
        val result = NoteSymbolQueue.push(
            current = current,
            id = 2,
            target = target,
            sequence = 0,
            modelCount = 0,
        )
        assertEquals(current, result)
    }

    @Test
    fun `remove drops only the finished symbol`() {
        val current = listOf(
            ActiveNoteSymbol(1, 0, target),
            ActiveNoteSymbol(2, 1, target),
            ActiveNoteSymbol(3, 2, target),
        )
        val result = NoteSymbolQueue.remove(current, 2)
        assertEquals(listOf(1, 3), result.map { it.id })
        assertTrue(NoteSymbolQueue.remove(current, 99) == current)
    }
}
