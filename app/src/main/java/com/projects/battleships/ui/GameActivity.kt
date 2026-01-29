package com.projects.battleships.ui

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.projects.battleships.R
import com.projects.battleships.model.CellState
import com.projects.battleships.model.GameManager
import com.projects.battleships.model.ShotResult
import android.widget.LinearLayout


class GameActivity : AppCompatActivity() {
    private val gridSize = 8
    private val prefsName = "battleships_prefs"
    private val KEY_PLAYER_WINS = "player_wins"
    private val KEY_COMPUTER_WINS = "computer_wins"

    private lateinit var yourGrid: TableLayout
    private lateinit var enemyGrid: TableLayout
    private lateinit var yourButtons: Array<Array<Button>>
    private lateinit var enemyButtons: Array<Array<Button>>
    
    private var enemyCellSize: Int = 0
    private var playerCellSize: Int = 0
    
    private lateinit var turnText: TextView
    private lateinit var turnIcon: ImageView
    private lateinit var infoAgent: TextView
    private lateinit var infoStatus: TextView
    private lateinit var infoCoord: TextView

    // Enemy smart choice
    private val enemyTargets = mutableListOf<Pair<Int, Int>>()
    private val enemenyRandom = kotlin.random.Random.Default
    private val smartProb = 0.25

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        yourGrid = findViewById(R.id.yourGrid)
        enemyGrid = findViewById(R.id.enemyGrid)
        turnText = findViewById(R.id.turnText)
        turnIcon = findViewById(R.id.turnIcon)

        infoAgent = findViewById(R.id.infoAgent)
        infoStatus = findViewById(R.id.infoStatus)
        infoCoord = findViewById(R.id.infoCoord)

        turnText.text = "Your turn"
        infoAgent.text = ""
        infoStatus.text = ""
        infoCoord.text = ""

        yourButtons = Array(gridSize) { Array(gridSize) { Button(this) } }
        enemyButtons = Array(gridSize) { Array(gridSize) { Button(this) } }

        GameManager.playerTurn = true

        val screenWidth = resources.displayMetrics.widthPixels
        val horizontalPaddingPx = dpToPx(48)
        enemyCellSize = (screenWidth - horizontalPaddingPx) / gridSize
        playerCellSize = (enemyCellSize * 9)/16

        createYourGrid()
        createEnemyGrid()
    }

    private fun createYourGrid() {
        val board = GameManager.playerBoard

        for (row in 0 until gridSize) {
            val tableRow = TableRow(this)

            tableRow.showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            tableRow.dividerDrawable = ContextCompat.getDrawable(this, R.drawable.divider_line)

            for (col in 0 until gridSize) {
                val btn = Button(this)

                val params = TableRow.LayoutParams(playerCellSize, playerCellSize)
                btn.layoutParams = params

                btn.setPadding(0, 0, 0, 0)
                btn.minWidth = 0
                btn.minHeight = 0

                btn.background = null
                btn.textSize = 8f

                when (board.cells[row][col]) {
                    CellState.SHIP -> {
                        btn.text = board.getShipSymbol(row, col)?.toString() ?: ""
                        btn.setTextColor(ContextCompat.getColor(this, R.color.pocigames_blue))
                        btn.setBackgroundResource(R.drawable.ship_like_button_on_grid)
                        btn.stateListAnimator = null
                        btn.elevation = 0f
                        btn.textSize = 14f
                        btn.typeface = resources.getFont(R.font.poppinssemibold)
                    }
                    CellState.HIT -> {
                        btn.text = "X"
                        btn.setTextColor(ContextCompat.getColor(this, R.color.pocigames_red))
                    }
                    CellState.MISS -> {
                        btn.text = "O"
                        btn.textSize = 14f
                        btn.setTextColor(ContextCompat.getColor(this, R.color.pocigames_blue))
                        btn.typeface = resources.getFont(R.font.poppinsbold)
                    }
                    else -> btn.text = ""
                }

                yourButtons[row][col] = btn
                tableRow.addView(btn)
            }
            yourGrid.addView(tableRow)
        }
    }

    private fun createEnemyGrid() {
        for (row in 0 until gridSize) {
            val tableRow = TableRow(this)

            tableRow.showDividers = LinearLayout.SHOW_DIVIDER_MIDDLE
            tableRow.dividerDrawable = ContextCompat.getDrawable(this, R.drawable.divider_line)

            for (col in 0 until gridSize) {
                val btn = Button(this)

                val params = TableRow.LayoutParams(enemyCellSize, enemyCellSize)
                btn.layoutParams = params

                btn.setPadding(0, 0, 0, 0)
                btn.minimumWidth = 0
                btn.minimumHeight = 0
                btn.minWidth = 0
                btn.minHeight = 0

                btn.background = null
                btn.textSize = 12f

                val r = row
                val c = col

                btn.setOnClickListener {
                    onEnemyCellClicked(r, c)
                }

                enemyButtons[row][col] = btn
                tableRow.addView(btn)
            }
            enemyGrid.addView(tableRow)
        }
    }

    private fun onEnemyCellClicked(row: Int, col: Int) {
        if (!GameManager.playerTurn) {
            return
        }

        val board = GameManager.computerBoard
        val result = board.fireAt(row, col)

        if (result == ShotResult.ALREADY) {
            Toast.makeText(this, "You already fired there!", Toast.LENGTH_SHORT).show()
            return
        }

        when (board.cells[row][col]) {
            CellState.MISS -> {
                enemyButtons[row][col].text = "O"
                enemyButtons[row][col].textSize = 14f
                enemyButtons[row][col].setTextColor(ContextCompat.getColor(this, R.color.pocigames_blue))
                enemyButtons[row][col].typeface = resources.getFont(R.font.poppinsbold)
            }
            CellState.HIT -> {
                enemyButtons[row][col].text = "X"
                enemyButtons[row][col].setTextColor(ContextCompat.getColor(this, R.color.pocigames_red))
                enemyButtons[row][col].setBackgroundResource(R.drawable.ship_like_button_on_grid)
                enemyButtons[row][col].stateListAnimator = null
                enemyButtons[row][col].elevation = 0f
                enemyButtons[row][col].textSize = 14f
                enemyButtons[row][col].typeface = resources.getFont(R.font.poppinsbold)
            }
            else -> {}
        }

        val coord = coordLabel(row, col)

        when (result) {
            ShotResult.MISS -> {
                setStatusMessage("You", "Missed", coord)
            }
            ShotResult.HIT -> {
                setStatusMessage("You", "Hit!", coord)
            }
            ShotResult.SUNK -> {
                setStatusMessage("You", "Sank a Ship!", coord)
            }
            ShotResult.ALREADY -> {}
        }

        if (board.allShipsSunk()) {
            turnText.text = "You win!"
            onPlayerWin()
            return
        }

        GameManager.playerTurn = false
        turnText.text = "Enemy's turn..."
        turnIcon.visibility = View.VISIBLE
        val delayMs = kotlin.random.Random.nextLong(1500L, 2200L)

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            enemyTurn()
        }, delayMs)
    }

    private fun enemyTurn() {
        val board = GameManager.playerBoard

        var row: Int
        var col: Int
        var result: ShotResult

        while (true) {
            val useSmart = enemyTargets.isNotEmpty() && enemenyRandom.nextDouble() < smartProb
            val pick = if (useSmart) popSmartTargetOrNull(board) else null

            if (pick != null) {
                row = pick.first
                col = pick.second
            } else {
                row = enemenyRandom.nextInt(gridSize)
                col = enemenyRandom.nextInt(gridSize)
            }

            result = board.fireAt(row, col)
            if (result != ShotResult.ALREADY) break
        }

        when (board.cells[row][col]) {
            CellState.MISS -> {
                yourButtons[row][col].text = "O"
                yourButtons[row][col].textSize = 12f
                yourButtons[row][col].setTextColor(ContextCompat.getColor(this, R.color.pocigames_blue))
                yourButtons[row][col].typeface = resources.getFont(R.font.poppinsbold)
            }
            CellState.HIT -> {
                yourButtons[row][col].text = "X"
                yourButtons[row][col].setTextColor(ContextCompat.getColor(this, R.color.pocigames_red))
                yourButtons[row][col].typeface = resources.getFont(R.font.poppinsbold)
            }
            else -> {}
        }

        val coord = coordLabel(row, col)

        when (result) {
            ShotResult.MISS -> {
                setStatusMessage("Enemy", "Missed", coord)
            }
            ShotResult.HIT -> {
                setStatusMessage("Enemy", "Hit!", coord)
            }
            ShotResult.SUNK -> {
                setStatusMessage("Enemy", "Sank a Ship!", coord)
            }
            ShotResult.ALREADY -> {}
        }

        if (result == ShotResult.HIT || result == ShotResult.SUNK) {
            addNeighborsToTargets(row, col)
        }

        if (board.allShipsSunk()) {
            turnText.text = "Enemy wins!"
            onComputerWin()
            return
        }

        GameManager.playerTurn = true
        turnText.text = "Your turn"
        turnIcon.visibility = View.GONE
    }

    private fun onPlayerWin() {
        Toast.makeText(this, "You win!", Toast.LENGTH_LONG).show()
        updateStats(playerWon = true)
        finishToMain()
    }

    private fun onComputerWin() {
        Toast.makeText(this, "Computer wins!", Toast.LENGTH_LONG).show()
        updateStats(playerWon = false)
        finishToMain()
    }

    private fun updateStats(playerWon: Boolean) {
        val prefs = getSharedPreferences(prefsName, Context.MODE_PRIVATE)
        val editor = prefs.edit()
        if (playerWon) {
            val wins = prefs.getInt(KEY_PLAYER_WINS, 0) + 1
            editor.putInt(KEY_PLAYER_WINS, wins)
        } else {
            val wins = prefs.getInt(KEY_COMPUTER_WINS, 0) + 1
            editor.putInt(KEY_COMPUTER_WINS, wins)
        }
        editor.apply()
    }

    private fun finishToMain() {
        enemyGrid.isEnabled = false
        val delayMs = kotlin.random.Random.nextLong(2000L, 2100L)

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, MainActivity::class.java)
            intent.addFlags(
                Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            startActivity(intent)
            finish()
        }, delayMs)
    }

    private fun dpToPx(dp: Int): Int {
        val density = resources.displayMetrics.density
        return (dp * density).toInt()
    }

    private fun coordLabel(row: Int, col: Int): String {
        val colChar = 'A' + col
        val rowNum = row + 1
        return "$colChar$rowNum"
    }

    private fun setStatusMessage(agent: String, status: String, coord: String) {
        infoAgent.text = agent
        infoStatus.text = status
        infoCoord.text = coord
    }

    private fun inBounds(r: Int, c: Int): Boolean {
        return r in 0 until gridSize && c in 0 until gridSize
    }

    private fun addNeighborsToTargets(r: Int, c: Int) {
        val candidates = listOf(
            r - 1 to c,
            r + 1 to c,
            r to c - 1,
            r to c + 1
        )

        for (p in candidates) {
            if (!inBounds(p.first, p.second)) continue
            if (enemyTargets.contains(p)) continue
            enemyTargets.add(p)
        }
    }

    private fun popSmartTargetOrNull(board: com.projects.battleships.model.Board): Pair<Int, Int>? {
        while (enemyTargets.isNotEmpty()) {
            val idx = enemenyRandom.nextInt(enemyTargets.size)
            val (r, c) = enemyTargets[idx]
            val cell = board.cells[r][c]
            if (cell == CellState.HIT || cell == CellState.MISS) {
                enemyTargets.removeAt(idx)
                continue
            }
            enemyTargets.removeAt(idx)
            return r to c
        }
        return null
    }
}
