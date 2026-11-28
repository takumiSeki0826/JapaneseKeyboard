package com.kazumaproject.markdownhelperkeyboard.ime_service

import android.content.res.Configuration

internal object HardwareKeyboardPolicy {

    fun hasHardwareKeyboard(keyboard: Int, hardKeyboardHidden: Int): Boolean =
        keyboard != Configuration.KEYBOARD_NOKEYS &&
            hardKeyboardHidden == Configuration.HARDKEYBOARDHIDDEN_NO

    fun shouldShowInputView(
        hideWithHardwareKeyboard: Boolean,
        keyboard: Int,
        hardKeyboardHidden: Int,
    ): Boolean =
        !(hideWithHardwareKeyboard && hasHardwareKeyboard(keyboard, hardKeyboardHidden))
}
