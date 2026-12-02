package com.example.data.prefs

import android.content.Context
import android.content.SharedPreferences
import com.example.data.theme.KeyboardTheme
import com.example.data.theme.KeyboardThemes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class InputMode(val id: String, val badge: String, val displayName: String) {
    ENGLISH("english", "EN", "English"),
    BANGLA_PHONETIC("phonetic", "অভ্র", "বাংলা Phonetic"),
    BANGLA_DIRECT("bangla", "বাংলা", "বাংলা Direct");

    fun next(): InputMode = when (this) {
        ENGLISH -> BANGLA_PHONETIC
        BANGLA_PHONETIC -> BANGLA_DIRECT
        BANGLA_DIRECT -> ENGLISH
    }

    companion object {
        fun fromId(id: String?): InputMode = entries.firstOrNull { it.id == id } ?: BANGLA_PHONETIC
    }
}

enum class KeyHeightPreset(val id: String, val label: String, val keyHeightDp: Int) {
    COMPACT("compact", "Compact", 44),
    STANDARD("standard", "Standard", 50),
    TALL("tall", "Tall", 56);

    companion object {
        fun fromId(id: String?): KeyHeightPreset = entries.firstOrNull { it.id == id } ?: STANDARD
    }
}

data class KeyProSettings(
    val themeId: String = KeyboardThemes.MidnightCarbon.id,
    val inputMode: InputMode = InputMode.BANGLA_PHONETIC,
    val showKeyBorders: Boolean = true,
    val showNumberRow: Boolean = true,
    val hapticFeedback: Boolean = true,
    val soundFeedback: Boolean = false,
    val keyHeightPreset: KeyHeightPreset = KeyHeightPreset.STANDARD,
    val showPhoneticHints: Boolean = true,
    val recentEmojis: List<String> = listOf("😊", "❤️", "😂", "🔥", "👍", "😭", "🙏", "🎉", "😍", "🥳", "😎", "✨"),
    val customStickerPaths: List<String> = emptyList()
) {
    val theme: KeyboardTheme get() = KeyboardThemes.byId(themeId)
}

class KeyProPreferences private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(readSettings())
    val settings: StateFlow<KeyProSettings> = _settings.asStateFlow()

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        _settings.value = readSettings()
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(listener)
    }

    private fun readSettings(): KeyProSettings {
        val recentRaw = prefs.getString(KEY_RECENT_EMOJIS, null)
        val recentList = if (recentRaw.isNullOrBlank()) {
            KeyProSettings().recentEmojis
        } else {
            recentRaw.split("|").filter { it.isNotBlank() }
        }
        val stickersRaw = prefs.getString(KEY_CUSTOM_STICKERS, null)
        val stickerList = if (stickersRaw.isNullOrBlank()) {
            emptyList()
        } else {
            stickersRaw.split("|").filter { it.isNotBlank() }
        }
        return KeyProSettings(
            themeId = prefs.getString(KEY_THEME_ID, KeyboardThemes.MidnightCarbon.id)
                ?: KeyboardThemes.MidnightCarbon.id,
            inputMode = InputMode.fromId(prefs.getString(KEY_INPUT_MODE, InputMode.BANGLA_PHONETIC.id)),
            showKeyBorders = prefs.getBoolean(KEY_SHOW_BORDERS, true),
            showNumberRow = prefs.getBoolean(KEY_SHOW_NUMBER_ROW, true),
            hapticFeedback = prefs.getBoolean(KEY_HAPTIC, true),
            soundFeedback = prefs.getBoolean(KEY_SOUND, false),
            keyHeightPreset = KeyHeightPreset.fromId(prefs.getString(KEY_HEIGHT_PRESET, KeyHeightPreset.STANDARD.id)),
            showPhoneticHints = prefs.getBoolean(KEY_PHONETIC_HINTS, true),
            recentEmojis = recentList,
            customStickerPaths = stickerList
        )
    }

    fun setTheme(themeId: String) {
        prefs.edit().putString(KEY_THEME_ID, themeId).apply()
        _settings.value = readSettings()
    }

    fun setInputMode(mode: InputMode) {
        prefs.edit().putString(KEY_INPUT_MODE, mode.id).apply()
        _settings.value = readSettings()
    }

    fun setShowKeyBorders(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_BORDERS, enabled).apply()
        _settings.value = readSettings()
    }

    fun setShowNumberRow(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SHOW_NUMBER_ROW, enabled).apply()
        _settings.value = readSettings()
    }

    fun setHapticFeedback(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC, enabled).apply()
        _settings.value = readSettings()
    }

    fun setSoundFeedback(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SOUND, enabled).apply()
        _settings.value = readSettings()
    }

    fun setKeyHeightPreset(preset: KeyHeightPreset) {
        prefs.edit().putString(KEY_HEIGHT_PRESET, preset.id).apply()
        _settings.value = readSettings()
    }

    fun setShowPhoneticHints(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PHONETIC_HINTS, enabled).apply()
        _settings.value = readSettings()
    }

    fun recordRecentEmoji(emoji: String) {
        val current = _settings.value.recentEmojis.toMutableList()
        current.remove(emoji)
        current.add(0, emoji)
        val trimmed = current.take(24)
        prefs.edit().putString(KEY_RECENT_EMOJIS, trimmed.joinToString("|")).apply()
        _settings.value = readSettings()
    }

    fun addCustomStickerPath(path: String) {
        val current = _settings.value.customStickerPaths.toMutableList()
        if (!current.contains(path)) {
            current.add(0, path)
            prefs.edit().putString(KEY_CUSTOM_STICKERS, current.take(30).joinToString("|")).apply()
            _settings.value = readSettings()
        }
    }

    companion object {
        private const val PREFS_NAME = "keypro_prefs"
        private const val KEY_THEME_ID = "theme_id"
        private const val KEY_INPUT_MODE = "input_mode"
        private const val KEY_SHOW_BORDERS = "show_borders"
        private const val KEY_SHOW_NUMBER_ROW = "show_number_row"
        private const val KEY_HAPTIC = "haptic"
        private const val KEY_SOUND = "sound"
        private const val KEY_HEIGHT_PRESET = "height_preset"
        private const val KEY_PHONETIC_HINTS = "phonetic_hints"
        private const val KEY_RECENT_EMOJIS = "recent_emojis"
        private const val KEY_CUSTOM_STICKERS = "custom_stickers"

        @Volatile
        private var instance: KeyProPreferences? = null

        fun getInstance(context: Context): KeyProPreferences {
            return instance ?: synchronized(this) {
                instance ?: KeyProPreferences(context).also { instance = it }
            }
        }
    }
}
