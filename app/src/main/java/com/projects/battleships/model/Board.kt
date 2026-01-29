package com.projects.battleships.model

class Board(private val size: Int = 8) {
    val cells: Array<Array<CellState>> =
        Array(size) { Array(size) { CellState.EMPTY } }

    val ships: MutableList<Ship> = mutableListOf()
    private val shipSymbols: Array<CharArray> =
        Array(size) { CharArray(size) { '\u0000' } }

    fun canPlaceShip(row: Int, col: Int, shipSize: Int, horizontal: Boolean): Boolean {
        if (horizontal) {
            if (col + shipSize > size) return false
            for (c in col until col + shipSize) {
                if (cells[row][c] != CellState.EMPTY) return false
            }
        } else {
            if (row + shipSize > size) return false
            for (r in row until row + shipSize) {
                if (cells[r][col] != CellState.EMPTY) return false
            }
        }
        return true
    }
    fun placeShip(name: String, shipSize: Int, row: Int, col: Int, horizontal: Boolean): Ship? {
        if (!canPlaceShip(row, col, shipSize, horizontal)) return null

        val symbol = name.first().uppercaseChar()

        val ship = Ship(name, shipSize)

        if (horizontal) {
            for (c in col until col + shipSize) {
                cells[row][c] = CellState.SHIP
                shipSymbols[row][c] = symbol
                ship.coordinates.add(row to c)
            }
        } else {
            for (r in row until row + shipSize) {
                cells[r][col] = CellState.SHIP
                shipSymbols[r][col] = symbol
                ship.coordinates.add(r to col)
            }
        }

        ships.add(ship)
        return ship
    }

    fun fireAt(row: Int, col: Int): ShotResult {
        val cell = cells[row][col]

        return when (cell) {
            CellState.HIT, CellState.MISS -> {
                ShotResult.ALREADY
            }
            CellState.EMPTY -> {
                cells[row][col] = CellState.MISS
                ShotResult.MISS
            }
            CellState.SHIP -> {
                cells[row][col] = CellState.HIT

                val ship = ships.firstOrNull { ship ->
                    ship.coordinates.contains(row to col)
                }
                ship?.let {
                    it.hits++
                    if (it.isSunk()) {
                        ShotResult.SUNK
                    } else {
                        ShotResult.HIT
                    }
                } ?: ShotResult.HIT
            }
        }
    }

    fun allShipsSunk(): Boolean {
        return ships.all { it.isSunk() }
    }

    fun getShipSymbol(row: Int, col: Int): Char? {
        val ch = shipSymbols[row][col]
        return if (ch == '\u0000') null else ch
    }
}