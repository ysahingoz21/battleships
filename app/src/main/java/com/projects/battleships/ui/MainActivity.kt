package com.projects.battleships.ui

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.projects.battleships.R

class MainActivity : AppCompatActivity() {

    private lateinit var playerWinsText: TextView
    private lateinit var computerWinsText: TextView
    private lateinit var startGameButton: Button

    private val PREFS_NAME = "battleships_prefs"
    private val KEY_PLAYER_WINS = "player_wins"
    private val KEY_COMPUTER_WINS = "computer_wins"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        playerWinsText = findViewById(R.id.playerWinsText)
        computerWinsText = findViewById(R.id.computerWinsText)
        startGameButton = findViewById(R.id.startGameButton)

        loadStatistics()

        startGameButton.setOnClickListener {
            val intent = Intent(this, ShipPlacementActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    private fun loadStatistics() {
        val prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val playerWins = prefs.getInt(KEY_PLAYER_WINS, 0)
        val computerWins = prefs.getInt(KEY_COMPUTER_WINS, 0)

        playerWinsText.text = "Player Wins: $playerWins"
        computerWinsText.text = "Computer Wins: $computerWins"
    }
}
