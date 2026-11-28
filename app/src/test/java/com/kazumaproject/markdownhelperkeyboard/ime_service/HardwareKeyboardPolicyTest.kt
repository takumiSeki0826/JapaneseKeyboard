package com.kazumaproject.markdownhelperkeyboard.ime_service

import android.content.res.Configuration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HardwareKeyboardPolicyTest {

    @Test
    fun noKeysMeansNoHardwareKeyboard() {
        assertFalse(
            HardwareKeyboardPolicy.hasHardwareKeyboard(
                Configuration.KEYBOARD_NOKEYS,
                Configuration.HARDKEYBOARDHIDDEN_YES,
            )
        )
        assertFalse(
            HardwareKeyboardPolicy.hasHardwareKeyboard(
                Configuration.KEYBOARD_NOKEYS,
                Configuration.HARDKEYBOARDHIDDEN_NO,
            )
        )
    }

    @Test
    fun hiddenHardwareKeyboardDoesNotCount() {
        assertFalse(
            HardwareKeyboardPolicy.hasHardwareKeyboard(
                Configuration.KEYBOARD_QWERTY,
                Configuration.HARDKEYBOARDHIDDEN_YES,
            )
        )
    }

    @Test
    fun exposedQwertyKeyboardCounts() {
        assertTrue(
            HardwareKeyboardPolicy.hasHardwareKeyboard(
                Configuration.KEYBOARD_QWERTY,
                Configuration.HARDKEYBOARDHIDDEN_NO,
            )
        )
    }

    @Test
    fun inputViewHiddenOnlyWhenEnabledAndHardwareKeyboardPresent() {
        assertFalse(
            HardwareKeyboardPolicy.shouldShowInputView(
                hideWithHardwareKeyboard = true,
                keyboard = Configuration.KEYBOARD_QWERTY,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_NO,
            )
        )
        assertTrue(
            HardwareKeyboardPolicy.shouldShowInputView(
                hideWithHardwareKeyboard = false,
                keyboard = Configuration.KEYBOARD_QWERTY,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_NO,
            )
        )
        assertTrue(
            HardwareKeyboardPolicy.shouldShowInputView(
                hideWithHardwareKeyboard = true,
                keyboard = Configuration.KEYBOARD_NOKEYS,
                hardKeyboardHidden = Configuration.HARDKEYBOARDHIDDEN_YES,
            )
        )
    }
}
