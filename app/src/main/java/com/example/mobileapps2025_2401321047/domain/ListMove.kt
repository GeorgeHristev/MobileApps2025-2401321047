package com.example.mobileapps2025_2401321047.domain

/**
 * Returns a copy of the list with the element at [index] moved one position up (-1) or down (+1).
 * If the move would go outside the list, the list is returned unchanged.
 * Used for the up/down arrows of the savings priority order.
 */
fun <T> List<T>.moveItem(index: Int, direction: Int): List<T> {
    val target = index + direction
    if (index !in indices || target !in indices) return this
    return toMutableList().apply {
        val item = removeAt(index)
        add(target, item)
    }
}
