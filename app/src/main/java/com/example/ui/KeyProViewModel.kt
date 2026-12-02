package com.example.ui

import android.Manifest
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.clipboard.ClipboardEntry
import com.example.data.clipboard.ClipboardHistoryManager
import com.example.data.prefs.InputMode
import com.example.data.prefs.KeyHeightPreset
import com.example.data.prefs.KeyProPreferences
import com.example.data.prefs.KeyProSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

data class SetupStatus(
    val isImeEnabled: Boolean = false,
    val isImeSelected: Boolean = false,
    val hasMicPermission: Boolean = false
)

data class ReceivedRichMedia(
    val id: Long,
    val uri: Uri,
    val mimeType: String
)

class KeyProViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    val preferences = KeyProPreferences.getInstance(appContext)
    val clipboardManager = ClipboardHistoryManager.getInstance(appContext)

    val settings: StateFlow<KeyProSettings> = preferences.settings
    val clipboardEntries: StateFlow<List<ClipboardEntry>> = clipboardManager.entries

    private val _setupStatus = MutableStateFlow(SetupStatus())
    val setupStatus: StateFlow<SetupStatus> = _setupStatus.asStateFlow()

    private val _receivedMedia = MutableStateFlow<List<ReceivedRichMedia>>(emptyList())
    val receivedMedia: StateFlow<List<ReceivedRichMedia>> = _receivedMedia.asStateFlow()

    init {
        refreshSetupStatus()
        clipboardManager.pruneExpiredNow()
    }

    fun refreshSetupStatus() {
        val imm = appContext.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val pkg = appContext.packageName
        val enabled = imm.enabledInputMethodList.any { it.packageName == pkg }
        val defaultIme = Settings.Secure.getString(
            appContext.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD
        ).orEmpty()
        val selected = defaultIme.startsWith("$pkg/")
        val micGranted = ContextCompat.checkSelfPermission(
            appContext,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        _setupStatus.value = SetupStatus(
            isImeEnabled = enabled,
            isImeSelected = selected,
            hasMicPermission = micGranted
        )
    }

    fun onRichMediaReceived(uri: Uri, mimeType: String) {
        val item = ReceivedRichMedia(
            id = System.nanoTime(),
            uri = uri,
            mimeType = mimeType
        )
        _receivedMedia.value = (listOf(item) + _receivedMedia.value).take(12)
    }

    fun clearReceivedMedia() {
        _receivedMedia.value = emptyList()
    }

    fun setTheme(id: String) = preferences.setTheme(id)
    fun setInputMode(mode: InputMode) = preferences.setInputMode(mode)
    fun setShowKeyBorders(enabled: Boolean) = preferences.setShowKeyBorders(enabled)
    fun setShowNumberRow(enabled: Boolean) = preferences.setShowNumberRow(enabled)
    fun setHapticFeedback(enabled: Boolean) = preferences.setHapticFeedback(enabled)
    fun setSoundFeedback(enabled: Boolean) = preferences.setSoundFeedback(enabled)
    fun setKeyHeightPreset(preset: KeyHeightPreset) = preferences.setKeyHeightPreset(preset)
    fun setShowPhoneticHints(enabled: Boolean) = preferences.setShowPhoneticHints(enabled)

    fun importCustomSticker(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            runCatching {
                val dir = File(appContext.filesDir, "custom_stickers").apply {
                    if (!exists()) mkdirs()
                }
                val dest = File(dir, "sticker_${System.currentTimeMillis()}.png")
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    val decoded = BitmapFactory.decodeStream(input) ?: return@use
                    val scaled = Bitmap.createScaledBitmap(decoded, 320, 320, true)
                    FileOutputStream(dest).use { out ->
                        scaled.compress(Bitmap.CompressFormat.PNG, 92, out)
                    }
                    if (scaled != decoded) scaled.recycle()
                    decoded.recycle()
                }
                if (dest.exists() && dest.length() > 0L) {
                    preferences.addCustomStickerPath(dest.absolutePath)
                }
            }
        }
    }
}
