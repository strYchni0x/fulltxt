package me.fulltxt.app.data.open

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeFileNameTest {

    @Test
    fun `normale Namen bleiben unverändert`() {
        assertEquals("Büro Übersicht 2026.pdf", safeFileName("Büro Übersicht 2026.pdf"))
    }

    @Test
    fun `Pfadtrenner können den Ordner nicht verlassen`() {
        assertEquals("_.._geheim.txt", safeFileName("../../geheim.txt"))
        assertEquals("a_b.pdf", safeFileName("a\\b.pdf"))
    }

    @Test
    fun `leere und reine Punkt-Namen bekommen einen Ersatznamen`() {
        assertEquals("Datei", safeFileName(""))
        assertEquals("Datei", safeFileName(".."))
    }

    @Test
    fun `lange Namen werden gekürzt und behalten die Endung`() {
        val result = safeFileName("ü".repeat(300) + ".docx")
        assertTrue(result.endsWith(".docx"))
        assertTrue(result.toByteArray(Charsets.UTF_8).size <= 255)
    }
}
