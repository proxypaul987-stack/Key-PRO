package com.example.ime.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Gif
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.clipboard.ClipboardHistoryManager
import com.example.data.prefs.KeyProPreferences
import com.example.data.theme.KeyboardTheme
import com.example.ime.KeyProImeService
import com.example.ime.KeyboardPanel
import com.example.ime.VoiceTypingController
import com.example.ime.VoiceUiState

@Composable
fun KeyboardRoot(
    service: KeyProImeService,
    preferences: KeyProPreferences,
    clipboardManager: ClipboardHistoryManager,
    voiceController: VoiceTypingController
) {
    val settings by preferences.settings.collectAsState()
    val theme = settings.theme
    val voiceState by voiceController.state.collectAsState()
    val clipboardEntries by clipboardManager.entries.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(theme.backgroundColor, theme.backgroundSecondaryColor)
                )
            )
            .navigationBarsPadding()
            .padding(bottom = 4.dp)
    ) {
        // Optional transient banner (e.g. when target field rejects rich images)
        AnimatedVisibility(visible = service.imeStatusBanner != null) {
            service.imeStatusBanner?.let { msg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(theme.accentKeyColor.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = msg,
                        color = theme.keyTextColor,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = theme.keyTextColor,
                        modifier = Modifier
                            .size(18.dp)
                            .clickable { service.dismissStatusBanner() }
                    )
                }
            }
        }

        // Top Toolbar or Suggestion Strip
        TopBarOrSuggestions(
            service = service,
            theme = theme,
            modeBadge = settings.inputMode.badge,
            voiceState = voiceState
        )

        // Voice Listening Banner when active or errored
        if (voiceState !is VoiceUiState.Idle) {
            VoiceOverlayBar(
                voiceState = voiceState,
                voiceLangTag = service.voiceLanguageTag,
                theme = theme,
                onToggleLanguage = { service.toggleVoiceLanguage() },
                onStop = { service.toggleVoiceTyping() },
                onRetry = { service.toggleVoiceTyping() },
                onDismissError = { voiceController.dismissError() }
            )
        }

        // Panel Area
        when (service.activePanel) {
            KeyboardPanel.TYPING -> {
                TypingKeyboardView(
                    theme = theme,
                    inputMode = settings.inputMode,
                    shiftState = service.shiftState,
                    symbolsPage = service.symbolsPage,
                    showBorders = settings.showKeyBorders,
                    showNumberRow = settings.showNumberRow,
                    showPhoneticHints = settings.showPhoneticHints,
                    keyHeightDp = settings.keyHeightPreset.keyHeightDp,
                    onKeyPressed = { service.onKeyPressed(it) },
                    onLongPressSpace = { service.switchSystemKeyboard() }
                )
            }
            else -> {
                RichPanelHost(
                    service = service,
                    theme = theme,
                    settings = settings,
                    clipboardEntries = clipboardEntries,
                    preferences = preferences,
                    clipboardManager = clipboardManager
                )
                // If user tapped search inside Emoji/Stickers/Giphy, keep compact typing keyboard underneath
                if (service.searchActive) {
                    TypingKeyboardView(
                        theme = theme,
                        inputMode = com.example.data.prefs.InputMode.ENGLISH,
                        shiftState = service.shiftState,
                        symbolsPage = 0,
                        showBorders = settings.showKeyBorders,
                        showNumberRow = false,
                        showPhoneticHints = false,
                        keyHeightDp = 42,
                        onKeyPressed = { service.onKeyPressed(it) },
                        onLongPressSpace = { service.toggleSearchInPanel(false) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TopBarOrSuggestions(
    service: KeyProImeService,
    theme: KeyboardTheme,
    modeBadge: String,
    voiceState: VoiceUiState
) {
    val isComposing = service.composingRaw.isNotEmpty()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .background(theme.toolbarBgColor)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isComposing && service.activePanel == KeyboardPanel.TYPING) {
            // Composing preview badge + clickable candidate chips
            Text(
                text = service.composingRaw,
                color = theme.accentKeyColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(theme.suggestionChipColor, RoundedCornerShape(8.dp))
                    .padding(horizontal = 7.dp, vertical = 4.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                service.suggestions.forEachIndexed { idx, word ->
                    Text(
                        text = word,
                        color = if (idx == 0) theme.accentKeyTextColor else theme.keyTextColor,
                        fontSize = 14.sp,
                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (idx == 0) theme.accentKeyColor else theme.suggestionChipColor)
                            .clickable { service.onSuggestionSelected(word) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        } else {
            // Quick Feature Toolbar
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Language / Phonetic Mode Switch Pill
                Box(
                    modifier = Modifier
                        .testTag("ime_mode_pill")
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.accentKeyColor.copy(alpha = 0.2f))
                        .clickable { service.cycleInputMode() }
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = modeBadge,
                        color = theme.accentKeyColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                ToolbarIcon(
                    icon = if (service.activePanel == KeyboardPanel.EMOJI) Icons.Default.Keyboard else Icons.Default.EmojiEmotions,
                    contentDescription = "Emoji",
                    active = service.activePanel == KeyboardPanel.EMOJI,
                    theme = theme,
                    onClick = { service.openPanel(KeyboardPanel.EMOJI) }
                )
                ToolbarIcon(
                    icon = Icons.Default.AutoAwesome,
                    contentDescription = "Emoji Kitchen",
                    active = service.activePanel == KeyboardPanel.KITCHEN,
                    theme = theme,
                    onClick = { service.openPanel(KeyboardPanel.KITCHEN) }
                )
                ToolbarIcon(
                    icon = Icons.Default.StickyNote2,
                    contentDescription = "Stickers",
                    active = service.activePanel == KeyboardPanel.STICKERS,
                    theme = theme,
                    onClick = { service.openPanel(KeyboardPanel.STICKERS) }
                )
                ToolbarIcon(
                    icon = Icons.Default.Gif,
                    contentDescription = "GIPHY",
                    active = service.activePanel == KeyboardPanel.GIPHY,
                    theme = theme,
                    onClick = { service.openPanel(KeyboardPanel.GIPHY) }
                )
                ToolbarIcon(
                    icon = Icons.Default.ContentPaste,
                    contentDescription = "Clipboard",
                    active = service.activePanel == KeyboardPanel.CLIPBOARD,
                    theme = theme,
                    onClick = { service.openPanel(KeyboardPanel.CLIPBOARD) }
                )
                ToolbarIcon(
                    icon = Icons.Default.Palette,
                    contentDescription = "Themes",
                    active = service.activePanel == KeyboardPanel.THEMES,
                    theme = theme,
                    onClick = { service.openPanel(KeyboardPanel.THEMES) }
                )
            }
        }

        // Always-accessible Voice Typing Mic button on top right
        val isListening = voiceState is VoiceUiState.Listening
        IconButton(
            onClick = { service.toggleVoiceTyping() },
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(if (isListening) theme.accentKeyColor else theme.suggestionChipColor)
        ) {
            Icon(
                imageVector = if (isListening) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = "Voice Typing",
                tint = if (isListening) theme.accentKeyTextColor else theme.accentKeyColor,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ToolbarIcon(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    theme: KeyboardTheme,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) theme.accentKeyColor else androidx.compose.ui.graphics.Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) theme.accentKeyTextColor else theme.keyTextColor.copy(alpha = 0.85f),
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun VoiceOverlayBar(
    voiceState: VoiceUiState,
    voiceLangTag: String,
    theme: KeyboardTheme,
    onToggleLanguage: () -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onDismissError: () -> Unit
) {
    val rms = (voiceState as? VoiceUiState.Listening)?.rmsLevel ?: 0f
    val pulse by animateFloatAsState(targetValue = 1f + rms * 0.35f, label = "voicePulse")

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.specialKeyColor)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (voiceState) {
            is VoiceUiState.Listening -> {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .scale(pulse)
                        .clip(CircleShape)
                        .background(theme.accentKeyColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = null,
                        tint = theme.accentKeyTextColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (voiceState.partialText.isBlank()) "Listening... Speak now" else voiceState.partialText,
                        color = theme.keyTextColor,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = if (voiceLangTag == "bn-BD") "বাংলা" else "EN",
                    color = theme.accentKeyTextColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(theme.accentKeyColor)
                        .clickable(onClick = onToggleLanguage)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardReturn,
                    contentDescription = "Stop listening",
                    tint = theme.keyTextColor,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onStop)
                )
            }
            is VoiceUiState.Error -> {
                Text(
                    text = voiceState.message,
                    color = theme.keyTextColor,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Retry",
                    color = theme.accentKeyColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                )
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Dismiss",
                    tint = theme.secondaryLabelColor,
                    modifier = Modifier
                        .size(18.dp)
                        .clickable(onClick = onDismissError)
                )
            }
            VoiceUiState.Idle -> {}
        }
    }
}
