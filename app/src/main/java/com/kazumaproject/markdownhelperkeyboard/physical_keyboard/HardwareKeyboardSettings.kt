package com.kazumaproject.markdownhelperkeyboard.physical_keyboard

import android.content.SharedPreferences

object HardwareKeyboardSettings {
    const val HIDE_INPUT_VIEW_KEY = "hardware_keyboard_hide_input_view"
    const val SHOW_PICKER_KEY = "hardware_keyboard_show_ime_picker"

    fun hideInputView(prefs: SharedPreferences, defaultValue: Boolean): Boolean =
        prefs.getBoolean(HIDE_INPUT_VIEW_KEY, defaultValue)

    fun showPicker(prefs: SharedPreferences): Boolean = prefs.getBoolean(SHOW_PICKER_KEY, true)
}
