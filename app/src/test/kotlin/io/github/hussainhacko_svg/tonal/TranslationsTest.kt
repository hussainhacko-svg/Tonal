package io.github.hussainhacko_svg.tonal

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import org.junit.Assert.assertEquals
import org.junit.Test

class TranslationsTest {
    @Test
    fun arabicHasTheSameStringsAsEnglish() {
        assertEquals(stringNames("values"), stringNames("values-ar"))
    }

    private fun stringNames(folder: String): Set<String> {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/$folder/strings.xml"))
        return listOf("string", "plurals", "string-array").flatMap { tag ->
            val nodes = document.getElementsByTagName(tag)
            (0 until nodes.length).map { nodes.item(it).attributes }
                .filter { it.getNamedItem("translatable")?.nodeValue != "false" }
                .map { it.getNamedItem("name").nodeValue }
        }.toSet()
    }
}
