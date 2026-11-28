package com.kazumaproject.markdownhelperkeyboard.ime_service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HardwareKeyboardPickerGateTest {

    private class MemoryStore : HardwareKeyboardPickerGate.ShownStore {
        val ids = mutableSetOf<String>()
        override fun contains(id: String) = id in ids
        override fun add(id: String) {
            ids += id
        }
    }

    private fun HardwareKeyboardPickerGate.tryShow(
        id: String,
        nowMs: Long,
        enabled: Boolean = true,
        interactive: Boolean = true,
        locked: Boolean = false,
        isCurrentIme: Boolean = true,
    ) = shouldShow(id, nowMs, enabled, interactive, locked, isCurrentIme)

    @Test
    fun showsOnlyOncePerDevice() {
        val gate = HardwareKeyboardPickerGate(MemoryStore(), debounceMs = 1_000)
        assertTrue(gate.tryShow("kb-a", 0))
        assertFalse(gate.tryShow("kb-a", 60_000))
    }

    @Test
    fun remembersAcrossGateInstances() {
        val store = MemoryStore()
        assertTrue(HardwareKeyboardPickerGate(store, 1_000).tryShow("kb-a", 0))
        assertFalse(HardwareKeyboardPickerGate(store, 1_000).tryShow("kb-a", 60_000))
    }

    @Test
    fun differentDeviceIsShownAgainAfterDebounce() {
        val gate = HardwareKeyboardPickerGate(MemoryStore(), debounceMs = 1_000)
        assertTrue(gate.tryShow("kb-a", 0))
        assertFalse(gate.tryShow("kb-b", 500))
        assertTrue(gate.tryShow("kb-b", 1_500))
    }

    @Test
    fun blockedConditionsDoNotConsumeTheOneShot() {
        val gate = HardwareKeyboardPickerGate(MemoryStore(), debounceMs = 1_000)
        assertFalse(gate.tryShow("kb-a", 0, enabled = false))
        assertFalse(gate.tryShow("kb-a", 10, interactive = false))
        assertFalse(gate.tryShow("kb-a", 20, locked = true))
        assertFalse(gate.tryShow("kb-a", 30, isCurrentIme = false))
        assertTrue(gate.tryShow("kb-a", 40))
    }

    @Test
    fun blankDescriptorIsIgnored() {
        val gate = HardwareKeyboardPickerGate(MemoryStore(), debounceMs = 1_000)
        assertFalse(gate.tryShow("", 0))
    }
}
