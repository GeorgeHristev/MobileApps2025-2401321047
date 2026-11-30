package com.example.mobileapps2025_2401321047.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ListMoveTest {

    private val list = listOf("A", "B", "C")

    @Test
    fun `moves an item up and down`() {
        assertEquals(listOf("B", "A", "C"), list.moveItem(index = 1, direction = -1))
        assertEquals(listOf("A", "C", "B"), list.moveItem(index = 1, direction = 1))
    }

    @Test
    fun `does nothing at the edges or with an invalid index`() {
        assertEquals(list, list.moveItem(index = 0, direction = -1))
        assertEquals(list, list.moveItem(index = 2, direction = 1))
        assertEquals(list, list.moveItem(index = 5, direction = 1))
    }
}
