package com.wasimaster.wmkeyboard.ime

import com.wasimaster.wmkeyboard.core.input.composer.Composer
import com.wasimaster.wmkeyboard.core.input.composer.VietnameseOrthography
import com.wasimaster.wmkeyboard.core.prediction.SuggestionEngine
import com.wasimaster.wmkeyboard.core.prediction.TouchPoint
import com.wasimaster.wmkeyboard.core.prediction.VietnameseKeys
import java.text.Normalizer

/**
 * A Telex or VNI word about to be committed with autocorrect on, and all that
 * deciding about it reads.
 *
 * Taken on the main thread while it still describes this word. [decide] may
 * then run beside it: [WMKeyboardService] works it out as the key lands, so a
 * space has the answer waiting, as it does on a Latin board.
 */
internal class VietnameseCommit(
    /** The buffer: the keys as typed. */
    private val typed: String,
    /** The word they compose, which is what the field holds. */
    private val composed: String,
    private val composer: Composer,
    private val restoreMarks: Boolean,
    private val touch: List<TouchPoint?>?,
    private val timingMultiplier: Double,
    private val previousWord: String?,
    private val previousWord2: String?,
    private val ownCapital: Boolean,
) {

    /**
     * A word that is a slip ([VietnameseOrthography.isSlip]) is corrected with
     * autocorrect alone: it is spelled like nothing, so it is nobody's choice.
     *
     * Any other word is ranked only with Restore marks on
     * (`VietnameseSettings.restoreMarks`). Typing without marks is a choice
     * people make, and autocorrect being on for their other languages does not
     * say they want marks added. A word list knows more about a composed word
     * than the composer does: the spelling with the mark that was left out is
     * in the list, and the one the keys made is not, while a word the list has
     * is left as it was written.
     *
     * With it off, only a fix the user taught for the word is made: their own
     * pairs apply in every language (#1334). The same goes for a word whose
     * mark was taken back by pressing its key again ([markTakenBack]), whatever
     * the switch says: `themee` is theme, and must not be made thêm again.
     */
    fun decide(engine: SuggestionEngine): SuggestionEngine.CorrectionDecision {
        if (VietnameseOrthography.isSlip(composed)) {
            val slip = engine.decideVietnameseSlip(
                composed,
                VietnameseKeys(
                    typed,
                    compose = composer::composeBuffer,
                    isSyllable = VietnameseOrthography::isSyllable,
                    respelled = VietnameseOrthography.respelled(composed),
                    retoned = VietnameseOrthography.retoned(composed),
                ),
                touch = touch,
                timingMultiplier = timingMultiplier,
                previousWord = previousWord,
                previousWord2 = previousWord2,
                ownCapital = ownCapital,
            )
            if (slip.apply != null || slip.offer != null) return slip
        }
        val standard = if (restoreMarks && !markTakenBack()) {
            engine.decideCorrection(composed, timingMultiplier = timingMultiplier, previousWord = previousWord)
        } else {
            null
        }
        if (standard?.apply != null) return standard

        if (shouldTryKeystrokeSlip(composed)) {
            val keystrokeFix = engine.decideVietnameseCorrection(
                typed = typed,
                composed = composed,
                touch = touch,
                timingMultiplier = timingMultiplier,
                previousWord = previousWord,
                isSyllable = VietnameseOrthography::isSyllable,
                correctSyllable = VietnameseOrthography::respelled,
                composeBuffer = composer::composeBuffer,
                restoreMarks = restoreMarks,
            )
            if (keystrokeFix.apply != null || keystrokeFix.offer != null) return keystrokeFix
        }
        return standard ?: engine.decideTaughtFix(composed, previousWord)
    }

    private fun shouldTryKeystrokeSlip(word: String): Boolean {
        val clean = word.trim().lowercase()
        if (clean.length < 2 || VietnameseOrthography.isSyllable(clean)) return false
        // Skip abbreviations without vowels (e.g. "đc", "đkm") and deliberate teen-code
        // words with non-Vietnamese onset letters that already carry a Vietnamese mark (e.g. "fải", "zậy").
        val hasVowel = Normalizer.normalize(clean, Normalizer.Form.NFD).any { it in "aeiouy" }
        if (!hasVowel) return false
        if (VietnameseOrthography.hasVietnameseMark(clean) && clean[0] in "fjz") return false
        return true
    }

    /**
     * Whether the word is plain because the user took a mark off it: there are
     * more keys than letters, and no letter shows what the others did.
     */
    private fun markTakenBack(): Boolean =
        typed.length > composed.length && !VietnameseOrthography.hasVietnameseMark(composed)
}
