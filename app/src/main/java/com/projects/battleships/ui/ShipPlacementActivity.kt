package com.projects.battleships.ui

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.widget.Button
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.projects.battleships.R
import com.projects.battleships.model.Board
import com.projects.battleships.model.Ship
import com.projects.battleships.model.GameManager
import kotlin.jvm.java
import android.widget.LinearLayout


class ShipPlacementActivity : AppCompatActivity() {
    private val gridSize = 8
    private lateinit var playerGrid: TableLayout
    private lateinit var rotateButton: Button
    private lateinit var readyButton: Button
    private lateinit var cellButtons: Array<Array<Button>>
    private val board = Board(gridSize)
    private lateinit var shipPicker: LinearLayout
    private lateinit var shipButtons: MutableList<Button>
    private var selectedShipIndex: Int = -1
    private lateinit var placed: BooleanArray
    private var cellSizePx: Int = 0
    private lateinit var previewBox: android.widget.FrameLayout
    private lateinit var previewShipButton: Button

    private val shipsToPlace = listOf(
        Ship("Carrier", 5),
        Ship("Battleship", 4),
        Ship("Submarine", 3),
        Ship("Destroyer", 2)
    )

    private var isHorizontal = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ship_placement)

        playerGrid = findViewById(R.id.playerGrid)
        rotateButton = findViewById(R.id.rotateButton)
        readyButton = findViewById(R.id.readyButton)
        cellSizePx = dpToPx(40)
        previewBox = findViewById(R.id.previewBox)
        previewShipButton = findViewById(R.id.previewShipButton)

        readyButton.isEnabled = false

        cellButtons = Array(gridSize) { Array(gridSize) { Button(this) } }

        shipPicker = findViewById(R.id.shipPicker)
        shipButtons = mutableListOf()
        placed = BooleanArray(shipsToPlace.size) { false }

        createGrid()
        setupButtons()
        createShipPicker()
        selectShip(0)
        updatePreview()

        Toast.makeText(
            this,
            "Select a ship, then tap the board.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun createGrid() {
        for (row in 0 until gridSize) {
            val tableRow = TableRow(this)

            tableRow.showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            tableRow.dividerDrawable = ContextCompat.getDrawable(this, R.drawable.divider_line)

            for (col in 0 until gridSize) {
                val btn = Button(this)

                val size = dpToPx(40)
                val params = TableRow.LayoutParams(size, size)
                btn.layoutParams = params

                btn.setPadding(0, 0, 0, 0)
                btn.minimumWidth = 0
                btn.minimumHeight = 0
                btn.minWidth = 0
                btn.minHeight = 0

                btn.background = null
                btn.textSize = 12f
                btn.text = ""

                val r = row
                val c = col

                btn.setOnClickListener {
                    onCellClicked(r, c)
                }

                tableRow.addView(btn)
                cellButtons[row][col] = btn
            }

            playerGrid.addView(tableRow)
        }
    }

    private fun setupButtons() {
        rotateButton.setOnClickListener {
            isHorizontal = !isHorizontal
            updatePreview()
        }

        readyButton.setOnClickListener {
            GameManager.playerBoard = board
            GameManager.setupComputerBoard()

            Toast.makeText(this, "All ships placed!", Toast.LENGTH_SHORT).show()

            val intent = android.content.Intent(this, GameActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun onCellClicked(row: Int, col: Int) {
        if (selectedShipIndex == -1) {
            Toast.makeText(this, "Select a ship first!", Toast.LENGTH_SHORT).show()
            return
        }

        if (placed[selectedShipIndex]) {
            Toast.makeText(this, "That ship is already placed!", Toast.LENGTH_SHORT).show()
            return
        }

        val shipTemplate = shipsToPlace[selectedShipIndex]

        val placedShip = board.placeShip(
            shipTemplate.name,
            shipTemplate.size,
            row,
            col,
            isHorizontal
        )

        if (placedShip == null) {
            Toast.makeText(this, "Cannot place ship here!", Toast.LENGTH_SHORT).show()
            return
        }

        val symbol = shipTemplate.name.first().uppercaseChar().toString()
        for ((r, c) in placedShip.coordinates) {
            val cellBtn = cellButtons[r][c]
            cellBtn.text = symbol
            cellBtn.setTextColor(ContextCompat.getColor(this, R.color.pocigames_blue))
            cellBtn.setBackgroundResource(R.drawable.ship_like_button_on_grid)
            cellBtn.stateListAnimator = null
            cellBtn.elevation = 0f
            cellBtn.textSize = 14f
            cellBtn.typeface = resources.getFont(R.font.poppinsbold)
        }

        placed[selectedShipIndex] = true
        shipButtons[selectedShipIndex].isEnabled = false
        shipButtons[selectedShipIndex].alpha = 0.2f

        val nextIndex = placed.indexOfFirst { !it }
        if (nextIndex != -1) {
            selectShip(nextIndex)
        } else {
            selectedShipIndex = -1
            updatePreview()
        }

        if (placed.all { it }) {
            Toast.makeText(this, "All ships placed!", Toast.LENGTH_SHORT).show()
            readyButton.isEnabled = true
        }
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    private fun createShipPicker() {
        shipPicker.removeAllViews()
        shipButtons.clear()

        for (i in shipsToPlace.indices) {
            val ship = shipsToPlace[i]
            val btn = Button(ContextThemeWrapper(this, R.style.ShipButton), null, 0)


            val symbol = " " + ship.name.first().uppercaseChar().toString() + " "
            btn.text = symbol.repeat(ship.size)

            val width = 10*(cellSizePx * ship.size)/16
            val height = cellSizePx

            val lp = LinearLayout.LayoutParams(width, height)
            lp.topMargin = dpToPx(8)
            btn.layoutParams = lp

            btn.gravity = android.view.Gravity.CENTER
            btn.textAlignment = android.view.View.TEXT_ALIGNMENT_CENTER
            btn.setPadding(0, 0, 0, 0)


            btn.setOnClickListener {
                if (placed[i]) return@setOnClickListener
                selectShip(i)
            }

            shipButtons.add(btn)
            shipPicker.addView(btn)
        }
    }

    private fun selectShip(index: Int) {
        selectedShipIndex = index

        for (i in shipButtons.indices) {
            shipButtons[i].alpha = if (i == index) 1f else 0.4f
        }

        val ship = shipsToPlace[index]

        updatePreview()
    }

    private fun updatePreview() {
        if (selectedShipIndex == -1) {
            previewShipButton.visibility = android.view.View.GONE
            return
        }

        previewShipButton.visibility = android.view.View.VISIBLE

        val ship = shipsToPlace[selectedShipIndex]
        val symbol = " ${ship.name.first().uppercaseChar()} "

        previewShipButton.text = buildShipText(symbol, ship.size, isHorizontal)
    }

    private fun buildShipText(symbol: String, size: Int, horizontal: Boolean): String {
        return if (horizontal) {
            buildString {
                repeat(size) { append(symbol) }
            }
        } else {
            buildString {
                repeat(size) {
                    append(symbol.trim())
                    if (it != size - 1) append("\n")
                }
            }
        }
    }
}
