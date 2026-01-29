package com.projects.battleships.model

object GameManager {
    lateinit var playerBoard: Board
    lateinit var computerBoard: Board

    var playerTurn: Boolean = true

    fun setupComputerBoard() {
        computerBoard = Board(8)

        val shipsToPlace = listOf(
            Ship("Carrier", 5),
            Ship("Battleship", 4),
            Ship("Submarine", 3),
            Ship("Destroyer", 2)
        )

        val random = java.util.Random()

        for (ship in shipsToPlace) {
            var placed = false
            while (!placed) {
                val row = random.nextInt(8)
                val col = random.nextInt(8)

                val horizontal = random.nextBoolean()

                val result = computerBoard.placeShip(
                    ship.name,
                    ship.size,
                    row,
                    col,
                    horizontal
                )
                if (result != null) {
                    placed = true
                }
            }
        }
    }
}