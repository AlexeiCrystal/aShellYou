package `in`.hridayan.ashell.core.common.domain.shell

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellOutputClassifierTest {

    @Test
    fun `detects clear screen sequence emitted by clear`() {
        assertTrue(ShellOutputClassifier.containsClearSequence("\u001b[2J\u001b[H"))
        assertTrue(ShellOutputClassifier.containsClearSequence("\u001b[H\u001b[2J\u001b[3J"))
        assertTrue(ShellOutputClassifier.containsClearSequence("before\u001b[2J\u001b[Hafter"))
        assertTrue(ShellOutputClassifier.containsClearSequence("\u001b[3J"))
        assertTrue(ShellOutputClassifier.containsClearSequence("\u001b[H\u001b[J"))
        assertTrue(ShellOutputClassifier.containsClearSequence("\u001b[J\u001b[1;1H"))
        assertTrue(ShellOutputClassifier.containsClearSequence("\u001bc"))
        assertFalse(ShellOutputClassifier.containsClearSequence("2"))
        assertFalse(ShellOutputClassifier.containsClearSequence("\u001b[H"))
        assertFalse(ShellOutputClassifier.containsClearSequence("\u001b[J"))
    }

    @Test
    fun `keeps only output after the last clear sequence`() {
        assertEquals("", ShellOutputClassifier.textAfterClearSequence("\u001b[2J\u001b[H"))
        assertEquals("", ShellOutputClassifier.textAfterClearSequence("\u001b[H\u001b[2J\u001b[3J"))
        assertEquals("", ShellOutputClassifier.textAfterClearSequence("\u001b[H\u001b[J"))
        assertEquals("", ShellOutputClassifier.textAfterClearSequence("\u001bc"))
        assertEquals("3", ShellOutputClassifier.textAfterClearSequence("\u001b[2J\u001b[H3"))
        assertEquals("bar", ShellOutputClassifier.textAfterClearSequence("foo\u001b[2J\u001b[Hbar"))
        assertEquals(
            "tail",
            ShellOutputClassifier.textAfterClearSequence("one\u001b[2Jtwo\u001b[2J\u001b[Htail")
        )
        assertEquals(
            "tail",
            ShellOutputClassifier.textAfterClearSequence("one\u001b[H\u001b[Jtwo\u001b[H\u001b[Jtail")
        )
    }

    @Test
    fun `leaves text without clear sequence untouched`() {
        assertEquals("plain output", ShellOutputClassifier.textAfterClearSequence("plain output"))
    }
}
