package com.maxrave.data.radio

import com.maxrave.kotlinytmusicscraper.models.SongItem

/**
 * Keeps a radio / endless queue in the writing system it is mostly in.
 *
 * YouTube's radio mixes by what other listeners play next, so an Indonesian or English seed can
 * suddenly pull in Arabic, Thai or Cyrillic tracks. A batch is judged on its own: the script most
 * of its titles are written in is the "home" script, and a track written in another one is dropped.
 *
 * It is deliberately conservative: nothing is dropped unless one script clearly dominates (at least
 * 60% of the batch), nothing is dropped from a very short batch, and if filtering would leave fewer
 * than a third of the batch the batch is returned as it came. A seed that is itself Arabic or
 * Korean makes that script the home script, so such a radio is left alone.
 */
internal object ScriptCoherence {
    enum class Script { LATIN, ARABIC, CYRILLIC, CJK, HANGUL, THAI, DEVANAGARI, HEBREW, OTHER }

    private const val MIN_BATCH = 6
    private const val DOMINANCE = 0.6f

    fun scriptOf(text: String): Script? {
        val counts = HashMap<Script, Int>()
        var letters = 0
        var i = 0
        while (i < text.length) {
            val cp = text.codePointAtCompat(i)
            i += if (cp > 0xFFFF) 2 else 1
            if (!Character.isLetterCompat(cp)) continue
            letters++
            val s = when (cp) {
                in 0x0041..0x024F, in 0x1E00..0x1EFF -> Script.LATIN
                in 0x0600..0x06FF, in 0x0750..0x077F, in 0x08A0..0x08FF, in 0xFB50..0xFDFF, in 0xFE70..0xFEFF -> Script.ARABIC
                in 0x0400..0x052F -> Script.CYRILLIC
                in 0x3040..0x30FF, in 0x3400..0x4DBF, in 0x4E00..0x9FFF -> Script.CJK
                in 0xAC00..0xD7AF, in 0x1100..0x11FF -> Script.HANGUL
                in 0x0E00..0x0E7F -> Script.THAI
                in 0x0900..0x097F -> Script.DEVANAGARI
                in 0x0590..0x05FF -> Script.HEBREW
                else -> Script.OTHER
            }
            counts[s] = (counts[s] ?: 0) + 1
        }
        if (letters == 0) return null
        return counts.maxByOrNull { it.value }?.key
    }

    fun filter(items: List<SongItem>): List<SongItem> {
        if (items.size < MIN_BATCH) return items
        val scripts = items.map { scriptOf(it.title) }
        val known = scripts.filterNotNull()
        if (known.size < MIN_BATCH) return items
        val (home, count) = known.groupingBy { it }.eachCount().maxByOrNull { it.value } ?: return items
        if (count.toFloat() / known.size < DOMINANCE) return items
        val kept = items.filterIndexed { index, _ -> scripts[index] == null || scripts[index] == home }
        return if (kept.size * 3 < items.size) items else kept
    }
}

private fun String.codePointAtCompat(index: Int): Int {
    val high = this[index]
    if (high.isHighSurrogate() && index + 1 < length && this[index + 1].isLowSurrogate()) {
        return 0x10000 + ((high.code - 0xD800) shl 10) + (this[index + 1].code - 0xDC00)
    }
    return high.code
}

private object Character {
    fun isLetterCompat(cp: Int): Boolean =
        if (cp <= 0xFFFF) cp.toChar().isLetter() else true
}
