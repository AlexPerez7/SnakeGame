package com.alexperez.snakegame.data

import android.content.Context
import android.content.SharedPreferences

class GamePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getHighScore(): Int = prefs.getInt(KEY_HIGH_SCORE, 0)

    fun saveHighScore(score: Int) {
        if (score > getHighScore()) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply()
        }
    }

    fun isWrapWallsEnabled(): Boolean = prefs.getBoolean(KEY_WRAP_WALLS, true)

    fun setWrapWallsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_WRAP_WALLS, enabled).apply()
    }

    fun isDPadVisible(): Boolean = prefs.getBoolean(KEY_SHOW_DPAD, true)

    fun setDPadVisible(visible: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_DPAD, visible).apply()
    }

    companion object {
        private const val PREFS_NAME = "snake_game_prefs"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_WRAP_WALLS = "wrap_walls"
        private const val KEY_SHOW_DPAD = "show_dpad"
    }
}
