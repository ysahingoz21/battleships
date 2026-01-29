package com.projects.battleships.model

data class Ship(
    val name: String,
    val size: Int,
    val coordinates: MutableList<Pair<Int, Int>> = mutableListOf(),
    var hits: Int = 0
) {
    fun isSunk(): Boolean = hits >= size
}
