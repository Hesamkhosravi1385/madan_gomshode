package com.example

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Binary TrueType font inspection test ensuring all 5 bundled Vazirmatn TTF files
 * are authentic multi-weight Persian fonts (NOT Latin-only subsets) with complete glyph
 * coverage for Persian letters, Persian/Latin digits, ZWNJ, diacritics, and punctuation.
 */
class VazirmatnFontIntegrityTest {

    private data class FontExpectation(
        val fileName: String,
        val expectedWeightClass: Int
    )

    private val expectedFonts = listOf(
        FontExpectation("vazirmatn_regular.ttf", 400),
        FontExpectation("vazirmatn_medium.ttf", 500),
        FontExpectation("vazirmatn_semibold.ttf", 600),
        FontExpectation("vazirmatn_bold.ttf", 700),
        FontExpectation("vazirmatn_extrabold.ttf", 800)
    )

    private val requiredCodePoints: Set<Int> = buildSet {
        val sampleText = buildString {
            append("نشانِ معبد فراموش‌شده")
            append("پژوهشگر، چالش، گنجینه، دروازه، مشعل، گنج")
            append("پِژوهش، گُسترش، می‌خواهم، خانه‌ها")
            append("۱۲۳۴۵۶۷۸۹۰")
            append("0123456789")
            append("نشانه‌ها: ؛ ، ؟ ! : ( )")
            append("ابپتثجچحخدذرزژسشصضطظعغفقکگلمنوهیآئ")
            append("\u200C\u064E\u064F\u0650\u066C")
        }
        sampleText.codePoints().forEach { cp ->
            if (!Character.isWhitespace(cp)) add(cp)
        }
    }

    private fun resolveFontDir(): File {
        val candidates = listOf(
            File("src/main/res/font"),
            File("app/src/main/res/font")
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("Could not locate res/font directory from ${File(".").absolutePath}")
    }

    @Test
    fun allFiveVazirmatnWeightsExistAndContainFullPersianGlyphsAndOpenTypeTables() {
        val fontDir = resolveFontDir()
        assertTrue(
            "Defective single-file vazirmatn.ttf must remain removed",
            !File(fontDir, "vazirmatn.ttf").exists()
        )

        for (spec in expectedFonts) {
            val file = File(fontDir, spec.fileName)
            assertTrue("Missing font file: ${file.absolutePath}", file.isFile)
            assertTrue(
                "Font ${spec.fileName} is unexpectedly small (${file.length()} bytes); may be a stripped subset",
                file.length() > 80_000L
            )

            val parsed = parseTtf(file.readBytes())
            assertEquals(
                "OS/2 weight class mismatch for ${spec.fileName}",
                spec.expectedWeightClass,
                parsed.os2WeightClass
            )
            assertTrue("Missing GSUB table for Persian shaping in ${spec.fileName}", parsed.tables.contains("GSUB"))
            assertTrue("Missing GPOS table for Persian diacritics in ${spec.fileName}", parsed.tables.contains("GPOS"))

            val missing = requiredCodePoints.filter { it !in parsed.codePoints }
            assertTrue(
                "Font ${spec.fileName} is missing required Persian codepoints: ${
                    missing.joinToString { "U+%04X".format(it) }
                }",
                missing.isEmpty()
            )
        }
    }

    private data class ParsedTtf(
        val tables: Set<String>,
        val os2WeightClass: Int,
        val codePoints: Set<Int>
    )

    private fun parseTtf(bytes: ByteArray): ParsedTtf {
        val buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN)
        buf.int // sfntVersion
        val numTables = buf.short.toInt() and 0xFFFF
        buf.short; buf.short; buf.short

        val tableMap = mutableMapOf<String, Pair<Int, Int>>()
        repeat(numTables) {
            val tagBytes = ByteArray(4)
            buf.get(tagBytes)
            val tag = String(tagBytes, Charsets.US_ASCII)
            buf.int // checksum
            val offset = buf.int
            val length = buf.int
            tableMap[tag] = offset to length
        }

        val os2Offset = tableMap["OS/2"]?.first ?: error("Missing OS/2 table")
        val weightClass = buf.getShort(os2Offset + 4).toInt() and 0xFFFF

        val cmapOffset = tableMap["cmap"]?.first ?: error("Missing cmap table")
        val numSubtables = buf.getShort(cmapOffset + 2).toInt() and 0xFFFF
        val codePoints = mutableSetOf<Int>()

        for (i in 0 until numSubtables) {
            val recordPos = cmapOffset + 4 + i * 8
            val subOffset = cmapOffset + buf.getInt(recordPos + 4)
            val format = buf.getShort(subOffset).toInt() and 0xFFFF
            if (format == 4) {
                val segCount = (buf.getShort(subOffset + 6).toInt() and 0xFFFF) / 2
                val endCodesPos = subOffset + 14
                val startCodesPos = endCodesPos + segCount * 2 + 2
                val idDeltaPos = startCodesPos + segCount * 2
                val idRangePos = idDeltaPos + segCount * 2
                for (s in 0 until segCount) {
                    val endCode = buf.getShort(endCodesPos + s * 2).toInt() and 0xFFFF
                    val startCode = buf.getShort(startCodesPos + s * 2).toInt() and 0xFFFF
                    val idDelta = buf.getShort(idDeltaPos + s * 2).toInt()
                    val idRange = buf.getShort(idRangePos + s * 2).toInt() and 0xFFFF
                    if (startCode == 0xFFFF) continue
                    for (cp in startCode..endCode) {
                        val glyphId = if (idRange == 0) {
                            (cp + idDelta) and 0xFFFF
                        } else {
                            val glyphOffset = (idRangePos + s * 2) + idRange + (cp - startCode) * 2
                            val raw = buf.getShort(glyphOffset).toInt() and 0xFFFF
                            if (raw == 0) 0 else (raw + idDelta) and 0xFFFF
                        }
                        if (glyphId != 0) codePoints.add(cp)
                    }
                }
            } else if (format == 12) {
                val numGroups = buf.getInt(subOffset + 12)
                var pos = subOffset + 16
                repeat(numGroups) {
                    val startChar = buf.getInt(pos)
                    val endChar = buf.getInt(pos + 4)
                    val startGlyph = buf.getInt(pos + 8)
                    for (cp in startChar..endChar) {
                        if (startGlyph + (cp - startChar) != 0) codePoints.add(cp)
                    }
                    pos += 12
                }
            }
        }

        return ParsedTtf(
            tables = tableMap.keys,
            os2WeightClass = weightClass,
            codePoints = codePoints
        )
    }
}
