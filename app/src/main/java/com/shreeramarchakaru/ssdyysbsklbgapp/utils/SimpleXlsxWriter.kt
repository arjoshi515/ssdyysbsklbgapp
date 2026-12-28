package com.shreeramarchakaru.ssdyysbsklbgapp.utils

import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Minimal Office Open XML (.xlsx) writer for tabular data (no Apache POI — Android minSdk friendly).
 */
object SimpleXlsxWriter {

    fun writeSheet(sheetName: String, headers: List<String>, rows: List<List<CellValue>>): ByteArray {
        val sheetXml = buildSheetXml(headers, rows)
        val safeName = sheetName.ifBlank { "Sheet1" }
        ByteArrayOutputStream().use { bos ->
            ZipOutputStream(bos).use { zip ->
                zip.putEntry("[Content_Types].xml", CONTENT_TYPES)
                zip.putEntry("_rels/.rels", ROOT_RELS)
                zip.putEntry("docProps/core.xml", CORE_PROPS)
                zip.putEntry("docProps/app.xml", APP_PROPS)
                zip.putEntry("xl/workbook.xml", workbookXml(safeName))
                zip.putEntry("xl/_rels/workbook.xml.rels", WORKBOOK_RELS)
                zip.putEntry("xl/styles.xml", STYLES)
                zip.putEntry("xl/worksheets/sheet1.xml", sheetXml)
            }
            return bos.toByteArray()
        }
    }

    sealed class CellValue {
        data class Text(val value: String) : CellValue()
        data class Numeric(val value: Number) : CellValue()
        data object Empty : CellValue()
    }

    private fun ZipOutputStream.putEntry(path: String, content: String) {
        putNextEntry(ZipEntry(path))
        write(content.toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    private fun workbookXml(sheetName: String): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
            xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
          <sheets>
            <sheet name="${escapeXml(sheetName)}" sheetId="1" r:id="rId1"/>
          </sheets>
        </workbook>
    """.trimIndent()

    private fun buildSheetXml(headers: List<String>, rows: List<List<CellValue>>): String {
        val sb = StringBuilder()
        sb.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sb.append(
            """<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>"""
        )
        appendRow(sb, 1, headers.map { CellValue.Text(it) })
        rows.forEachIndexed { index, cells ->
            appendRow(sb, index + 2, cells)
        }
        sb.append("</sheetData></worksheet>")
        return sb.toString()
    }

    private fun appendRow(sb: StringBuilder, rowNumber: Int, cells: List<CellValue>) {
        sb.append("""<row r="$rowNumber">""")
        cells.forEachIndexed { colIndex, cell ->
            val ref = "${columnLabel(colIndex)}$rowNumber"
            when (cell) {
                is CellValue.Empty -> sb.append("""<c r="$ref"/>""")
                is CellValue.Numeric -> {
                    sb.append("""<c r="$ref"><v>${cell.value}</v></c>""")
                }
                is CellValue.Text -> {
                    val text = escapeXml(cell.value)
                    sb.append("""<c r="$ref" t="inlineStr"><is><t>$text</t></is></c>""")
                }
            }
        }
        sb.append("</row>")
    }

    private fun columnLabel(index: Int): String {
        var i = index
        val label = StringBuilder()
        while (i >= 0) {
            label.insert(0, ('A' + i % 26))
            i = i / 26 - 1
        }
        return label.toString()
    }

    private fun escapeXml(value: String): String =
        value
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&apos;")

    private val CONTENT_TYPES = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
          <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
          <Default Extension="xml" ContentType="application/xml"/>
          <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
          <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
          <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
          <Override PartName="/docProps/core.xml" ContentType="application/vnd.openxmlformats-package.core-properties+xml"/>
          <Override PartName="/docProps/app.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.extended-properties+xml"/>
        </Types>
    """.trimIndent()

    private val ROOT_RELS = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
          <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/package/2006/relationships/metadata/core-properties" Target="docProps/core.xml"/>
          <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/extended-properties" Target="docProps/app.xml"/>
        </Relationships>
    """.trimIndent()

    private val WORKBOOK_RELS = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
          <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
          <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
        </Relationships>
    """.trimIndent()

    private val STYLES = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
          <fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>
          <fills count="1"><fill><patternFill patternType="none"/></fill></fills>
          <borders count="1"><border><left/><right/><top/><bottom/></border></borders>
          <cellStyleXfs count="1"><xf/></cellStyleXfs>
          <cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellXfs>
        </styleSheet>
    """.trimIndent()

    private val CORE_PROPS = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <cp:coreProperties xmlns:cp="http://schemas.openxmlformats.org/package/2006/metadata/core-properties"
            xmlns:dc="http://purl.org/dc/elements/1.1/"
            xmlns:dcterms="http://purl.org/dc/terms/"
            xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance">
          <dc:creator>Gayatri Japa</dc:creator>
          <cp:lastModifiedBy>Gayatri Japa</cp:lastModifiedBy>
        </cp:coreProperties>
    """.trimIndent()

    private val APP_PROPS = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <Properties xmlns="http://schemas.openxmlformats.org/officeDocument/2006/extended-properties">
          <Application>Gayatri Japa</Application>
        </Properties>
    """.trimIndent()
}