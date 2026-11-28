package com.kazumaproject.markdownhelperkeyboard.ime_service

import android.content.SharedPreferences

/**
 * Decides whether the input method picker may be shown for a newly connected hardware keyboard.
 * Each keyboard gets the picker once; [debounceMs] stops a burst of device nodes from stacking.
 */
internal class HardwareKeyboardPickerGate(
    private val store: ShownStore,
    private val debounceMs: Long = DEFAULT_DEBOUNCE_MS,
) {
    interface ShownStore {
        fun contains(id: String): Boolean
        fun add(id: String)
    }

    private var lastShownAtMs: Long? = null

    fun shouldShow(
        deviceId: String,
        nowMs: Long,
        enabled: Boolean,
        interactive: Boolean,
        locked: Boolean,
        isCurrentIme: Boolean,
    ): Boolean {
        if (deviceId.isBlank() || !enabled || !interactive || locked || !isCurrentIme) return false
        if (lastShownAtMs?.let { nowMs - it < debounceMs } == true) return false
        if (store.contains(deviceId)) return false
        store.add(deviceId)
        lastShownAtMs = nowMs
        return true
    }

    class PreferencesStore(private val prefs: SharedPreferences) : ShownStore {
        override fun contains(id: String) = read().contains(id)

        override fun add(id: String) {
            prefs.edit().putStringSet(KEY, read() + id).apply()
        }

        private fun read(): Set<String> = prefs.getStringSet(KEY, emptySet()) ?: emptySet()
    }

    companion object {
        const val DEFAULT_DEBOUNCE_MS = 5_000L
        private const val KEY = "hardware_keyboard_picker_shown_devices"
    }
}
