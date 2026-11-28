package com.kazumaproject.symbol_keyboard

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * symbol_keyboard_main_layout.xml は layout / layout-land など複数の変種を持つ。
 * 片方にだけビューを足すと、もう片方の画面（例: 横画面）で findViewById が null になって IME が落ちる。
 */
class SymbolKeyboardLayoutVariantsTest {

    private val moduleDir = File(System.getProperty("user.dir"))
    private val resDir = File(moduleDir, "src/main/res")
    private val layoutName = "symbol_keyboard_main_layout.xml"
    private val idRegex = Regex("""@\+id/(\w+)""")

    private fun variants(): List<File> =
        resDir.listFiles { f -> f.isDirectory && (f.name == "layout" || f.name.startsWith("layout-")) }
            .orEmpty()
            .map { File(it, layoutName) }
            .filter { it.exists() }
            .sortedBy { it.parentFile.name }

    private fun idsOf(file: File): Set<String> =
        idRegex.findAll(file.readText()).map { it.groupValues[1] }.toSet()

    @Test
    fun `layout and layout-land variants are found`() {
        val names = variants().map { it.parentFile.name }
        assertTrue("variants found: $names", "layout" in names && "layout-land" in names)
    }

    @Test
    fun `every variant has the ids that CustomSymbolKeyboardView requires`() {
        val source = File(moduleDir, "src/main/java/com/kazumaproject/symbol_keyboard/CustomSymbolKeyboardView.kt").readText()
        // `it.findViewById` のように受け手がある呼び出しは、このレイアウトの ID ではないので除く
        val required = Regex("""(?<![.\w])findViewById(?:<[^>]*>)?\(R\.id\.(\w+)\)""")
            .findAll(source).map { it.groupValues[1] }.toSet()
        assertTrue("no required ids found in CustomSymbolKeyboardView.kt", required.isNotEmpty())

        val problems = variants().mapNotNull { file ->
            val missing = required - idsOf(file)
            if (missing.isEmpty()) null else "${file.parentFile.name}: missing ${missing.sorted()}"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }

    @Test
    fun `every variant has all the ids of the default layout`() {
        val all = variants()
        val default = all.first { it.parentFile.name == "layout" }
        val expected = idsOf(default)
        val problems = all.mapNotNull { file ->
            val missing = expected - idsOf(file)
            if (missing.isEmpty()) null else "${file.parentFile.name}: missing ${missing.sorted()}"
        }
        assertTrue(problems.joinToString("\n"), problems.isEmpty())
    }
}
