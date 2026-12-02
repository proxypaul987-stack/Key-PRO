package com.example

import com.example.data.clipboard.ClipboardEntry
import com.example.data.clipboard.ClipboardHistoryManager
import com.example.data.emoji.EmojiCatalog
import com.example.engine.BanglaPhoneticEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KeyProUnitTests {

    @Test
    fun banglaPhonetic_commonAndRuleBasedWords_transliterateAccurately() {
        assertEquals("আমি", BanglaPhoneticEngine.transliterate("ami"))
        assertEquals("বাংলা", BanglaPhoneticEngine.transliterate("bangla"))
        assertEquals("কেমন", BanglaPhoneticEngine.transliterate("kemon"))
        assertEquals("ভালো", BanglaPhoneticEngine.transliterate("bhalo"))
        assertEquals("ধন্যবাদ", BanglaPhoneticEngine.transliterate("dhonnobad"))
        assertEquals("প্রাণ", BanglaPhoneticEngine.transliterate("pran"))
        assertEquals("কলম", BanglaPhoneticEngine.transliterate("kolom"))
        assertEquals("বাংলাদেশ", BanglaPhoneticEngine.transliterate("bangladesh"))
    }

    @Test
    fun banglaPhonetic_suggestionsIncludeVariantsAndRawFallback() {
        val suggestions = BanglaPhoneticEngine.transliterateWithSuggestions("ki")
        assertTrue(suggestions.contains("কি"))
        assertTrue(suggestions.contains("কী"))
        assertTrue(suggestions.contains("ki"))
    }

    @Test
    fun emojiSearch_supportsEnglishAndBanglaKeywords() {
        val loveResults = EmojiCatalog.search("ভালোবাসা")
        assertTrue(loveResults.any { it.unicode == "❤️" })

        val fireResults = EmojiCatalog.search("fire")
        assertTrue(fireResults.any { it.unicode == "🔥" })
    }

    @Test
    fun clipboardEntry_respectsSixHourWindowAndPinnedStatus() {
        val now = 1_700_000_000_000L
        val fiveHoursAgo = now - (5L * 60L * 60L * 1000L)
        val unpinned = ClipboardEntry("1", "hello", fiveHoursAgo, isPinned = false)
        assertTrue(unpinned.remainingMillis(now) > 0L)
        assertEquals("1h 0m", unpinned.expiryBadge(now))

        val pinnedOld = ClipboardEntry("2", "pin", now - (ClipboardHistoryManager.SIX_HOURS_MS * 10), isPinned = true)
        assertEquals(Long.MAX_VALUE, pinnedOld.remainingMillis(now))
        assertEquals("Pinned", pinnedOld.expiryBadge(now))
    }
}
