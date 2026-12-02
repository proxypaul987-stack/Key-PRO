package com.example.ime

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.data.clipboard.ClipboardHistoryManager
import com.example.data.emoji.EmojiCatalog
import com.example.data.emoji.KitchenRecipe
import com.example.data.giphy.GiphyLoadState
import com.example.data.giphy.GiphyMediaItem
import com.example.data.giphy.GiphyRepository
import com.example.data.prefs.InputMode
import com.example.data.prefs.KeyProPreferences
import com.example.data.sticker.BuiltInSticker
import com.example.engine.BanglaPhoneticEngine
import com.example.engine.EnglishSuggestionEngine
import com.example.engine.KeyActionType
import com.example.engine.KeySpec
import com.example.ime.ui.KeyboardRoot
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

enum class ShiftState { OFF, SINGLE, CAPS }

enum class KeyboardPanel {
    TYPING,
    EMOJI,
    KITCHEN,
    STICKERS,
    GIPHY,
    CLIPBOARD,
    THEMES
}

class KeyProImeService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var preferences: KeyProPreferences
    private lateinit var clipboardManager: ClipboardHistoryManager
    private lateinit var voiceController: VoiceTypingController
    private var audioManager: AudioManager? = null
    private var vibrator: Vibrator? = null
    private var composeView: ComposeView? = null
    private var giphyJob: Job? = null

    // Reactive UI state for IME
    var shiftState by mutableStateOf(ShiftState.OFF)
        private set
    var symbolsPage by mutableStateOf(0) // 0 = alpha, 1 = symbols1, 2 = symbols2
        private set
    var activePanel by mutableStateOf(KeyboardPanel.TYPING)
        private set
    var suggestions by mutableStateOf<List<String>>(emptyList())
        private set
    var composingRaw by mutableStateOf("")
        private set
    var searchActive by mutableStateOf(false)
        private set
    var searchQuery by mutableStateOf("")
        private set
    var giphyState by mutableStateOf<GiphyLoadState>(GiphyLoadState.Idle)
        private set
    var voiceLanguageTag by mutableStateOf("bn-BD")
        private set
    var imeStatusBanner by mutableStateOf<String?>(null)
        private set

    private var phoneticBuffer = StringBuilder()
    private var englishBuffer = StringBuilder()
    private var voiceHadPartial = false

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        preferences = KeyProPreferences.getInstance(this)
        clipboardManager = ClipboardHistoryManager.getInstance(this)
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        voiceController = VoiceTypingController(
            context = this,
            onPartialResult = { partial ->
                voiceHadPartial = true
                currentInputConnection?.setComposingText(partial, 1)
            },
            onFinalResult = { finalText ->
                voiceHadPartial = false
                currentInputConnection?.commitText("$finalText ", 1)
            }
        )
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        if (decorView != null) {
            decorView.setViewTreeLifecycleOwner(this)
            decorView.setViewTreeViewModelStoreOwner(this)
            decorView.setViewTreeSavedStateRegistryOwner(this)
        }

        val view = ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@KeyProImeService)
            setViewTreeViewModelStoreOwner(this@KeyProImeService)
            setViewTreeSavedStateRegistryOwner(this@KeyProImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnLifecycleDestroyed(this@KeyProImeService))
            setContent {
                KeyboardRoot(
                    service = this@KeyProImeService,
                    preferences = preferences,
                    clipboardManager = clipboardManager,
                    voiceController = voiceController
                )
            }
        }
        composeView = view
        return view
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        resetBuffers(commitComposing = false)
        symbolsPage = 0
        activePanel = KeyboardPanel.TYPING
        searchActive = false
        searchQuery = ""
        imeStatusBanner = null
        clipboardManager.pruneExpiredNow()
        clipboardManager.captureFromSystemClipboard()

        val mode = preferences.settings.value.inputMode
        voiceLanguageTag = if (mode == InputMode.ENGLISH) "en-US" else "bn-BD"
        refreshIdleSuggestions()
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        clipboardManager.pruneExpiredNow()
        clipboardManager.captureFromSystemClipboard()
    }

    override fun onWindowHidden() {
        commitActiveComposing()
        if (voiceController.state.value is VoiceUiState.Listening) {
            voiceController.stopListening()
        }
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        super.onWindowHidden()
    }

    override fun onFinishInput() {
        resetBuffers(commitComposing = false)
        super.onFinishInput()
    }

    override fun onDestroy() {
        voiceController.destroy()
        serviceScope.cancel()
        store.clear()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        super.onDestroy()
    }

    fun onKeyPressed(key: KeySpec) {
        performKeyFeedback()
        imeStatusBanner = null

        if (searchActive && activePanel != KeyboardPanel.TYPING) {
            handlePanelSearchKey(key)
            return
        }

        when (key.action) {
            KeyActionType.SHIFT -> {
                shiftState = when (shiftState) {
                    ShiftState.OFF -> ShiftState.SINGLE
                    ShiftState.SINGLE -> ShiftState.CAPS
                    ShiftState.CAPS -> ShiftState.OFF
                }
            }
            KeyActionType.SYMBOLS -> {
                commitActiveComposing()
                symbolsPage = when {
                    key.label == "ABC" -> 0
                    symbolsPage == 0 -> 1
                    symbolsPage == 1 -> 2
                    else -> 1
                }
            }
            KeyActionType.BACKSPACE -> handleBackspace()
            KeyActionType.SPACE -> handleSpace()
            KeyActionType.ENTER -> handleEnter()
            KeyActionType.MODE_SWITCH -> cycleInputMode()
            KeyActionType.EMOJI_PANEL -> {
                commitActiveComposing()
                activePanel = if (activePanel == KeyboardPanel.EMOJI) KeyboardPanel.TYPING else KeyboardPanel.EMOJI
                searchActive = false
                searchQuery = ""
            }
            KeyActionType.CHAR -> handleCharInput(key.output)
        }
    }

    private fun handlePanelSearchKey(key: KeySpec) {
        when (key.action) {
            KeyActionType.BACKSPACE -> {
                if (searchQuery.isNotEmpty()) {
                    searchQuery = searchQuery.dropLast(1)
                    if (activePanel == KeyboardPanel.GIPHY) loadGiphy(searchQuery)
                }
            }
            KeyActionType.ENTER -> {
                searchActive = false
                if (activePanel == KeyboardPanel.GIPHY) loadGiphy(searchQuery)
            }
            KeyActionType.SPACE -> {
                searchQuery += " "
            }
            KeyActionType.SHIFT -> {
                shiftState = if (shiftState == ShiftState.OFF) ShiftState.SINGLE else ShiftState.OFF
            }
            KeyActionType.CHAR -> {
                searchQuery += key.output
                if (shiftState == ShiftState.SINGLE) shiftState = ShiftState.OFF
                if (activePanel == KeyboardPanel.GIPHY) loadGiphy(searchQuery)
            }
            else -> {}
        }
    }

    private fun handleCharInput(rawChar: String) {
        val ic = currentInputConnection ?: return
        val mode = preferences.settings.value.inputMode

        if (symbolsPage > 0) {
            ic.commitText(rawChar, 1)
            return
        }

        when (mode) {
            InputMode.BANGLA_PHONETIC -> {
                val ch = rawChar.firstOrNull()
                if (ch != null && (ch.isLetter() || ch == '^' || ch == '`')) {
                    phoneticBuffer.append(rawChar)
                    val transliterated = BanglaPhoneticEngine.transliterate(phoneticBuffer.toString())
                    ic.setComposingText(transliterated, 1)
                    composingRaw = phoneticBuffer.toString()
                    suggestions = BanglaPhoneticEngine.transliterateWithSuggestions(composingRaw)
                } else {
                    commitActiveComposing()
                    val out = if (rawChar == ".") "।" else rawChar
                    ic.commitText(out, 1)
                    refreshIdleSuggestions()
                }
            }
            InputMode.ENGLISH -> {
                val ch = rawChar.firstOrNull()
                if (ch != null && ch.isLetter()) {
                    englishBuffer.append(rawChar)
                    ic.setComposingText(englishBuffer.toString(), 1)
                    composingRaw = englishBuffer.toString()
                    suggestions = EnglishSuggestionEngine.suggest(composingRaw)
                } else {
                    commitActiveComposing()
                    ic.commitText(rawChar, 1)
                    refreshIdleSuggestions()
                }
            }
            InputMode.BANGLA_DIRECT -> {
                ic.commitText(rawChar, 1)
            }
        }

        if (shiftState == ShiftState.SINGLE) {
            shiftState = ShiftState.OFF
        }
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val mode = preferences.settings.value.inputMode

        if (mode == InputMode.BANGLA_PHONETIC && phoneticBuffer.isNotEmpty()) {
            phoneticBuffer.deleteCharAt(phoneticBuffer.length - 1)
            if (phoneticBuffer.isEmpty()) {
                ic.setComposingText("", 1)
                ic.finishComposingText()
                composingRaw = ""
                refreshIdleSuggestions()
            } else {
                val transliterated = BanglaPhoneticEngine.transliterate(phoneticBuffer.toString())
                ic.setComposingText(transliterated, 1)
                composingRaw = phoneticBuffer.toString()
                suggestions = BanglaPhoneticEngine.transliterateWithSuggestions(composingRaw)
            }
            return
        }

        if (mode == InputMode.ENGLISH && englishBuffer.isNotEmpty()) {
            englishBuffer.deleteCharAt(englishBuffer.length - 1)
            if (englishBuffer.isEmpty()) {
                ic.setComposingText("", 1)
                ic.finishComposingText()
                composingRaw = ""
                refreshIdleSuggestions()
            } else {
                ic.setComposingText(englishBuffer.toString(), 1)
                composingRaw = englishBuffer.toString()
                suggestions = EnglishSuggestionEngine.suggest(composingRaw)
            }
            return
        }

        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
        } else {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }
    }

    private fun handleSpace() {
        val ic = currentInputConnection ?: return
        commitActiveComposing()
        ic.commitText(" ", 1)
        refreshIdleSuggestions()
    }

    private fun handleEnter() {
        val ic = currentInputConnection ?: return
        commitActiveComposing()
        val info = currentInputEditorInfo
        val actionId = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
        val isMultiLine = (info?.inputType ?: 0) and android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE != 0
        if (!isMultiLine && actionId != EditorInfo.IME_ACTION_NONE && actionId != EditorInfo.IME_ACTION_UNSPECIFIED) {
            ic.performEditorAction(actionId)
        } else {
            ic.commitText("\n", 1)
        }
        refreshIdleSuggestions()
    }

    fun onSuggestionSelected(word: String) {
        performKeyFeedback()
        val ic = currentInputConnection ?: return
        phoneticBuffer.clear()
        englishBuffer.clear()
        composingRaw = ""
        ic.commitText("$word ", 1)
        refreshIdleSuggestions()
    }

    fun cycleInputMode() {
        performKeyFeedback()
        commitActiveComposing()
        val next = preferences.settings.value.inputMode.next()
        preferences.setInputMode(next)
        symbolsPage = 0
        shiftState = ShiftState.OFF
        voiceLanguageTag = if (next == InputMode.ENGLISH) "en-US" else "bn-BD"
        refreshIdleSuggestions()
    }

    fun openPanel(panel: KeyboardPanel) {
        performKeyFeedback()
        commitActiveComposing()
        searchActive = false
        searchQuery = ""
        activePanel = if (activePanel == panel) KeyboardPanel.TYPING else panel
        if (activePanel == KeyboardPanel.GIPHY && giphyState is GiphyLoadState.Idle) {
            loadGiphy("")
        }
        if (activePanel == KeyboardPanel.CLIPBOARD) {
            clipboardManager.pruneExpiredNow()
            clipboardManager.captureFromSystemClipboard()
        }
    }

    fun toggleSearchInPanel(enabled: Boolean) {
        searchActive = enabled
        if (!enabled) {
            searchQuery = ""
            if (activePanel == KeyboardPanel.GIPHY) loadGiphy("")
        }
    }

    fun clearSearchQuery() {
        searchQuery = ""
        if (activePanel == KeyboardPanel.GIPHY) loadGiphy("")
    }

    fun loadGiphy(query: String) {
        giphyJob?.cancel()
        giphyJob = serviceScope.launch {
            giphyState = GiphyLoadState.Loading
            giphyState = GiphyRepository.fetchGifs(query)
        }
    }

    fun commitEmoji(emoji: String) {
        performKeyFeedback()
        commitActiveComposing()
        currentInputConnection?.commitText(emoji, 1)
        preferences.recordRecentEmoji(emoji)
    }

    fun pasteClipboardItem(text: String) {
        performKeyFeedback()
        commitActiveComposing()
        currentInputConnection?.commitText(text, 1)
    }

    fun sendKitchenMashup(leftEmoji: String, rightEmoji: String) {
        performKeyFeedback()
        commitActiveComposing()
        serviceScope.launch {
            val result = ImeMediaHelper.resolveOrRenderKitchenUri(this@KeyProImeService, leftEmoji, rightEmoji)
            if (result != null) {
                val (uri, mime) = result
                val ok = ImeMediaHelper.commitUri(
                    context = this@KeyProImeService,
                    inputConnection = currentInputConnection,
                    editorInfo = currentInputEditorInfo,
                    uri = uri,
                    mimeType = mime,
                    description = "Emoji Kitchen $leftEmoji + $rightEmoji"
                )
                if (!ok) {
                    currentInputConnection?.commitText("$leftEmoji$rightEmoji", 1)
                    imeStatusBanner = "App doesn't accept sticker images — inserted emojis instead"
                }
            }
        }
    }

    fun sendKitchenRecipe(recipe: KitchenRecipe) {
        sendKitchenMashup(recipe.left, recipe.right)
    }

    fun sendBuiltInSticker(sticker: BuiltInSticker) {
        performKeyFeedback()
        commitActiveComposing()
        serviceScope.launch {
            val uri = ImeMediaHelper.renderBuiltInStickerUri(this@KeyProImeService, sticker)
            if (uri != null) {
                val ok = ImeMediaHelper.commitUri(
                    context = this@KeyProImeService,
                    inputConnection = currentInputConnection,
                    editorInfo = currentInputEditorInfo,
                    uri = uri,
                    mimeType = "image/png",
                    description = sticker.text
                )
                if (!ok) {
                    currentInputConnection?.commitText("${sticker.emoji} ${sticker.text}", 1)
                    imeStatusBanner = "App doesn't accept sticker images — inserted text instead"
                }
            }
        }
    }

    fun sendCustomSticker(path: String) {
        performKeyFeedback()
        commitActiveComposing()
        val file = java.io.File(path)
        if (!file.exists()) return
        val uri = ImeMediaHelper.uriForFile(this, file)
        val ok = ImeMediaHelper.commitUri(
            context = this,
            inputConnection = currentInputConnection,
            editorInfo = currentInputEditorInfo,
            uri = uri,
            mimeType = "image/png",
            description = "Custom Sticker"
        )
        if (!ok) {
            imeStatusBanner = "This text field doesn't support image stickers"
        }
    }

    fun sendGiphyGif(item: GiphyMediaItem) {
        performKeyFeedback()
        commitActiveComposing()
        serviceScope.launch {
            imeStatusBanner = "Sending GIF..."
            val uri = ImeMediaHelper.downloadToContentUri(
                context = this@KeyProImeService,
                url = item.sendGifUrl,
                fileName = "giphy_${item.id}.gif"
            )
            imeStatusBanner = null
            if (uri != null) {
                val ok = ImeMediaHelper.commitUri(
                    context = this@KeyProImeService,
                    inputConnection = currentInputConnection,
                    editorInfo = currentInputEditorInfo,
                    uri = uri,
                    mimeType = "image/gif",
                    description = item.title
                )
                if (!ok) {
                    clipboardManager.copyToSystemClipboard(item.sendGifUrl)
                    imeStatusBanner = "App doesn't accept GIFs directly — link copied"
                }
            } else {
                Toast.makeText(this@KeyProImeService, "Couldn't fetch GIF", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun toggleVoiceTyping() {
        performKeyFeedback()
        commitActiveComposing()
        if (voiceController.state.value is VoiceUiState.Listening) {
            voiceController.stopListening()
            if (voiceHadPartial) {
                currentInputConnection?.finishComposingText()
                voiceHadPartial = false
            }
        } else {
            voiceController.startListening(voiceLanguageTag)
        }
    }

    fun toggleVoiceLanguage() {
        val nextLang = if (voiceLanguageTag == "bn-BD") "en-US" else "bn-BD"
        voiceLanguageTag = nextLang
        if (voiceController.state.value is VoiceUiState.Listening) {
            voiceController.startListening(nextLang)
        }
    }

    fun switchSystemKeyboard() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            switchToNextInputMethod(false)
        } else {
            @Suppress("DEPRECATION")
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as android.view.inputmethod.InputMethodManager
            imm.showInputMethodPicker()
        }
    }

    fun dismissStatusBanner() {
        imeStatusBanner = null
    }

    private fun commitActiveComposing() {
        val ic = currentInputConnection
        if (phoneticBuffer.isNotEmpty() || englishBuffer.isNotEmpty()) {
            ic?.finishComposingText()
        }
        phoneticBuffer.clear()
        englishBuffer.clear()
        composingRaw = ""
    }

    private fun resetBuffers(commitComposing: Boolean) {
        if (commitComposing) {
            commitActiveComposing()
        } else {
            phoneticBuffer.clear()
            englishBuffer.clear()
            composingRaw = ""
        }
    }

    private fun refreshIdleSuggestions() {
        suggestions = when (preferences.settings.value.inputMode) {
            InputMode.ENGLISH -> EnglishSuggestionEngine.suggest("")
            InputMode.BANGLA_PHONETIC -> listOf("আমি", "কেমন", "ভালো", "ধন্যবাদ", "বাংলা")
            InputMode.BANGLA_DIRECT -> listOf("আমি", "তুমি", "বাংলা", "ধন্যবাদ", "শুভ")
        }
    }

    private fun performKeyFeedback() {
        val settings = preferences.settings.value
        if (settings.hapticFeedback) {
            vibrator?.let { vib ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    vib.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    @Suppress("DEPRECATION")
                    vib.vibrate(VibrationEffect.createOneShot(12L, VibrationEffect.DEFAULT_AMPLITUDE))
                }
            }
        }
        if (settings.soundFeedback) {
            audioManager?.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.45f)
        }
    }
}
