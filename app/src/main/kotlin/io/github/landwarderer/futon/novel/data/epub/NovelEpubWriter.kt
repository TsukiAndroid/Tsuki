package io.github.landwarderer.futon.novel.data.epub

import org.jsoup.Jsoup
import org.jsoup.nodes.Entities
import org.koitharu.kotatsu.parsers.model.Manga
import org.koitharu.kotatsu.parsers.model.MangaChapter
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Creates an EPUB 2.0 book from chapter HTML returned by a novel source. */
object NovelEpubWriter {

    fun create(
        destination: File,
        manga: Manga,
        chapters: List<Pair<MangaChapter, String>>,
    ): File {
        require(chapters.isNotEmpty()) { "There are no chapters to save" }
        destination.parentFile?.let { check(it.exists() || it.mkdirs()) }

        val temporary = File(destination.parentFile, "\${destination.name}.tmp")
        try {
            ZipOutputStream(FileOutputStream(temporary)).use { zip ->
                val mimeBytes = "application/epub+zip".toByteArray(Charsets.US_ASCII)
                val crc = CRC32().apply { update(mimeBytes) }
                zip.putNextEntry(ZipEntry("mimetype").apply {
                    method = ZipEntry.STORED
                    size = mimeBytes.size.toLong()
                    compressedSize = mimeBytes.size.toLong()
                    this.crc = crc.value
                })
                zip.write(mimeBytes)
                zip.closeEntry()

                zip.addTextEntry(
                    "META-INF/container.xml",
                    """<?xml version="1.0" encoding="UTF-8"?>
<container version="1.0" xmlns="urn:oasis:names:tc:opendocument:xmlns:container">
  <rootfiles><rootfile full-path="OEBPS/content.opf" media-type="application/oebps-package+xml"/></rootfiles>
</container>""",
                )

                val chapterEntries = chapters.mapIndexed { index, pair ->
                    val fileName = "chapter_\${(index + 1).toString().padStart(4, '0')}.xhtml"
                    Triple(fileName, pair.first, pair.second)
                }
                val manifest = buildString {
                    append("""<item id="ncx" href="toc.ncx" media-type="application/x-dtbncx+xml"/>""")
                    chapterEntries.forEachIndexed { index, (fileName, _, _) ->
                        append("""<item id="chapter$index" href="Text/$fileName" media-type="application/xhtml+xml"/>""")
                    }
                }
                val spine = chapterEntries.indices.joinToString("") { """<itemref idref="chapter$it"/>""" }
                val title = xmlEscape(manga.title)
                val author = manga.authors.firstOrNull() ?: manga.author.orEmpty()
                val description = manga.description.orEmpty()

                zip.addTextEntry(
                    "OEBPS/content.opf",
                    """<?xml version="1.0" encoding="UTF-8"?>
<package xmlns="http://www.idpf.org/2007/opf" version="2.0" unique-identifier="book-id">
  <metadata xmlns:dc="http://purl.org/dc/elements/1.1/">
    <dc:title>$title</dc:title>
    <dc:creator>\${xmlEscape(author)}</dc:creator>
    <dc:language>en</dc:language>
    <dc:identifier id="book-id">urn:uuid:\${UUID.nameUUIDFromBytes(manga.url.toByteArray(Charsets.UTF_8))}</dc:identifier>
    <dc:description>\${xmlEscape(description)}</dc:description>
    <dc:source>\${xmlEscape(manga.publicUrl)}</dc:source>
  </metadata>
  <manifest>$manifest</manifest>
  <spine toc="ncx">$spine</spine>
</package>""",
                )

                val navPoints = chapterEntries.mapIndexed { index, (fileName, chapter, _) ->
                    """<navPoint id="navPoint$index" playOrder="\${index + 1}"><navLabel><text>\${xmlEscape(chapter.title ?: "Chapter \${index + 1}")}</text></navLabel><content src="Text/$fileName"/></navPoint>"""
                }.joinToString("")
                zip.addTextEntry(
                    "OEBPS/toc.ncx",
                    """<?xml version="1.0" encoding="UTF-8"?>
<ncx xmlns="http://www.daisy.org/z3986/2005/ncx/" version="2005-1">
  <head><meta name="dtb:uid" content="book-id"/></head>
  <docTitle><text>$title</text></docTitle>
  <navMap>$navPoints</navMap>
</ncx>""",
                )

                chapterEntries.forEachIndexed { index, (fileName, chapter, html) ->
                    val document = Jsoup.parseBodyFragment(html, chapter.url)
                    document.select("script, iframe, form, button, .ad, .advertisement").remove()
                    document.outputSettings()
                        .syntax(org.jsoup.nodes.Document.OutputSettings.Syntax.xml)
                        .escapeMode(Entities.EscapeMode.xhtml)
                        .charset(Charsets.UTF_8)
                    val body = document.body().html()
                    val chapterTitle = xmlEscape(chapter.title ?: "Chapter \${index + 1}")
                    val xhtml = """<?xml version="1.0" encoding="UTF-8"?>
<html xmlns="http://www.w3.org/1999/xhtml">
<head><title>$chapterTitle</title><meta charset="UTF-8"/></head>
<body><h2>$chapterTitle</h2>$body</body>
</html>"""
                    zip.addTextEntry("OEBPS/Text/$fileName", xhtml)
                }
            }

            if (destination.exists() && !destination.delete()) error("Unable to replace existing novel download")
            check(temporary.renameTo(destination)) { "Unable to finish novel download" }
            return destination
        } catch (error: Throwable) {
            temporary.delete()
            throw error
        }
    }

    private fun ZipOutputStream.addTextEntry(path: String, content: String) {
        putNextEntry(ZipEntry(path))
        write(content.toByteArray(Charsets.UTF_8))
        closeEntry()
    }

    private fun xmlEscape(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\\"", "&quot;")
        .replace("'", "&apos;")
}
