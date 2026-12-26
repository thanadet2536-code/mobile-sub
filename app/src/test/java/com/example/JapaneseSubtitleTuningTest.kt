package com.example

import com.example.asr.OfflinePhraseRecognizer
import com.example.asr.SentenceAssembler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Japanese as heard in films and series, checked against what SenseVoice wrote for Japanese
 * recordings on a PC (2026-12-27, sherpa-onnx 1.12.38 with the model files the app installs, 266
 * FLEURS recordings cut into 847 pieces the way the app cuts).
 */
class JapaneseSubtitleTuningTest {

    // ---- Text from the model ----

    @Test
    fun spacesNextToNumbersAreRemovedInJapaneseAndChinese() {
        // The punctuation step put spaces between words and next to numbers
        assertEquals(
            "最終スコア21対20の1点差勝利でオールブラックスの15連勝に終止符が打たれました。",
            OfflinePhraseRecognizer.tidySpaces("最終スコア 21対20 の 1点差 勝利で オールブラックスの15 連勝に 終止符 が 打たれま した。")
        )
        assertEquals("11本のフォーと2本の6を売って", OfflinePhraseRecognizer.tidySpaces("11 本の フォーと 2 本の 6 を売って"))
        assertEquals("1978年の", OfflinePhraseRecognizer.tidySpaces("1978 年の"))
        assertEquals("100メートルを15秒で走った", OfflinePhraseRecognizer.tidySpaces("100 メートルを 15 秒で走った"))
        // English keeps its spaces around numbers
        assertEquals("He hit 11 fours and 2 sixes in 41 balls", OfflinePhraseRecognizer.tidySpaces("He hit 11 fours and 2 sixes in 41 balls"))
    }

    // ---- A piece a pause ended: its full stop is only the model's guess ----

    private fun heldUntilTheRestArrives(piece: String): Boolean {
        val last = piece.trimEnd().lastOrNull()
        assertTrue("the model must have closed the piece with a sentence mark, not '$last'", last == '。' || last == '？')
        return SentenceAssembler.hasFalseFullStop(piece)
    }

    @Test
    fun aPieceEndingInAWordThatNeedsAnotherOneWaitsForTheRest() {
        // From the recordings: the sentence went on after every one of these pieces
        for (piece in listOf(
            // Formal, written-style speech
            "技術を採用しており。", "生態系に分かれており。", "最も広い川でもあり。", "ビソン山脈があり。", "適用が必要となり。",
            "定められているため。", "傾向があるので。", "大統領を補佐したので。", "単独支配者ではなく。", "道は摩擦が少なく。",
            "イラン革命など。", "全く変わっておらず。", "にも関わらず。", "駅の前で。", "四年間で。", "それで。",
            // Listing, or a word that still needs its noun
            "映画を見たり。", "本を読んだり。"
        )) {
            assertTrue(piece, heldUntilTheRestArrives(piece))
        }
    }

    @Test
    fun aSpeakerHuntingForWordsIsWaitedFor() {
        // この and その are followed by a noun, also when the speaker takes a moment to find it
        for (piece in listOf("それで、その。", "まあ、あの。", "こんな。", "それはどんな。", "どれがいいかどの。", "あんな。")) {
            assertTrue(piece, heldUntilTheRestArrives(piece))
            assertTrue(piece, SentenceAssembler.looksUnfinished(piece.trimEnd('。')))
        }
    }

    @Test
    fun realSentenceEndsAreNotHeld() {
        for (sentence in listOf(
            "あの人は先生です。", "この映画は面白かった。", "その話は本当です。", "あの日は暑かった。", "最近どう？", "そうだね。", "行こう。",
            "何ということはない。", "みんなで歌ったり踊ったりした。", "それはそのためです。", "必要となりました。",
            // という does end a narrated sentence ("…と伝えられるという。"), so it is not on the list
            "本当にあるという。", "その日を金曜日という。",
            // A sentence may end in て, から, けど: "wait", "because it's dangerous", "but I want to"
            "待って。", "やめて。", "危ないから。", "そうなんだけど。", "行きたいけど。",
            // ないで and Kansai やで end a sentence; the other で go on
            "行かないで。", "やめないで。", "泣かないで。", "ほんまやで。",
            // One-word answers: "And you?", "Where?", "Me?"
            "あなたは？", "どこに？", "私が？", "いつ？"
        )) {
            assertFalse(sentence, heldUntilTheRestArrives(sentence))
        }
        assertFalse(SentenceAssembler.looksUnfinished("この映画は面白かった"))
        assertFalse(SentenceAssembler.looksUnfinished("あの人は先生です"))
    }
}
