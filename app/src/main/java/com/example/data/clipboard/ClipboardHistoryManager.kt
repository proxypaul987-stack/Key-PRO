package com.example.data.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class ClipboardEntry(
    val id: String,
    val text: String,
    val timestampMillis: Long,
    val isPinned: Boolean
) {
    fun remainingMillis(nowMillis: Long): Long {
        if (isPinned) return Long.MAX_VALUE
        return (timestampMillis + ClipboardHistoryManager.SIX_HOURS_MS - nowMillis).coerceAtLeast(0L)
    }

    fun expiryBadge(nowMillis: Long): String {
        if (isPinned) return "Pinned"
        val rem = remainingMillis(nowMillis)
        val totalMinutes = (rem / 60_000L).toInt()
        val hours = totalMinutes / 60
        val mins = totalMinutes % 60
        return if (hours > 0) "${hours}h ${mins}m" else "${mins.coerceAtLeast(1)}m"
    }
}

class ClipboardHistoryManager private constructor(context: Context) {

    private val appContext = context.applicationContext
    private val prefs: SharedPreferences =
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val systemClipboard =
        appContext.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

    private val _entries = MutableStateFlow<List<ClipboardEntry>>(emptyList())
    val entries: StateFlow<List<ClipboardEntry>> = _entries.asStateFlow()

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
        if (key == KEY_ENTRIES) {
            _entries.value = loadAndPrune()
        }
    }

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        captureFromSystemClipboard()
    }

    init {
        _entries.value = loadAndPrune()
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        runCatching { systemClipboard.addPrimaryClipChangedListener(clipListener) }
    }

    fun captureFromSystemClipboard() {
        val clip = runCatching { systemClipboard.primaryClip }.getOrNull() ?: return
        if (clip.itemCount <= 0) return
        val text = clip.getItemAt(0).coerceToText(appContext)?.toString()?.trim().orEmpty()
        if (text.isNotEmpty()) {
            addClip(text)
        }
    }

    fun addClip(rawText: String, pinned: Boolean = false) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val now = System.currentTimeMillis()
        val current = loadAndPrune(now).toMutableList()
        val existingIndex = current.indexOfFirst { it.text == text }
        val keepPinned = if (existingIndex >= 0) current[existingIndex].isPinned || pinned else pinned
        if (existingIndex >= 0) {
            current.removeAt(existingIndex)
        }
        current.add(
            0,
            ClipboardEntry(
                id = UUID.randomUUID().toString(),
                text = text,
                timestampMillis = now,
                isPinned = keepPinned
            )
        )
        val sorted = sortEntries(current).take(MAX_ITEMS)
        saveEntries(sorted)
    }

    fun togglePin(id: String) {
        val now = System.currentTimeMillis()
        val updated = loadAndPrune(now).map { entry ->
            if (entry.id == id) entry.copy(isPinned = !entry.isPinned) else entry
        }
        saveEntries(sortEntries(updated))
    }

    fun deleteEntry(id: String) {
        val now = System.currentTimeMillis()
        val updated = loadAndPrune(now).filterNot { it.id == id }
        saveEntries(updated)
    }

    fun clearUnpinned() {
        val updated = loadAndPrune().filter { it.isPinned }
        saveEntries(updated)
    }

    fun copyToSystemClipboard(text: String) {
        runCatching {
            systemClipboard.setPrimaryClip(ClipData.newPlainText("Key PRO", text))
        }
    }

    fun pruneExpiredNow() {
        val pruned = loadAndPrune()
        _entries.value = pruned
    }

    private fun loadAndPrune(nowMillis: Long = System.currentTimeMillis()): List<ClipboardEntry> {
        val raw = prefs.getString(KEY_ENTRIES, null) ?: return emptyList()
        val list = mutableListOf<ClipboardEntry>()
        var changed = false
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val ts = obj.getLong("ts")
                val pinned = obj.optBoolean("pinned", false)
                if (pinned || (nowMillis - ts) <= SIX_HOURS_MS) {
                    list.add(
                        ClipboardEntry(
                            id = obj.getString("id"),
                            text = obj.getString("text"),
                            timestampMillis = ts,
                            isPinned = pinned
                        )
                    )
                } else {
                    changed = true
                }
            }
        }
        val sorted = sortEntries(list)
        if (changed) {
            persistRaw(sorted)
        }
        return sorted
    }

    private fun sortEntries(list: List<ClipboardEntry>): List<ClipboardEntry> {
        return list.sortedWith(
            compareByDescending<ClipboardEntry> { it.isPinned }
                .thenByDescending { it.timestampMillis }
        )
    }

    private fun saveEntries(list: List<ClipboardEntry>) {
        persistRaw(list)
        _entries.value = list
    }

    private fun persistRaw(list: List<ClipboardEntry>) {
        val arr = JSONArray()
        for (item in list) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("text", item.text)
                    put("ts", item.timestampMillis)
                    put("pinned", item.isPinned)
                }
            )
        }
        prefs.edit().putString(KEY_ENTRIES, arr.toString()).apply()
    }

    companion object {
        const val SIX_HOURS_MS: Long = 6L * 60L * 60L * 1000L
        private const val MAX_ITEMS = 60
        private const val PREFS_NAME = "keypro_clipboard"
        private const val KEY_ENTRIES = "entries_json"

        @Volatile
        private var instance: ClipboardHistoryManager? = null

        fun getInstance(context: Context): ClipboardHistoryManager {
            return instance ?: synchronized(this) {
                instance ?: ClipboardHistoryManager(context).also { instance = it }
            }
        }
    }
}
