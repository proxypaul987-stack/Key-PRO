package com.example.engine

import androidx.compose.runtime.Immutable

enum class KeyActionType {
    CHAR,
    SHIFT,
    BACKSPACE,
    SYMBOLS,
    SPACE,
    ENTER,
    MODE_SWITCH,
    EMOJI_PANEL
}

@Immutable
data class KeySpec(
    val label: String,
    val output: String = label,
    val hint: String? = null,
    val altChars: List<String> = emptyList(),
    val weight: Float = 1f,
    val action: KeyActionType = KeyActionType.CHAR
)

object KeyboardLayouts {

    val englishNumberRow: List<KeySpec> = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        .map { KeySpec(label = it) }

    val banglaNumberRow: List<KeySpec> = listOf("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০")
        .mapIndexed { idx, bn -> KeySpec(label = bn, hint = idx.plus(1).rem(10).toString()) }

    val englishLowerRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("q", hint = "1"), KeySpec("w", hint = "2"), KeySpec("e", hint = "3", altChars = listOf("é", "è", "ê")),
            KeySpec("r", hint = "4"), KeySpec("t", hint = "5"), KeySpec("y", hint = "6"),
            KeySpec("u", hint = "7", altChars = listOf("ú", "ü")), KeySpec("i", hint = "8", altChars = listOf("í", "î")),
            KeySpec("o", hint = "9", altChars = listOf("ó", "ö")), KeySpec("p", hint = "0")
        ),
        listOf(
            KeySpec("a", altChars = listOf("@", "á", "à")), KeySpec("s", altChars = listOf("$", "ß")),
            KeySpec("d"), KeySpec("f"), KeySpec("g"), KeySpec("h"),
            KeySpec("j"), KeySpec("k"), KeySpec("l")
        ),
        listOf(
            KeySpec("⇧", weight = 1.45f, action = KeyActionType.SHIFT),
            KeySpec("z"), KeySpec("x"), KeySpec("c", altChars = listOf("ç")),
            KeySpec("v"), KeySpec("b"), KeySpec("n", altChars = listOf("ñ")), KeySpec("m"),
            KeySpec("⌫", weight = 1.45f, action = KeyActionType.BACKSPACE)
        )
    )

    val englishUpperRows: List<List<KeySpec>> = listOf(
        listOf("Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P").map { KeySpec(it) },
        listOf("A", "S", "D", "F", "G", "H", "J", "K", "L").map { KeySpec(it) },
        listOf(
            KeySpec("⇧", weight = 1.45f, action = KeyActionType.SHIFT),
            KeySpec("Z"), KeySpec("X"), KeySpec("C"), KeySpec("V"),
            KeySpec("B"), KeySpec("N"), KeySpec("M"),
            KeySpec("⌫", weight = 1.45f, action = KeyActionType.BACKSPACE)
        )
    )

    val phoneticLowerRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("q", hint = "ক"), KeySpec("w", hint = "ও"), KeySpec("e", hint = "ে"),
            KeySpec("r", hint = "র"), KeySpec("t", hint = "ত", altChars = listOf("T")),
            KeySpec("y", hint = "য়"), KeySpec("u", hint = "ু", altChars = listOf("U")),
            KeySpec("i", hint = "ি", altChars = listOf("I")), KeySpec("o", hint = "অ", altChars = listOf("O")),
            KeySpec("p", hint = "প")
        ),
        listOf(
            KeySpec("a", hint = "া"), KeySpec("s", hint = "স", altChars = listOf("S")),
            KeySpec("d", hint = "দ", altChars = listOf("D")), KeySpec("f", hint = "ফ"),
            KeySpec("g", hint = "গ"), KeySpec("h", hint = "হ"), KeySpec("j", hint = "জ"),
            KeySpec("k", hint = "ক"), KeySpec("l", hint = "ল")
        ),
        listOf(
            KeySpec("⇧", weight = 1.45f, action = KeyActionType.SHIFT),
            KeySpec("z", hint = "য"), KeySpec("x", hint = "ক্স"), KeySpec("c", hint = "চ"),
            KeySpec("v", hint = "ভ"), KeySpec("b", hint = "ব"),
            KeySpec("n", hint = "ন", altChars = listOf("N")), KeySpec("m", hint = "ম"),
            KeySpec("⌫", weight = 1.45f, action = KeyActionType.BACKSPACE)
        )
    )

    val phoneticUpperRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("Q", hint = "ক"), KeySpec("W", hint = "্ব"), KeySpec("E", hint = "এ"),
            KeySpec("R", hint = "ড়"), KeySpec("T", hint = "ট"), KeySpec("Y", hint = "য়"),
            KeySpec("U", hint = "ূ"), KeySpec("I", hint = "ী"), KeySpec("O", hint = "ো"),
            KeySpec("P", hint = "প")
        ),
        listOf(
            KeySpec("A", hint = "আ"), KeySpec("S", hint = "শ"), KeySpec("D", hint = "ড"),
            KeySpec("F", hint = "ফ"), KeySpec("G", hint = "ঘ"), KeySpec("H", hint = "ঃ"),
            KeySpec("J", hint = "ঝ"), KeySpec("K", hint = "খ"), KeySpec("L", hint = "ল")
        ),
        listOf(
            KeySpec("⇧", weight = 1.45f, action = KeyActionType.SHIFT),
            KeySpec("Z", hint = "য"), KeySpec("X", hint = "ক্ষ"), KeySpec("C", hint = "ছ"),
            KeySpec("V", hint = "ভ"), KeySpec("B", hint = "ভ"), KeySpec("N", hint = "ণ"),
            KeySpec("M", hint = "ম"),
            KeySpec("⌫", weight = 1.45f, action = KeyActionType.BACKSPACE)
        )
    )

    // Bangla Direct Layout (Probhat-inspired clear mobile 3-row layout)
    val banglaDirectRows: List<List<KeySpec>> = listOf(
        listOf(
            KeySpec("দ", altChars = listOf("ধ")), KeySpec("ূ", altChars = listOf("ঊ")),
            KeySpec("ী", altChars = listOf("ঈ")), KeySpec("র", altChars = listOf("ড়")),
            KeySpec("ট", altChars = listOf("ঠ")), KeySpec("এ", altChars = listOf("ঐ")),
            KeySpec("ু", altChars = listOf("উ")), KeySpec("ি", altChars = listOf("ই")),
            KeySpec("ও", altChars = listOf("ঔ")), KeySpec("প", altChars = listOf("ফ"))
        ),
        listOf(
            KeySpec("া", altChars = listOf("অ", "আ")), KeySpec("স", altChars = listOf("শ", "ষ")),
            KeySpec("ড", altChars = listOf("ঢ")), KeySpec("ত", altChars = listOf("থ")),
            KeySpec("গ", altChars = listOf("ঘ")), KeySpec("হ", altChars = listOf("ঃ")),
            KeySpec("জ", altChars = listOf("ঝ")), KeySpec("ক", altChars = listOf("খ")),
            KeySpec("ল", altChars = listOf("ং"))
        ),
        listOf(
            KeySpec("⇧", weight = 1.35f, action = KeyActionType.SHIFT),
            KeySpec("য়", altChars = listOf("য")), KeySpec("ঙ", altChars = listOf("ঞ")),
            KeySpec("চ", altChars = listOf("ছ")), KeySpec("ভ", altChars = listOf("ঁ")),
            KeySpec("ব"), KeySpec("ন", altChars = listOf("ণ")), KeySpec("ম"),
            KeySpec("্", hint = "যুক্ত"),
            KeySpec("⌫", weight = 1.35f, action = KeyActionType.BACKSPACE)
        )
    )

    val banglaDirectShiftRows: List<List<KeySpec>> = listOf(
        listOf("ধ", "ঊ", "ঈ", "ড়", "ঠ", "ঐ", "উ", "ই", "ঔ", "ফ").map { KeySpec(it) },
        listOf("আ", "শ", "ঢ", "থ", "ঘ", "ঃ", "ঝ", "খ", "ং").map { KeySpec(it) },
        listOf(
            KeySpec("⇧", weight = 1.35f, action = KeyActionType.SHIFT),
            KeySpec("য"), KeySpec("ঞ"), KeySpec("ছ"), KeySpec("ঁ"),
            KeySpec("ঋ"), KeySpec("ণ"), KeySpec("ষ"), KeySpec("ৎ"),
            KeySpec("⌫", weight = 1.35f, action = KeyActionType.BACKSPACE)
        )
    )

    val symbolsPage1Rows: List<List<KeySpec>> = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0").map { KeySpec(it) },
        listOf("@", "#", "$", "_", "&", "-", "+", "(", ")", "/").map { KeySpec(it) },
        listOf(
            KeySpec("=\\<", weight = 1.45f, action = KeyActionType.SYMBOLS),
            KeySpec("*"), KeySpec("\""), KeySpec("'"), KeySpec(":"),
            KeySpec(";"), KeySpec("!"), KeySpec("?"),
            KeySpec("⌫", weight = 1.45f, action = KeyActionType.BACKSPACE)
        )
    )

    val symbolsPage2Rows: List<List<KeySpec>> = listOf(
        listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "∆").map { KeySpec(it) },
        listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\").map { KeySpec(it) },
        listOf(
            KeySpec("?123", weight = 1.45f, action = KeyActionType.SYMBOLS),
            KeySpec("%"), KeySpec("©"), KeySpec("®"), KeySpec("™"),
            KeySpec("✓"), KeySpec("["), KeySpec("]"),
            KeySpec("⌫", weight = 1.45f, action = KeyActionType.BACKSPACE)
        )
    )

    fun bottomRow(isBangla: Boolean, modeBadge: String, symbolsActive: Boolean): List<KeySpec> = listOf(
        KeySpec(if (symbolsActive) "ABC" else "?123", weight = 1.35f, action = KeyActionType.SYMBOLS),
        KeySpec("☺", weight = 1.0f, action = KeyActionType.EMOJI_PANEL),
        KeySpec(if (isBangla) "।" else ",", weight = 0.9f),
        KeySpec(modeBadge, output = " ", weight = 3.6f, action = KeyActionType.SPACE),
        KeySpec(".", weight = 0.9f, altChars = listOf("!", "?", "।", "...")),
        KeySpec("🌐", weight = 1.0f, action = KeyActionType.MODE_SWITCH),
        KeySpec("↵", weight = 1.45f, action = KeyActionType.ENTER)
    )
}
