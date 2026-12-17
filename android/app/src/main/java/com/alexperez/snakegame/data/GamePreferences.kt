package com.alexperez.snakegame.data

import android.content.Context
import android.content.SharedPreferences
import com.alexperez.snakegame.game.GameMode

class GamePreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getHighScore(mode: GameMode): Int {
        val modeKey = highScoreKey(mode)
        if (prefs.contains(modeKey)) {
            return prefs.getInt(modeKey, 0)
        }
        // Preserve legacy v1.0/v1.1 high score under PORTAL mode.
        return if (mode == GameMode.PORTAL) prefs.getInt(KEY_LEGACY_HIGH_SCORE, 0) else 0
    }

    fun saveHighScore(mode: GameMode, score: Int) {
        if (score > getHighScore(mode)) {
            prefs.edit().putInt(highScoreKey(mode), score).apply()
        }
    }

    fun getGameMode(): GameMode {
        val savedName = prefs.getString(KEY_GAME_MODE, null)
        if (savedName != null) {
            return GameMode.entries.firstOrNull { it.name == savedName } ?: GameMode.PORTAL
        }
        // Migrate legacy boolean wrap_walls preference smoothly.
        val legacyWrap = prefs.getBoolean(KEY_LEGACY_WRAP_WALLS, true)
        return if (legacyWrap) GameMode.PORTAL else GameMode.WALLS
    }

    fun setGameMode(mode: GameMode) {
        prefs.edit().putString(KEY_GAME_MODE, mode.name).apply()
    }

    fun isDPadVisible(): Boolean = prefs.getBoolean(KEY_SHOW_DPAD, true)

    fun setDPadVisible(visible: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_DPAD, visible).apply()
    }

    fun isSoundEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_ENABLED, true)

    fun setSoundEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND_ENABLED, enabled).apply()
    }

    private fun highScoreKey(mode: GameMode): String = "high_score_${mode.name.lowercase()}"

    companion object {
        private const val PREFS_NAME = "snake_game_prefs"
        private const val KEY_LEGACY_HIGH_SCORE = "high_score"
        private const val KEY_LEGACY_WRAP_WALLS = "wrap_walls"
        private const val KEY_GAME_MODE = "game_mode"
        private const val KEY_SHOW_DPAD = "show_dpad"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
    }
}
