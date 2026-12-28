package com.banglakeyboard

enum class KeyboardMode {
    ENGLISH,
    AVRO,
    PROBHAT,
    SYMBOLS
}

data class KeySpec(
    val label: String,
    val output: String = label,
    val weight: Float = 1f,
    val isSpecial: Boolean = false,
    val code: String = ""
)

object KeyboardLayouts {

    private fun keys(vararg labels: String): List<KeySpec> = labels.map { KeySpec(it) }

    fun getRows(mode: KeyboardMode, shifted: Boolean): List<List<KeySpec>> {
        return when (mode) {
            KeyboardMode.ENGLISH -> englishRows(shifted)
            KeyboardMode.AVRO -> avroRows(shifted)
            KeyboardMode.PROBHAT -> probhatRows(shifted)
            KeyboardMode.SYMBOLS -> symbolRows(shifted)
        }
    }

    private fun englishRows(shifted: Boolean): List<List<KeySpec>> {
        val c: (String) -> String = { if (shifted) it.uppercase() else it.lowercase() }
        val r1 = mutableListOf<KeySpec>()
        r1.addAll(listOf("q","w","e","r","t","y","u","i","o","p").map { KeySpec(c(it)) })
        r1.add(KeySpec("←", weight = 1.15f, isSpecial = true, code = "BACK"))
        val r2 = mutableListOf<KeySpec>()
        r2.addAll(listOf("a","s","d","f","g","h","j","k","l").map { KeySpec(c(it)) })
        r2.add(KeySpec("↵", weight = 1.65f, isSpecial = true, code = "ENTER"))
        val r3 = mutableListOf(KeySpec(if (shifted) "⬆" else "↑", weight = 1.1f, isSpecial = true, code = "SHIFT"))
        r3.addAll(listOf("z","x","c","v","b","n","m").map { KeySpec(c(it)) })
        r3.add(KeySpec(","))
        r3.add(KeySpec("."))
        r3.add(KeySpec(if (shifted) "⬆" else "↑", weight = 1.1f, isSpecial = true, code = "SHIFT"))
        val r4 = listOf(
            KeySpec("?123", weight = 1.35f, isSpecial = true, code = "SYM"),
            KeySpec("⌨▾", weight = 1.35f, isSpecial = true, code = "HIDE"),
            KeySpec("", output = " ", weight = 5.4f, code = "SPACE"),
            KeySpec("?123", weight = 1.75f, isSpecial = true, code = "SYM")
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun avroRows(shifted: Boolean): List<List<KeySpec>> {
        val c: (String) -> String = { if (shifted) it.uppercase() else it.lowercase() }
        val r1 = mutableListOf<KeySpec>()
        r1.addAll(listOf("q","w","e","r","t","y","u","i","o","p").map { KeySpec(c(it)) })
        r1.add(KeySpec("←", weight = 1.15f, isSpecial = true, code = "BACK"))
        val r2 = mutableListOf<KeySpec>()
        r2.addAll(listOf("a","s","d","f","g","h","j","k","l").map { KeySpec(c(it)) })
        r2.add(KeySpec("↵", weight = 1.65f, isSpecial = true, code = "ENTER"))
        val r3 = mutableListOf(KeySpec(if (shifted) "⬆" else "↑", weight = 1.1f, isSpecial = true, code = "SHIFT"))
        r3.addAll(listOf("z","x","c","v","b","n","m").map { KeySpec(c(it)) })
        r3.add(KeySpec("।"))
        r3.add(KeySpec(","))
        r3.add(KeySpec(if (shifted) "⬆" else "↑", weight = 1.1f, isSpecial = true, code = "SHIFT"))
        val r4 = listOf(
            KeySpec("?১২৩", weight = 1.35f, isSpecial = true, code = "SYM"),
            KeySpec("⌨▾", weight = 1.35f, isSpecial = true, code = "HIDE"),
            KeySpec("অভ্র", output = " ", weight = 5.4f, code = "SPACE"),
            KeySpec("?১২৩", weight = 1.75f, isSpecial = true, code = "SYM")
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun probhatRows(shifted: Boolean): List<List<KeySpec>> {
        val r1 = mutableListOf<KeySpec>()
        r1.addAll(if (!shifted) keys("দ", "ূ", "ী", "র", "ট", "এ", "ু", "ি", "ও", "প")
                  else keys("ধ", "ঊ", "ঈ", "ড়", "ঠ", "ঐ", "উ", "ই", "ঔ", "ফ"))
        r1.add(KeySpec("←", weight = 1.15f, isSpecial = true, code = "BACK"))
        val r2 = mutableListOf<KeySpec>()
        r2.addAll(if (!shifted) keys("া", "স", "ড", "ত", "গ", "হ", "জ", "ক", "ল")
                  else keys("অ", "ষ", "ঢ", "থ", "ঘ", "ঃ", "ঝ", "খ", "ং"))
        r2.add(KeySpec("↵", weight = 1.65f, isSpecial = true, code = "ENTER"))
        val r3 = mutableListOf(KeySpec(if (shifted) "⬆" else "↑", weight = 1.1f, isSpecial = true, code = "SHIFT"))
        r3.addAll(if (!shifted) keys("য", "শ", "চ", "আ", "ব", "ন", "ম", "ে", "্")
                  else keys("য়", "ৎ", "ছ", "ঋ", "ভ", "ণ", "ঙ", "ঁ", "ৃ"))
        r3.add(KeySpec(if (shifted) "⬆" else "↑", weight = 1.1f, isSpecial = true, code = "SHIFT"))
        val r4 = listOf(
            KeySpec("?১২৩", weight = 1.35f, isSpecial = true, code = "SYM"),
            KeySpec("⌨▾", weight = 1.35f, isSpecial = true, code = "HIDE"),
            KeySpec("প্রভাত", output = " ", weight = 5.4f, code = "SPACE"),
            KeySpec(if (shifted) "ৌ" else "।", weight = 1.75f)
        )
        return listOf(r1, r2, r3, r4)
    }

    private fun symbolRows(shifted: Boolean): List<List<KeySpec>> {
        val r1 = mutableListOf<KeySpec>()
        r1.addAll(if (!shifted) keys("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
                  else keys("১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯", "০"))
        r1.add(KeySpec("←", weight = 1.15f, isSpecial = true, code = "BACK"))
        val r2 = mutableListOf<KeySpec>()
        r2.addAll(if (!shifted) keys("@", "#", "৳", "$", "%", "&", "-", "+", "(", ")")
                  else keys("~", "`", "|", "•", "√", "π", "÷", "×", "{", "}"))
        r2.add(KeySpec("↵", weight = 1.55f, isSpecial = true, code = "ENTER"))
        val r3 = mutableListOf(KeySpec(if (shifted) "1/2" else "2/2", weight = 1.25f, isSpecial = true, code = "SHIFT"))
        r3.addAll(if (!shifted) keys("*", "\"", "'", ":", ";", "!", "?", "/", "।")
                  else keys("£", "€", "^", "=", "[", "]", "ঁ", "ঃ", "্"))
        r3.add(KeySpec(if (shifted) "1/2" else "2/2", weight = 1.25f, isSpecial = true, code = "SHIFT"))
        val r4 = listOf(
            KeySpec("ABC", weight = 1.35f, isSpecial = true, code = "BACK_MODE"),
            KeySpec("⌨▾", weight = 1.35f, isSpecial = true, code = "HIDE"),
            KeySpec("", output = " ", weight = 5.4f, code = "SPACE"),
            KeySpec("ABC", weight = 1.75f, isSpecial = true, code = "BACK_MODE")
        )
        return listOf(r1, r2, r3, r4)
    }
}
