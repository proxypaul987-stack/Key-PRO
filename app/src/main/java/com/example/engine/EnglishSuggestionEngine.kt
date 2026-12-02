package com.example.engine

/**
 * Lightweight, zero-latency English word suggestion and common-typo correction engine.
 */
object EnglishSuggestionEngine {

    private val autocorrectMap = mapOf(
        "teh" to "the",
        "recieve" to "receive",
        "seperate" to "separate",
        "definately" to "definitely",
        "occured" to "occurred",
        "im" to "I'm",
        "ive" to "I've",
        "id" to "I'd",
        "ill" to "I'll",
        "dont" to "don't",
        "doesnt" to "doesn't",
        "didnt" to "didn't",
        "cant" to "can't",
        "wont" to "won't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "wasnt" to "wasn't",
        "youre" to "you're",
        "theyre" to "they're",
        "thats" to "that's",
        "whats" to "what's",
        "hes" to "he's",
        "shes" to "she's",
        "bcz" to "because",
        "bcuz" to "because",
        "plz" to "please",
        "pls" to "please",
        "thx" to "thanks",
        "thnx" to "thanks",
        "ty" to "thank you",
        "msg" to "message",
        "tmrw" to "tomorrow"
    )

    private val commonWords = listOf(
        "the", "be", "to", "of", "and", "a", "in", "that", "have", "I",
        "it", "for", "not", "on", "with", "he", "as", "you", "do", "at",
        "this", "but", "his", "by", "from", "they", "we", "say", "her", "she",
        "or", "an", "will", "my", "one", "all", "would", "there", "their", "what",
        "so", "up", "out", "if", "about", "who", "get", "which", "go", "me",
        "when", "make", "can", "like", "time", "no", "just", "him", "know", "take",
        "people", "into", "year", "your", "good", "some", "could", "them", "see", "other",
        "than", "then", "now", "look", "only", "come", "its", "over", "think", "also",
        "back", "after", "use", "two", "how", "our", "work", "first", "well", "way",
        "even", "new", "want", "because", "any", "these", "give", "day", "most", "us",
        "hello", "hey", "hi", "thanks", "thank", "please", "sorry", "great", "awesome", "amazing",
        "love", "happy", "birthday", "morning", "night", "evening", "today", "tomorrow", "yesterday",
        "friend", "family", "home", "phone", "message", "call", "meeting", "project", "ready", "done",
        "sure", "okay", "ok", "yes", "yeah", "nope", "maybe", "always", "never", "really",
        "very", "much", "more", "best", "better", "nice", "cool", "super", "fast", "light",
        "keyboard", "bangla", "english", "voice", "emoji", "sticker", "theme", "photo", "video", "music"
    )

    private val defaultQuickWords = listOf("I", "Hi", "Thanks", "Okay", "Hello")

    fun suggest(prefix: String): List<String> {
        if (prefix.isBlank()) return defaultQuickWords
        val lower = prefix.lowercase()
        val results = LinkedHashSet<String>()
        autocorrectMap[lower]?.let { results.add(it) }
        for (word in commonWords) {
            if (word.lowercase().startsWith(lower)) {
                val formatted = if (prefix.firstOrNull()?.isUpperCase() == true) {
                    word.replaceFirstChar { it.uppercaseChar() }
                } else {
                    word
                }
                results.add(formatted)
                if (results.size >= 4) break
            }
        }
        return results.take(4)
    }
}
