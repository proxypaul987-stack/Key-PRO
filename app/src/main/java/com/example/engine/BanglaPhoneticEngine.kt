package com.example.engine

/**
 * Super-fast, zero-allocation-friendly Bengali Phonetic Transliteration Engine (Avro-compatible).
 * Combines a curated high-frequency Romanized Bangla lexicon with a deterministic longest-match
 * rule-based phonetic transducer and multi-candidate suggestion generator.
 */
object BanglaPhoneticEngine {

    private const val HASANTA = '\u09CD'

    // Curated common words where natural Romanized spelling maps cleanly to idiomatic Bengali
    private val commonWords: Map<String, List<String>> = mapOf(
        "ami" to listOf("আমি"),
        "tumi" to listOf("তুমি"),
        "tui" to listOf("তুই"),
        "apni" to listOf("আপনি"),
        "apnar" to listOf("আপনার"),
        "amar" to listOf("আমার"),
        "tomar" to listOf("তোমার"),
        "amader" to listOf("আমাদের"),
        "tomader" to listOf("তোমাদের"),
        "bangla" to listOf("বাংলা"),
        "bangladesh" to listOf("বাংলাদেশ"),
        "bangladeshi" to listOf("বাংলাদেশী", "বাংলাদেশি"),
        "bhalo" to listOf("ভালো", "ভাল"),
        "valo" to listOf("ভালো", "ভাল"),
        "bhalobasha" to listOf("ভালোবাসা"),
        "valobasha" to listOf("ভালোবাসা"),
        "bhalobashi" to listOf("ভালোবাসি"),
        "valobashi" to listOf("ভালোবাসি"),
        "kemon" to listOf("কেমন"),
        "acho" to listOf("আছো", "আছ"),
        "achho" to listOf("আছো", "আছ"),
        "achi" to listOf("আছি"),
        "achhi" to listOf("আছি"),
        "achen" to listOf("আছেন"),
        "achhen" to listOf("আছেন"),
        "ache" to listOf("আছে"),
        "achhe" to listOf("আছে"),
        "dhonnobad" to listOf("ধন্যবাদ"),
        "shuvo" to listOf("শুভ"),
        "shokal" to listOf("সকাল"),
        "sokal" to listOf("সকাল"),
        "bikal" to listOf("বিকাল"),
        "bikel" to listOf("বিকেল"),
        "sondha" to listOf("সন্ধ্যা"),
        "shondha" to listOf("সন্ধ্যা"),
        "rat" to listOf("রাত"),
        "ratri" to listOf("রাত্রি"),
        "din" to listOf("দিন"),
        "aj" to listOf("আজ"),
        "ajke" to listOf("আজকে"),
        "kal" to listOf("কাল"),
        "ekhon" to listOf("এখন"),
        "tokhon" to listOf("তখন"),
        "kokhon" to listOf("কখন"),
        "ki" to listOf("কি", "কী"),
        "kotha" to listOf("কথা"),
        "kothay" to listOf("কোথায়"),
        "keno" to listOf("কেন"),
        "kivabe" to listOf("কিভাবে", "কীভাবে"),
        "kibhabe" to listOf("কীভাবে", "কিভাবে"),
        "kobe" to listOf("কবে"),
        "ke" to listOf("কে"),
        "kara" to listOf("কারা"),
        "kar" to listOf("কার"),
        "sonar" to listOf("সোনার"),
        "shona" to listOf("সোনা", "শোনা"),
        "desh" to listOf("দেশ"),
        "desher" to listOf("দেশের"),
        "manush" to listOf("মানুষ"),
        "jibon" to listOf("জীবন"),
        "bondhu" to listOf("বন্ধু"),
        "bondhura" to listOf("বন্ধুরা"),
        "bhai" to listOf("ভাই"),
        "vai" to listOf("ভাই"),
        "bon" to listOf("বোন"),
        "baba" to listOf("বাবা"),
        "ma" to listOf("মা"),
        "maa" to listOf("মা"),
        "dada" to listOf("দাদা"),
        "didi" to listOf("দিদি"),
        "apu" to listOf("আপু"),
        "shomoy" to listOf("সময়"),
        "somoy" to listOf("সময়"),
        "sundor" to listOf("সুন্দর"),
        "shundor" to listOf("সুন্দর"),
        "khub" to listOf("খুব"),
        "onek" to listOf("অনেক"),
        "onekkhon" to listOf("অনেকক্ষণ"),
        "ektu" to listOf("একটু"),
        "ekta" to listOf("একটা"),
        "ekti" to listOf("একটি"),
        "duita" to listOf("দুইটা"),
        "taka" to listOf("টাকা"),
        "poisha" to listOf("পয়সা"),
        "korchi" to listOf("করছি"),
        "korchhi" to listOf("করছি"),
        "korbo" to listOf("করবো", "করব"),
        "koro" to listOf("করো", "কর"),
        "kora" to listOf("করা"),
        "kore" to listOf("করে"),
        "koreche" to listOf("করেছে"),
        "hobe" to listOf("হবে"),
        "hoy" to listOf("হয়"),
        "hoyeche" to listOf("হয়েছে"),
        "holo" to listOf("হলো", "হল"),
        "geche" to listOf("গেছে"),
        "jabo" to listOf("যাবো", "যাব"),
        "jacchi" to listOf("যাচ্ছি"),
        "asche" to listOf("আসছে"),
        "asbo" to listOf("আসবো", "আসব"),
        "esho" to listOf("এসো"),
        "cholo" to listOf("চলো", "চল"),
        "cholche" to listOf("চলছে"),
        "bolchi" to listOf("বলছি"),
        "bolo" to listOf("বলো", "বল"),
        "bole" to listOf("বলে"),
        "dekho" to listOf("দেখো", "দেখ"),
        "dekhi" to listOf("দেখি"),
        "dekhchi" to listOf("দেখছি"),
        "khabor" to listOf("খবর"),
        "khobor" to listOf("খবর"),
        "khabar" to listOf("খাবার"),
        "pani" to listOf("পানি"),
        "jol" to listOf("জল"),
        "bhat" to listOf("ভাত"),
        "cha" to listOf("চা"),
        "akash" to listOf("আকাশ"),
        "bristi" to listOf("বৃষ্টি"),
        "brishti" to listOf("বৃষ্টি"),
        "nodi" to listOf("নদী"),
        "pahar" to listOf("পাহাড়"),
        "phul" to listOf("ফুল"),
        "ful" to listOf("ফুল"),
        "pakhi" to listOf("পাখি"),
        "boi" to listOf("বই"),
        "kolom" to listOf("কলম"),
        "school" to listOf("স্কুল"),
        "college" to listOf("কলেজ"),
        "ghor" to listOf("ঘর"),
        "bari" to listOf("বাড়ি"),
        "rasta" to listOf("রাস্তা"),
        "gari" to listOf("গাড়ি"),
        "shahar" to listOf("শহর"),
        "shohor" to listOf("শহর"),
        "gram" to listOf("গ্রাম"),
        "chobi" to listOf("ছবি"),
        "chhobi" to listOf("ছবি"),
        "gan" to listOf("গান"),
        "gaan" to listOf("গান"),
        "kobita" to listOf("কবিতা"),
        "golpo" to listOf("গল্প"),
        "mon" to listOf("মন"),
        "pran" to listOf("প্রাণ"),
        "swapno" to listOf("স্বপ্ন"),
        "shopno" to listOf("স্বপ্ন"),
        "asha" to listOf("আশা"),
        "anondo" to listOf("আনন্দ"),
        "dukkho" to listOf("দুঃখ"),
        "hasi" to listOf("হাসি"),
        "hashi" to listOf("হাসি"),
        "kanna" to listOf("কান্না"),
        "priyo" to listOf("প্রিয়"),
        "darun" to listOf("দারুণ"),
        "oshadharon" to listOf("অসাধারণ"),
        "thanda" to listOf("ঠান্ডা"),
        "gorom" to listOf("গরম"),
        "chad" to listOf("চাঁদ"),
        "chand" to listOf("চাঁদ"),
        "tara" to listOf("তারা"),
        "surjo" to listOf("সূর্য"),
        "shurjo" to listOf("সূর্য"),
        "prithibi" to listOf("পৃথিবী"),
        "bissho" to listOf("বিশ্ব"),
        "dhaka" to listOf("ঢাকা"),
        "chattogram" to listOf("চট্টগ্রাম"),
        "sylhet" to listOf("সিলেট"),
        "rajshahi" to listOf("রাজশাহী"),
        "khulna" to listOf("খুলনা"),
        "barishal" to listOf("বরিশাল"),
        "rangpur" to listOf("রংপুর"),
        "mymensingh" to listOf("ময়মনসিংহ"),
        "eid" to listOf("ঈদ"),
        "mubarak" to listOf("মোবারক"),
        "puja" to listOf("পূজা"),
        "salam" to listOf("সালাম"),
        "nomoshkar" to listOf("নমস্কার"),
        "adab" to listOf("আদাব"),
        "allah" to listOf("আল্লাহ"),
        "hafez" to listOf("হাফেজ"),
        "thik" to listOf("ঠিক"),
        "ase" to listOf("আছে"),
        "ache" to listOf("আছে"),
        "na" to listOf("না"),
        "ha" to listOf("হ্যাঁ"),
        "hyan" to listOf("হ্যাঁ"),
        "haa" to listOf("হ্যাঁ"),
        "ji" to listOf("জি", "জ্বী"),
        "arre" to listOf("আরে"),
        "besh" to listOf("বেশ"),
        "shob" to listOf("সব"),
        "sob" to listOf("সব"),
        "shobai" to listOf("সবাই"),
        "sobai" to listOf("সবাই"),
        "kichu" to listOf("কিছু"),
        "kichhu" to listOf("কিছু"),
        "ar" to listOf("আর"),
        "ebong" to listOf("এবং"),
        "kintu" to listOf("কিন্তু"),
        "tobe" to listOf("তবে"),
        "jodi" to listOf("যদি"),
        "tahole" to listOf("তাহলে"),
        "karon" to listOf("কারণ"),
        "jonno" to listOf("জন্য"),
        "sathe" to listOf("সাথে"),
        "shathe" to listOf("সাথে"),
        "diye" to listOf("দিয়ে"),
        "niye" to listOf("নিয়ে"),
        "theke" to listOf("থেকে"),
        "porjonto" to listOf("পর্যন্ত"),
        "upor" to listOf("উপর"),
        "niche" to listOf("নিচে"),
        "bhitore" to listOf("ভিতরে"),
        "vitore" to listOf("ভিতরে"),
        "baire" to listOf("বাইরে"),
        "samne" to listOf("সামনে"),
        "shamne" to listOf("সামনে"),
        "pichone" to listOf("পিছনে"),
        "age" to listOf("আগে"),
        "pore" to listOf("পরে")
    )

    private val dictionaryKeys = commonWords.keys.sorted()

    private data class VowelEntry(val roman: String, val standalone: String, val kar: String)

    // Ordered longest-first
    private val vowels = listOf(
        VowelEntry("rri", "ঋ", "ৃ"),
        VowelEntry("OI", "ঐ", "ৈ"),
        VowelEntry("OU", "ঔ", "ৌ"),
        VowelEntry("Oi", "ঐ", "ৈ"),
        VowelEntry("Ou", "ঔ", "ৌ"),
        VowelEntry("oo", "ঊ", "ূ"),
        VowelEntry("ee", "ঈ", "ী"),
        VowelEntry("au", "ঔ", "ৌ"),
        VowelEntry("aa", "আ", "া"),
        VowelEntry("a", "আ", "া"),
        VowelEntry("i", "ই", "ি"),
        VowelEntry("I", "ঈ", "ী"),
        VowelEntry("u", "উ", "ু"),
        VowelEntry("U", "ঊ", "ূ"),
        VowelEntry("e", "এ", "ে"),
        VowelEntry("E", "এ", "ে"),
        VowelEntry("O", "ও", "ো"),
        VowelEntry("o", "অ", "") // implicit vowel after consonant
    )

    private data class ConsonantEntry(val roman: String, val bangla: String)

    // Ordered longest-first
    private val consonants = listOf(
        ConsonantEntry("shch", "শ্চ"),
        ConsonantEntry("cch", "চ্ছ"),
        ConsonantEntry("chh", "ছ"),
        ConsonantEntry("kkh", "ক্ষ"),
        ConsonantEntry("kSh", "ক্ষ"),
        ConsonantEntry("ksh", "ক্ষ"),
        ConsonantEntry("Ng", "ঙ"),
        ConsonantEntry("NG", "ঞ"),
        ConsonantEntry("ng", "ং"),
        ConsonantEntry("kh", "খ"),
        ConsonantEntry("gh", "ঘ"),
        ConsonantEntry("ch", "চ"),
        ConsonantEntry("jh", "ঝ"),
        ConsonantEntry("Th", "ঠ"),
        ConsonantEntry("Dh", "ঢ"),
        ConsonantEntry("th", "থ"),
        ConsonantEntry("dh", "ধ"),
        ConsonantEntry("ph", "ফ"),
        ConsonantEntry("bh", "ভ"),
        ConsonantEntry("sh", "শ"),
        ConsonantEntry("Sh", "ষ"),
        ConsonantEntry("Rh", "ঢ়"),
        ConsonantEntry("gy", "জ্ঞ"),
        ConsonantEntry("gg", "জ্ঞ"),
        ConsonantEntry("t`", "ৎ"),
        ConsonantEntry("k", "ক"),
        ConsonantEntry("g", "গ"),
        ConsonantEntry("c", "চ"),
        ConsonantEntry("j", "জ"),
        ConsonantEntry("T", "ট"),
        ConsonantEntry("D", "ড"),
        ConsonantEntry("N", "ণ"),
        ConsonantEntry("t", "ত"),
        ConsonantEntry("d", "দ"),
        ConsonantEntry("n", "ন"),
        ConsonantEntry("p", "প"),
        ConsonantEntry("f", "ফ"),
        ConsonantEntry("b", "ব"),
        ConsonantEntry("v", "ভ"),
        ConsonantEntry("m", "ম"),
        ConsonantEntry("z", "য"),
        ConsonantEntry("r", "র"),
        ConsonantEntry("l", "ল"),
        ConsonantEntry("S", "শ"),
        ConsonantEntry("s", "স"),
        ConsonantEntry("h", "হ"),
        ConsonantEntry("R", "ড়"),
        ConsonantEntry("y", "য়"),
        ConsonantEntry("Y", "য়"),
        ConsonantEntry("w", "ও"),
        ConsonantEntry("q", "ক"),
        ConsonantEntry("x", "ক্স")
    )

    private val banglaDigits = mapOf(
        '0' to '০', '1' to '১', '2' to '২', '3' to '৩', '4' to '৪',
        '5' to '৫', '6' to '৬', '7' to '৭', '8' to '৮', '9' to '৯'
    )

    fun transliterate(input: String): String {
        if (input.isEmpty()) return ""
        val lower = input.lowercase()
        // Direct hit in curated dictionary only if input has no explicit uppercase phonetic override
        val hasExplicitCaps = input.any { it in setOf('T', 'D', 'N', 'S', 'R', 'I', 'U', 'O') }
        if (!hasExplicitCaps) {
            commonWords[lower]?.firstOrNull()?.let { return it }
        }
        return transliterateRuleBased(input)
    }

    fun transliterateWithSuggestions(input: String): List<String> {
        if (input.isEmpty()) return emptyList()
        val results = LinkedHashSet<String>()
        val lower = input.lowercase()
        val hasExplicitCaps = input.any { it in setOf('T', 'D', 'N', 'S', 'R', 'I', 'U', 'O') }

        if (!hasExplicitCaps) {
            commonWords[lower]?.let { results.addAll(it) }
        }

        val primary = transliterateRuleBased(input)
        if (primary.isNotBlank()) results.add(primary)

        // Generate useful phonetic variants (e.g. 'o' as 'ো' vs implicit, 't'/'T', 'd'/'D', 's'/'sh')
        if (input.contains('o') && !input.endsWith("oo")) {
            val oAsOkAr = transliterateRuleBased(input.replace('o', 'O'))
            if (oAsOkAr.isNotBlank()) results.add(oAsOkAr)
        }
        if (input.contains('t') && !input.contains("th")) {
            val retroflexT = transliterateRuleBased(input.replace('t', 'T'))
            if (retroflexT.isNotBlank()) results.add(retroflexT)
        }
        if (input.contains('d') && !input.contains("dh")) {
            val retroflexD = transliterateRuleBased(input.replace('d', 'D'))
            if (retroflexD.isNotBlank()) results.add(retroflexD)
        }
        if (input.contains('s') && !input.contains("sh")) {
            val palS = transliterateRuleBased(input.replace("s", "sh"))
            if (palS.isNotBlank()) results.add(palS)
        }
        if (input.contains("i") && !input.contains("ii")) {
            val longI = transliterateRuleBased(input.replace('i', 'I'))
            if (longI.isNotBlank()) results.add(longI)
        }

        // Prefix dictionary completions (super fast on ~150 sorted keys)
        if (!hasExplicitCaps && lower.length >= 2) {
            var added = 0
            for (k in dictionaryKeys) {
                if (k.startsWith(lower) && k != lower) {
                    commonWords[k]?.firstOrNull()?.let {
                        if (results.add(it)) added++
                    }
                    if (added >= 3) break
                }
            }
        }

        // Always keep raw English input at the end so user can pick raw English if intended
        val topBangla = results.take(4)
        return if (topBangla.contains(input)) topBangla else topBangla + input
    }

    private fun transliterateRuleBased(input: String): String {
        val sb = StringBuilder(input.length * 2)
        var i = 0
        var prevWasConsonant = false
        val len = input.length

        while (i < len) {
            val ch = input[i]

            // Digits
            banglaDigits[ch]?.let {
                sb.append(it)
                prevWasConsonant = false
                i++
                continue
            }

            // Special symbols
            when (ch) {
                '.' -> {
                    if (i + 1 < len && input[i + 1] == '.') {
                        sb.append('.')
                        i += 2
                    } else {
                        sb.append('।')
                        i++
                    }
                    prevWasConsonant = false
                    continue
                }
                ':' -> {
                    sb.append('ঃ')
                    prevWasConsonant = false
                    i++
                    continue
                }
                '^' -> {
                    sb.append('ঁ')
                    prevWasConsonant = false
                    i++
                    continue
                }
                ',' -> {
                    if (i + 1 < len && input[i + 1] == ',') {
                        sb.append(HASANTA)
                        i += 2
                    } else {
                        sb.append(',')
                        i++
                    }
                    prevWasConsonant = false
                    continue
                }
                ' ', '\n', '\t', '!', '?', '-', '(', ')', '"', '\'' -> {
                    sb.append(ch)
                    prevWasConsonant = false
                    i++
                    continue
                }
            }

            // Try matching vowel (longest first)
            val matchedVowel = matchVowel(input, i)
            if (matchedVowel != null) {
                if (prevWasConsonant) {
                    sb.append(matchedVowel.kar)
                } else {
                    sb.append(matchedVowel.standalone)
                }
                prevWasConsonant = false
                i += matchedVowel.roman.length
                continue
            }

            // Try matching consonant (longest first)
            val matchedConsonant = matchConsonant(input, i)
            if (matchedConsonant != null) {
                // Special case: "ng" produces anusvara (ং), which does not take hasanta before next consonant
                if (matchedConsonant.roman == "ng") {
                    sb.append(matchedConsonant.bangla)
                    prevWasConsonant = false
                    i += 2
                    continue
                }

                // Special case: 'w' after a consonant forms ব-ফলা (e.g., sw -> স্ব, shw -> শ্ব)
                if (matchedConsonant.roman == "w" && prevWasConsonant) {
                    sb.append(HASANTA).append('ব')
                    prevWasConsonant = true
                    i++
                    continue
                }

                // Special case: 'y' or 'z' after a consonant forms য-ফলা (e.g., by -> ব্য, ny -> ন্য)
                if ((matchedConsonant.roman == "y" || matchedConsonant.roman == "z") && prevWasConsonant) {
                    sb.append(HASANTA).append('য')
                    prevWasConsonant = true
                    i++
                    continue
                }

                if (prevWasConsonant) {
                    sb.append(HASANTA)
                }
                sb.append(matchedConsonant.bangla)
                prevWasConsonant = true
                i += matchedConsonant.roman.length
                continue
            }

            // Fallback: emit character directly
            sb.append(ch)
            prevWasConsonant = false
            i++
        }

        return sb.toString()
    }

    private fun matchVowel(input: String, index: Int): VowelEntry? {
        for (v in vowels) {
            if (input.startsWith(v.roman, index)) return v
        }
        return null
    }

    private fun matchConsonant(input: String, index: Int): ConsonantEntry? {
        for (c in consonants) {
            if (input.startsWith(c.roman, index)) return c
        }
        return null
    }
}
