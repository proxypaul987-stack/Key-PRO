package com.example.data.emoji

import androidx.compose.runtime.Immutable

enum class EmojiCategory(val label: String, val icon: String) {
    RECENT("Recent", "🕒"),
    SMILEYS("Smileys", "😀"),
    HEARTS("Love", "❤️"),
    GESTURES("Hands", "👍"),
    ANIMALS("Nature", "🐱"),
    FOOD("Food", "🍕"),
    CELEBRATION("Fun", "🎉")
}

@Immutable
data class EmojiItem(
    val unicode: String,
    val category: EmojiCategory,
    val keywords: String // bilingual English + Bangla searchable keywords
)

@Immutable
data class KitchenRecipe(
    val left: String,
    val right: String,
    val date: String,
    val leftCode: String,
    val rightCode: String,
    val title: String
) {
    val gstaticUrl: String
        get() = "https://www.gstatic.com/android/keyboard/emojikitchen/$date/${leftCode}/${leftCode}_${rightCode}.png"
}

object EmojiCatalog {

    val all: List<EmojiItem> = listOf(
        // Smileys
        EmojiItem("😀", EmojiCategory.SMILEYS, "grin smile happy hasi হাসি খুশি"),
        EmojiItem("😃", EmojiCategory.SMILEYS, "happy smile joy hasi হাসি"),
        EmojiItem("😄", EmojiCategory.SMILEYS, "laugh smile happy হাসি আনন্দ"),
        EmojiItem("😁", EmojiCategory.SMILEYS, "grin teeth smile হাসি"),
        EmojiItem("😆", EmojiCategory.SMILEYS, "laugh haha lol হাসি হাহা"),
        EmojiItem("😅", EmojiCategory.SMILEYS, "sweat nervous laugh হাসি"),
        EmojiItem("🤣", EmojiCategory.SMILEYS, "rofl laugh funny lol হাহা হাসি"),
        EmojiItem("😂", EmojiCategory.SMILEYS, "joy tears laugh crying lol হাহা কান্না হাসি"),
        EmojiItem("🙂", EmojiCategory.SMILEYS, "smile slight মিষ্টি হাসি"),
        EmojiItem("🙃", EmojiCategory.SMILEYS, "upside down silly মজা"),
        EmojiItem("😉", EmojiCategory.SMILEYS, "wink flirt চোখ মারে"),
        EmojiItem("😊", EmojiCategory.SMILEYS, "blush happy cute মিষ্টি খুশি"),
        EmojiItem("😇", EmojiCategory.SMILEYS, "angel halo innocent ভালো"),
        EmojiItem("🥰", EmojiCategory.SMILEYS, "love hearts adore ভালোবাসা আদর"),
        EmojiItem("😍", EmojiCategory.SMILEYS, "heart eyes love crush ভালোবাসা পছন্দ"),
        EmojiItem("🤩", EmojiCategory.SMILEYS, "star struck amazed দারুণ ওয়াও"),
        EmojiItem("😘", EmojiCategory.SMILEYS, "kiss love চুমু ভালোবাসা"),
        EmojiItem("😋", EmojiCategory.SMILEYS, "yum delicious tasty মজা খাবার"),
        EmojiItem("😜", EmojiCategory.SMILEYS, "tongue wink crazy দুষ্টু"),
        EmojiItem("🤪", EmojiCategory.SMILEYS, "zany crazy fun পাগল মজা"),
        EmojiItem("🤗", EmojiCategory.SMILEYS, "hug warm জড়িয়ে"),
        EmojiItem("🤭", EmojiCategory.SMILEYS, "giggle oops মুখ"),
        EmojiItem("🤫", EmojiCategory.SMILEYS, "shh quiet secret চুপ"),
        EmojiItem("🤔", EmojiCategory.SMILEYS, "think hmm wonder চিন্তা ভাবনা"),
        EmojiItem("🤐", EmojiCategory.SMILEYS, "zip mouth silent চুপ"),
        EmojiItem("😐", EmojiCategory.SMILEYS, "neutral meh উদাসীন"),
        EmojiItem("😑", EmojiCategory.SMILEYS, "expressionless blank"),
        EmojiItem("😏", EmojiCategory.SMILEYS, "smirk cool ভাব"),
        EmojiItem("🙄", EmojiCategory.SMILEYS, "eye roll annoyed বিরক্ত"),
        EmojiItem("😔", EmojiCategory.SMILEYS, "sad pensive মন খারাপ"),
        EmojiItem("😴", EmojiCategory.SMILEYS, "sleep tired zzz ঘুম"),
        EmojiItem("😷", EmojiCategory.SMILEYS, "mask sick অসুস্থ"),
        EmojiItem("🤒", EmojiCategory.SMILEYS, "fever sick জ্বর"),
        EmojiItem("🤕", EmojiCategory.SMILEYS, "hurt bandage ব্যথা"),
        EmojiItem("🤢", EmojiCategory.SMILEYS, "sick nauseous বমি"),
        EmojiItem("🥵", EmojiCategory.SMILEYS, "hot heat গরম"),
        EmojiItem("🥶", EmojiCategory.SMILEYS, "cold freeze ঠান্ডা শীত"),
        EmojiItem("😵", EmojiCategory.SMILEYS, "dizzy shocked মাথা ঘোরা"),
        EmojiItem("🤯", EmojiCategory.SMILEYS, "mind blown shock অবাক"),
        EmojiItem("🤠", EmojiCategory.SMILEYS, "cowboy hat"),
        EmojiItem("🥳", EmojiCategory.SMILEYS, "party celebrate birthday উৎসব জন্মদিন"),
        EmojiItem("😎", EmojiCategory.SMILEYS, "cool sunglasses কুল বস"),
        EmojiItem("🤓", EmojiCategory.SMILEYS, "nerd glasses পড়ুয়া"),
        EmojiItem("🧐", EmojiCategory.SMILEYS, "monocle inspect দেখা"),
        EmojiItem("😕", EmojiCategory.SMILEYS, "confused বিভ্রান্ত"),
        EmojiItem("😟", EmojiCategory.SMILEYS, "worried চিন্তা"),
        EmojiItem("🙁", EmojiCategory.SMILEYS, "frown sad মন খারাপ"),
        EmojiItem("😮", EmojiCategory.SMILEYS, "wow surprised অবাক"),
        EmojiItem("😯", EmojiCategory.SMILEYS, "hushed surprised"),
        EmojiItem("😳", EmojiCategory.SMILEYS, "flushed embarrassed লজ্জা"),
        EmojiItem("🥺", EmojiCategory.SMILEYS, "pleading puppy eyes প্লিজ মায়া"),
        EmojiItem("😦", EmojiCategory.SMILEYS, "frown open"),
        EmojiItem("😨", EmojiCategory.SMILEYS, "fear scared ভয়"),
        EmojiItem("😰", EmojiCategory.SMILEYS, "anxious sweat ভয়"),
        EmojiItem("😢", EmojiCategory.SMILEYS, "cry tear sad কান্না দুঃখ"),
        EmojiItem("😭", EmojiCategory.SMILEYS, "sob cry loud কান্না"),
        EmojiItem("😱", EmojiCategory.SMILEYS, "scream shock ভয় অবাক"),
        EmojiItem("😤", EmojiCategory.SMILEYS, "angry huff রাগ"),
        EmojiItem("😡", EmojiCategory.SMILEYS, "angry mad rage রাগ ক্ষোভ"),
        EmojiItem("🤬", EmojiCategory.SMILEYS, "cursing angry গালি রাগ"),
        EmojiItem("💀", EmojiCategory.SMILEYS, "skull dead কঙ্কাল"),
        EmojiItem("👻", EmojiCategory.SMILEYS, "ghost boo ভূত"),
        EmojiItem("👽", EmojiCategory.SMILEYS, "alien এলিয়েন"),
        EmojiItem("🤖", EmojiCategory.SMILEYS, "robot রোবট"),
        EmojiItem("💩", EmojiCategory.SMILEYS, "poop মজা"),

        // Love & Hearts
        EmojiItem("❤️", EmojiCategory.HEARTS, "red heart love valobasha ভালোবাসা মন"),
        EmojiItem("🧡", EmojiCategory.HEARTS, "orange heart love ভালোবাসা"),
        EmojiItem("💛", EmojiCategory.HEARTS, "yellow heart friendship ভালোবাসা"),
        EmojiItem("💚", EmojiCategory.HEARTS, "green heart bangla ভালোবাসা সবুজ"),
        EmojiItem("💙", EmojiCategory.HEARTS, "blue heart trust নীল ভালোবাসা"),
        EmojiItem("💜", EmojiCategory.HEARTS, "purple heart love বেগুনি"),
        EmojiItem("🖤", EmojiCategory.HEARTS, "black heart কালো"),
        EmojiItem("🤍", EmojiCategory.HEARTS, "white heart pure সাদা"),
        EmojiItem("💖", EmojiCategory.HEARTS, "sparkling heart love ভালোবাসা"),
        EmojiItem("💗", EmojiCategory.HEARTS, "growing heart ভালোবাসা"),
        EmojiItem("💓", EmojiCategory.HEARTS, "beating heart ধুকপুক"),
        EmojiItem("💞", EmojiCategory.HEARTS, "revolving hearts ভালোবাসা"),
        EmojiItem("💕", EmojiCategory.HEARTS, "two hearts love ভালোবাসা"),
        EmojiItem("💘", EmojiCategory.HEARTS, "cupid arrow love তীর"),
        EmojiItem("💝", EmojiCategory.HEARTS, "gift heart উপহার"),
        EmojiItem("💔", EmojiCategory.HEARTS, "broken heart sad কষ্ট ব্রেকআপ"),
        EmojiItem("❤️‍🔥", EmojiCategory.HEARTS, "heart fire passion আগুন ভালোবাসা"),
        EmojiItem("💋", EmojiCategory.HEARTS, "kiss lips চুমু"),
        EmojiItem("🌹", EmojiCategory.HEARTS, "rose flower love গোলাপ ফুল"),
        EmojiItem("💐", EmojiCategory.HEARTS, "bouquet flower ফুল"),

        // Hands & Gestures
        EmojiItem("👍", EmojiCategory.GESTURES, "thumbs up like ok good ঠিক আছে ভালো"),
        EmojiItem("👎", EmojiCategory.GESTURES, "thumbs down dislike খারাপ"),
        EmojiItem("👌", EmojiCategory.GESTURES, "ok perfect দারুণ"),
        EmojiItem("🤌", EmojiCategory.GESTURES, "pinched fingers দারুণ"),
        EmojiItem("✌️", EmojiCategory.GESTURES, "peace victory দুই"),
        EmojiItem("🤞", EmojiCategory.GESTURES, "crossed fingers luck আশা"),
        EmojiItem("🤟", EmojiCategory.GESTURES, "love you rock"),
        EmojiItem("🤘", EmojiCategory.GESTURES, "rock metal"),
        EmojiItem("🤙", EmojiCategory.GESTURES, "call me shaka কল"),
        EmojiItem("👋", EmojiCategory.GESTURES, "wave hello bye সালাম হ্যালো বাই"),
        EmojiItem("🤚", EmojiCategory.GESTURES, "hand stop"),
        EmojiItem("👏", EmojiCategory.GESTURES, "clap applause হাততালি"),
        EmojiItem("🙌", EmojiCategory.GESTURES, "hands up celebrate আনন্দ"),
        EmojiItem("🤝", EmojiCategory.GESTURES, "handshake deal বন্ধুত্ব"),
        EmojiItem("🙏", EmojiCategory.GESTURES, "pray please thanks namaste ধন্যবাদ নমস্কার দোয়া"),
        EmojiItem("💪", EmojiCategory.GESTURES, "muscle strong power শক্তি"),
        EmojiItem("✍️", EmojiCategory.GESTURES, "write লেখা"),
        EmojiItem("🫶", EmojiCategory.GESTURES, "heart hands love ভালোবাসা"),
        EmojiItem("👀", EmojiCategory.GESTURES, "eyes look দেখো চোখ"),
        EmojiItem("🧠", EmojiCategory.GESTURES, "brain smart বুদ্ধি"),

        // Animals & Nature
        EmojiItem("🐱", EmojiCategory.ANIMALS, "cat kitty বিড়াল"),
        EmojiItem("🐶", EmojiCategory.ANIMALS, "dog puppy কুকুর"),
        EmojiItem("🐼", EmojiCategory.ANIMALS, "panda পান্ডা"),
        EmojiItem("🦁", EmojiCategory.ANIMALS, "lion king সিংহ"),
        EmojiItem("🐯", EmojiCategory.ANIMALS, "tiger bengal বাঘ"),
        EmojiItem("🐸", EmojiCategory.ANIMALS, "frog ব্যাঙ"),
        EmojiItem("🦋", EmojiCategory.ANIMALS, "butterfly প্রজাপতি"),
        EmojiItem("🐝", EmojiCategory.ANIMALS, "bee মৌমাছি"),
        EmojiItem("🕊️", EmojiCategory.ANIMALS, "dove peace পাখি"),
        EmojiItem("🌸", EmojiCategory.ANIMALS, "sakura flower ফুল"),
        EmojiItem("🌻", EmojiCategory.ANIMALS, "sunflower সূর্যমুখী ফুল"),
        EmojiItem("🌙", EmojiCategory.ANIMALS, "moon night eid চাঁদ রাত ঈদ"),
        EmojiItem("☀️", EmojiCategory.ANIMALS, "sun morning রোদ সকাল সূর্য"),
        EmojiItem("⭐", EmojiCategory.ANIMALS, "star তারা"),
        EmojiItem("🌈", EmojiCategory.ANIMALS, "rainbow রংধনু"),
        EmojiItem("🌧️", EmojiCategory.ANIMALS, "rain বৃষ্টি"),
        EmojiItem("⚡", EmojiCategory.ANIMALS, "lightning fast বিদ্যুৎ দ্রুত"),
        EmojiItem("🔥", EmojiCategory.ANIMALS, "fire hot lit আগুন দারুণ"),
        EmojiItem("❄️", EmojiCategory.ANIMALS, "snow cold বরফ ঠান্ডা"),
        EmojiItem("🌊", EmojiCategory.ANIMALS, "wave ocean সমুদ্র ঢেউ"),

        // Food & Drink
        EmojiItem("☕", EmojiCategory.FOOD, "coffee tea cha চা কফি"),
        EmojiItem("🍵", EmojiCategory.FOOD, "green tea cha চা"),
        EmojiItem("🍕", EmojiCategory.FOOD, "pizza পিজ্জা খাবার"),
        EmojiItem("🍔", EmojiCategory.FOOD, "burger বার্গার"),
        EmojiItem("🍟", EmojiCategory.FOOD, "fries চিপস"),
        EmojiItem("🍗", EmojiCategory.FOOD, "chicken মাংস মুরগি"),
        EmojiItem("🍛", EmojiCategory.FOOD, "curry rice biriyani ভাত বিরিয়ানি"),
        EmojiItem("🍰", EmojiCategory.FOOD, "cake birthday কেক"),
        EmojiItem("🎂", EmojiCategory.FOOD, "birthday cake জন্মদিন কেক"),
        EmojiItem("🍫", EmojiCategory.FOOD, "chocolate চকলেট"),
        EmojiItem("🍦", EmojiCategory.FOOD, "ice cream আইসক্রিম"),
        EmojiItem("🥭", EmojiCategory.FOOD, "mango আম"),
        EmojiItem("🍉", EmojiCategory.FOOD, "watermelon তরমুজ"),
        EmojiItem("🍓", EmojiCategory.FOOD, "strawberry স্ট্রবেরি"),
        EmojiItem("🥤", EmojiCategory.FOOD, "drink juice শরবত"),

        // Celebration & Symbols
        EmojiItem("🎉", EmojiCategory.CELEBRATION, "party confetti celebrate উৎসব অভিনন্দন"),
        EmojiItem("🎊", EmojiCategory.CELEBRATION, "confetti party উৎসব"),
        EmojiItem("🎁", EmojiCategory.CELEBRATION, "gift present উপহার"),
        EmojiItem("🎈", EmojiCategory.CELEBRATION, "balloon বেলুন"),
        EmojiItem("✨", EmojiCategory.CELEBRATION, "sparkles magic ঝলমল"),
        EmojiItem("🏆", EmojiCategory.CELEBRATION, "trophy winner চ্যাম্পিয়ন"),
        EmojiItem("🥇", EmojiCategory.CELEBRATION, "gold medal first প্রথম"),
        EmojiItem("⚽", EmojiCategory.CELEBRATION, "football soccer ফুটবল খেলা"),
        EmojiItem("🏏", EmojiCategory.CELEBRATION, "cricket bat ক্রিকেট খেলা"),
        EmojiItem("🎵", EmojiCategory.CELEBRATION, "music song গান"),
        EmojiItem("🎧", EmojiCategory.CELEBRATION, "headphones music গান"),
        EmojiItem("📸", EmojiCategory.CELEBRATION, "camera photo ছবি"),
        EmojiItem("🚀", EmojiCategory.CELEBRATION, "rocket fast launch রকেট দ্রুত"),
        EmojiItem("💯", EmojiCategory.CELEBRATION, "100 perfect শতভাগ"),
        EmojiItem("✅", EmojiCategory.CELEBRATION, "check done yes ঠিক"),
        EmojiItem("❌", EmojiCategory.CELEBRATION, "cross no wrong না ভুল"),
        EmojiItem("🇧🇩", EmojiCategory.CELEBRATION, "bangladesh flag বাংলাদেশ পতাকা")
    )

    fun search(query: String): List<EmojiItem> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return all
        return all.filter { it.keywords.contains(q, ignoreCase = true) || it.unicode == q }
    }

    // Supported Emoji Kitchen base ingredients
    val kitchenBases: List<Pair<String, String>> = listOf(
        "😀" to "u1f600",
        "😂" to "u1f602",
        "😍" to "u1f60d",
        "🥰" to "u1f970",
        "😎" to "u1f60e",
        "🥳" to "u1f973",
        "🥺" to "u1f97a",
        "😭" to "u1f62d",
        "🤯" to "u1f92f",
        "😡" to "u1f621",
        "😴" to "u1f634",
        "🤔" to "u1f914",
        "👻" to "u1f47b",
        "🤖" to "u1f916",
        "🐱" to "u1f431",
        "🐸" to "u1f438",
        "🔥" to "u1f525",
        "❤️" to "u2764-ufe0f",
        "🌈" to "u1f308",
        "☕" to "u2615",
        "🎂" to "u1f382",
        "👑" to "u1f451",
        "✨" to "u2728",
        "💩" to "u1f4a9"
    )

    // Verified Google Emoji Kitchen mashup catalog on gstatic CDN
    val featuredKitchenRecipes: List<KitchenRecipe> = listOf(
        KitchenRecipe("😍", "🔥", "20201001", "u1f60d", "u1f525", "Heart Eyes + Fire"),
        KitchenRecipe("😂", "😭", "20201001", "u1f602", "u1f62d", "Laugh + Cry"),
        KitchenRecipe("🥺", "❤️", "20201001", "u1f97a", "u2764-ufe0f", "Pleading + Heart"),
        KitchenRecipe("😎", "🔥", "20201001", "u1f60e", "u1f525", "Cool + Fire"),
        KitchenRecipe("🥳", "🎂", "20210218", "u1f973", "u1f382", "Party + Cake"),
        KitchenRecipe("🤯", "🌈", "20210521", "u1f92f", "u1f308", "Mind Blown + Rainbow"),
        KitchenRecipe("👻", "❤️", "20201001", "u1f47b", "u2764-ufe0f", "Ghost + Heart"),
        KitchenRecipe("🤖", "❤️", "20201001", "u1f916", "u2764-ufe0f", "Robot + Heart"),
        KitchenRecipe("🐱", "😎", "20201001", "u1f431", "u1f60e", "Cat + Cool"),
        KitchenRecipe("🐸", "👑", "20210831", "u1f438", "u1f451", "Frog + Crown"),
        KitchenRecipe("😴", "☕", "20210218", "u1f634", "u2615", "Sleepy + Coffee"),
        KitchenRecipe("😡", "🔥", "20201001", "u1f621", "u1f525", "Angry + Fire"),
        KitchenRecipe("🤔", "🤯", "20201001", "u1f914", "u1f92f", "Think + Blown"),
        KitchenRecipe("🥰", "✨", "20210521", "u1f970", "u2728", "Adore + Sparkles"),
        KitchenRecipe("😭", "🔥", "20201001", "u1f62d", "u1f525", "Cry + Fire"),
        KitchenRecipe("😀", "💩", "20201001", "u1f600", "u1f4a9", "Grin + Poop")
    )

    fun buildCandidateKitchenUrls(leftEmoji: String, rightEmoji: String): List<String> {
        val exact = featuredKitchenRecipes.firstOrNull {
            (it.left == leftEmoji && it.right == rightEmoji) ||
                (it.left == rightEmoji && it.right == leftEmoji)
        }
        if (exact != null) return listOf(exact.gstaticUrl)

        val lCode = kitchenBases.firstOrNull { it.first == leftEmoji }?.second ?: toUnicodeSlug(leftEmoji)
        val rCode = kitchenBases.firstOrNull { it.first == rightEmoji }?.second ?: toUnicodeSlug(rightEmoji)
        val dates = listOf("20201001", "20210521", "20220815", "20231113")
        val urls = mutableListOf<String>()
        for (date in dates) {
            urls.add("https://www.gstatic.com/android/keyboard/emojikitchen/$date/$lCode/${lCode}_${rCode}.png")
            if (lCode != rCode) {
                urls.add("https://www.gstatic.com/android/keyboard/emojikitchen/$date/$rCode/${rCode}_${lCode}.png")
            }
        }
        return urls
    }

    private fun toUnicodeSlug(emoji: String): String {
        val cps = mutableListOf<String>()
        var i = 0
        while (i < emoji.length) {
            val cp = emoji.codePointAt(i)
            cps.add("u" + cp.toString(16))
            i += Character.charCount(cp)
        }
        return cps.joinToString("-")
    }
}
