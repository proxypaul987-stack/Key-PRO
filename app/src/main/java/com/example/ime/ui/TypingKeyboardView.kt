package com.example.ime.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.example.data.prefs.InputMode
import com.example.data.theme.KeyboardTheme
import com.example.engine.KeyActionType
import com.example.engine.KeySpec
import com.example.engine.KeyboardLayouts
import com.example.ime.ShiftState

@Composable
fun TypingKeyboardView(
    theme: KeyboardTheme,
    inputMode: InputMode,
    shiftState: ShiftState,
    symbolsPage: Int,
    showBorders: Boolean,
    showNumberRow: Boolean,
    showPhoneticHints: Boolean,
    keyHeightDp: Int,
    onKeyPressed: (KeySpec) -> Unit,
    onLongPressSpace: () -> Unit
) {
    val isBangla = inputMode != InputMode.ENGLISH
    val shifted = shiftState != ShiftState.OFF

    val rows = remember(inputMode, shifted, symbolsPage) {
        when (symbolsPage) {
            1 -> KeyboardLayouts.symbolsPage1Rows
            2 -> KeyboardLayouts.symbolsPage2Rows
            else -> when (inputMode) {
                InputMode.ENGLISH -> if (shifted) KeyboardLayouts.englishUpperRows else KeyboardLayouts.englishLowerRows
                InputMode.BANGLA_PHONETIC -> if (shifted) KeyboardLayouts.phoneticUpperRows else KeyboardLayouts.phoneticLowerRows
                InputMode.BANGLA_DIRECT -> if (shifted) KeyboardLayouts.banglaDirectShiftRows else KeyboardLayouts.banglaDirectRows
            }
        }
    }

    val bottomRow = remember(isBangla, inputMode, symbolsPage) {
        KeyboardLayouts.bottomRow(
            isBangla = isBangla,
            modeBadge = inputMode.displayName,
            symbolsActive = symbolsPage > 0
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (showNumberRow && symbolsPage == 0) {
            val numRow = if (inputMode == InputMode.BANGLA_DIRECT) {
                KeyboardLayouts.banglaNumberRow
            } else {
                KeyboardLayouts.englishNumberRow
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                numRow.forEach { key ->
                    KeyCap(
                        key = key,
                        theme = theme,
                        showBorders = showBorders,
                        showHint = showPhoneticHints,
                        heightDp = (keyHeightDp - 10).coerceAtLeast(34),
                        shiftState = shiftState,
                        onPress = { onKeyPressed(key) },
                        onAltSelect = { alt -> onKeyPressed(key.copy(output = alt, action = KeyActionType.CHAR)) },
                        modifier = Modifier.weight(key.weight)
                    )
                }
            }
        }

        rows.forEachIndexed { rowIndex, rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (rowIndex == 1 && rowKeys.size == 9) {
                    Spacer(modifier = Modifier.weight(0.45f))
                }
                rowKeys.forEach { key ->
                    KeyCap(
                        key = key,
                        theme = theme,
                        showBorders = showBorders,
                        showHint = showPhoneticHints && (inputMode == InputMode.BANGLA_PHONETIC || inputMode == InputMode.ENGLISH),
                        heightDp = keyHeightDp,
                        shiftState = shiftState,
                        onPress = { onKeyPressed(key) },
                        onAltSelect = { alt -> onKeyPressed(key.copy(output = alt, action = KeyActionType.CHAR)) },
                        modifier = Modifier.weight(key.weight)
                    )
                }
                if (rowIndex == 1 && rowKeys.size == 9) {
                    Spacer(modifier = Modifier.weight(0.45f))
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            bottomRow.forEach { key ->
                KeyCap(
                    key = key,
                    theme = theme,
                    showBorders = showBorders,
                    showHint = false,
                    heightDp = keyHeightDp,
                    shiftState = shiftState,
                    onPress = { onKeyPressed(key) },
                    onAltSelect = { alt -> onKeyPressed(key.copy(output = alt, action = KeyActionType.CHAR)) },
                    onSpaceLongPress = if (key.action == KeyActionType.SPACE) onLongPressSpace else null,
                    modifier = Modifier.weight(key.weight)
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun KeyCap(
    key: KeySpec,
    theme: KeyboardTheme,
    showBorders: Boolean,
    showHint: Boolean,
    heightDp: Int,
    shiftState: ShiftState,
    onPress: () -> Unit,
    onAltSelect: (String) -> Unit,
    onSpaceLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    var showAltPopup by remember { mutableStateOf(false) }

    val isAccent = key.action == KeyActionType.ENTER ||
        (key.action == KeyActionType.SHIFT && shiftState == ShiftState.CAPS)
    val isSpecial = key.action != KeyActionType.CHAR && key.action != KeyActionType.SPACE

    val bgColor = when {
        pressed -> theme.keyPressedColor
        isAccent -> theme.accentKeyColor
        isSpecial -> theme.specialKeyColor
        else -> theme.keyColor
    }
    val textColor = when {
        isAccent -> theme.accentKeyTextColor
        key.action == KeyActionType.SHIFT && shiftState == ShiftState.SINGLE -> theme.accentKeyColor
        else -> theme.keyTextColor
    }

    val shape = RoundedCornerShape(8.dp)
    val borderMod = if (showBorders) {
        Modifier.border(0.8.dp, theme.borderColor.copy(alpha = 0.55f), shape)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .height(heightDp.dp)
            .clip(shape)
            .background(bgColor)
            .then(borderMod)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null, // zero ripple allocation for fastest touch latency
                onClick = onPress,
                onLongClick = {
                    if (onSpaceLongPress != null) {
                        onSpaceLongPress()
                    } else if (key.altChars.isNotEmpty()) {
                        showAltPopup = true
                    } else if (!key.hint.isNullOrEmpty() && key.action == KeyActionType.CHAR) {
                        onAltSelect(key.hint)
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (key.action == KeyActionType.SPACE) {
            Text(
                text = key.label,
                color = theme.secondaryLabelColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        } else {
            Box(modifier = Modifier.padding(horizontal = 2.dp)) {
                if (showHint && !key.hint.isNullOrEmpty()) {
                    Text(
                        text = key.hint,
                        color = theme.secondaryLabelColor,
                        fontSize = 9.sp,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(start = 16.dp)
                    )
                }
                Text(
                    text = key.label,
                    color = textColor,
                    fontSize = if (key.label.length > 2) 13.sp else 18.sp,
                    fontWeight = if (isSpecial) FontWeight.SemiBold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        if (showAltPopup && key.altChars.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopCenter,
                onDismissRequest = { showAltPopup = false }
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.backgroundSecondaryColor)
                        .border(1.dp, theme.accentKeyColor, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    key.altChars.forEach { alt ->
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(38.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(theme.keyColor)
                                .combinedClickable(
                                    onClick = {
                                        showAltPopup = false
                                        onAltSelect(alt)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = alt,
                                color = theme.keyTextColor,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
