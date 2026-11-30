package com.joel.dilo.text

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TextComposerTest {

    @Test
    fun appendsWordsWithSpacingAndCapitalization() {
        var text = TextComposer.appendWord("", "casa")
        text = TextComposer.appendWord(text, "con")
        text = TextComposer.appendWord(text, "jardín")
        assertEquals("Casa con jardín", text)
    }

    @Test
    fun punctuationAttachesAndStartsNewSentence() {
        var text = TextComposer.appendWord("", "casa")
        text = TextComposer.appendPunctuation(text, ",")
        text = TextComposer.appendPunctuation(text, ".")
        assertEquals("Casa.", text)
        assertTrue(TextComposer.isSentenceStart(text))
        text = TextComposer.appendWord(text, "precio")
        assertEquals("Casa. Precio", text)
    }

    @Test
    fun newLineCapitalizesNextWord() {
        val text = TextComposer.appendWord(TextComposer.appendPunctuation("Casa.", TextComposer.NEW_LINE), "parque")
        assertEquals("Casa.\nParque", text)
    }

    @Test
    fun removesLastTokenStepByStep() {
        var text = "Casa con jardín, cerca"
        text = TextComposer.removeLastToken(text)
        assertEquals("Casa con jardín,", text)
        text = TextComposer.removeLastToken(text)
        assertEquals("Casa con jardín", text)
        text = TextComposer.removeLastToken(text)
        assertEquals("Casa con", text)
        assertEquals("", TextComposer.removeLastToken("Casa"))
        assertEquals("", TextComposer.removeLastToken(""))
    }

    @Test
    fun contextStartsAfterLastSentence() {
        assertEquals(listOf("parque", "con"), TextComposer.contextTokens("Casa con jardín. Parque con"))
        assertEquals(listOf("jardín", ","), TextComposer.contextTokens("Jardín,"))
        assertTrue(TextComposer.contextTokens("Casa.").isEmpty())
        assertFalse(TextComposer.isSentenceStart("Casa con"))
    }

    @Test
    fun countsWords() {
        assertEquals(4, TextComposer.wordCount("Casa con jardín, terraza."))
    }
}
