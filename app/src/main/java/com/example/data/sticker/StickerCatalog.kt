package com.example.data.sticker

import androidx.compose.runtime.Immutable

enum class StickerPack(val title: String) {
    BANGLA("Bangla Vibes"),
    REACTIONS("Reactions")
}

@Immutable
data class BuiltInSticker(
    val id: String,
    val pack: StickerPack,
    val emoji: String,
    val text: String,
    val bgStartHex: Long,
    val bgEndHex: Long,
    val textColorHex: Long = 0xFFFFFFFF,
    val tags: String
)

object StickerCatalog {

    val all: List<BuiltInSticker> = listOf(
        // Bangla Vibes
        BuiltInSticker("bn_darun", StickerPack.BANGLA, "🔥", "দারুণ!", 0xFF0F766E, 0xFF14B8A6, tags = "darun awesome দারুণ"),
        BuiltInSticker("bn_ki_khobor", StickerPack.BANGLA, "👋", "কি খবর?", 0xFF1D4ED8, 0xFF38BDF8, tags = "ki khobor hello কি খবর"),
        BuiltInSticker("bn_valobasha", StickerPack.BANGLA, "❤️", "ভালোবাসা", 0xFFBE123C, 0xFFFB7185, tags = "valobasha love ভালোবাসা"),
        BuiltInSticker("bn_haha", StickerPack.BANGLA, "😂", "হাহাহা!", 0xFFD97706, 0xFFFBBF24, 0xFF1E1B18, tags = "haha lol হাসি হাহা"),
        BuiltInSticker("bn_shuvo_shokal", StickerPack.BANGLA, "☀️", "শুভ সকাল", 0xFFEA580C, 0xFFFDBA74, 0xFF1E1B18, tags = "shuvo shokal morning শুভ সকাল"),
        BuiltInSticker("bn_ok_boss", StickerPack.BANGLA, "😎", "ওকে বস!", 0xFF312E81, 0xFF818CF8, tags = "ok boss cool ওকে বস"),
        BuiltInSticker("bn_dhonnobad", StickerPack.BANGLA, "🙏", "ধন্যবাদ", 0xFF047857, 0xFF34D399, tags = "dhonnobad thanks ধন্যবাদ"),
        BuiltInSticker("bn_cholo", StickerPack.BANGLA, "🚀", "চলো যাই!", 0xFF7C3AED, 0xFFC084FC, tags = "cholo go চলো"),

        // Reactions
        BuiltInSticker("rx_gg", StickerPack.REACTIONS, "🏆", "GG!", 0xFF1E293B, 0xFF06B6D4, tags = "gg win game"),
        BuiltInSticker("rx_miss_u", StickerPack.REACTIONS, "🥺", "Miss You", 0xFF831843, 0xFFF472B6, tags = "miss you cute"),
        BuiltInSticker("rx_brb", StickerPack.REACTIONS, "☕", "BRB", 0xFF78350F, 0xFFF59E0B, tags = "brb coffee tea"),
        BuiltInSticker("rx_wow", StickerPack.REACTIONS, "🤯", "OMG!", 0xFF581C87, 0xFFE879F9, tags = "omg wow shock"),
        BuiltInSticker("rx_love", StickerPack.REACTIONS, "💖", "Love It", 0xFF9F1239, 0xFFFB7185, tags = "love heart"),
        BuiltInSticker("rx_party", StickerPack.REACTIONS, "🥳", "Party!", 0xFF4338CA, 0xFF22D3EE, tags = "party celebrate"),
        BuiltInSticker("rx_sleep", StickerPack.REACTIONS, "😴", "Good Night", 0xFF0F172A, 0xFF334155, tags = "sleep night"),
        BuiltInSticker("rx_100", StickerPack.REACTIONS, "💯", "100% Real", 0xFF064E3B, 0xFF10B981, tags = "100 real")
    )

    fun search(query: String): List<BuiltInSticker> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter {
            it.text.contains(q, ignoreCase = true) || it.tags.contains(q, ignoreCase = true)
        }
    }
}
