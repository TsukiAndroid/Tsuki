package io.github.space4414.tsuki.novel.ui.reader

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NovelHtmlTemplateTest {

	@Test
	fun sanitizeChapterHtml_preservesReadingContentAndImages() {
		val html = """
			<article>
				<h2>Chapter title</h2>
				<p>Readable <strong>chapter</strong> text.</p>
				<img src="https://cdn.example.org/cover.jpg" alt="Cover">
				<a href="https://example.org/source">Source</a>
			</article>
		""".trimIndent()

		val sanitized = NovelHtmlTemplate.sanitizeChapterHtml(html)

		assertTrue(sanitized.contains("Chapter title"))
		assertTrue(sanitized.contains("Readable"))
		assertTrue(sanitized.contains("<strong>chapter</strong>"))
		assertTrue(sanitized.contains("https://cdn.example.org/cover.jpg"))
		assertTrue(sanitized.contains("https://example.org/source"))
	}

	@Test
	fun sanitizeChapterHtml_removesExecutableMarkupAndUnsafeUrls() {
		val html = """
			<p onclick="alert(1)">Safe text</p>
			<script>alert(document.cookie)</script>
			<iframe src="https://attacker.example"></iframe>
			<img src="x" onerror="alert(1)">
			<a href="javascript:alert(1)">Unsafe link</a>
		""".trimIndent()

		val sanitized = NovelHtmlTemplate.sanitizeChapterHtml(html)

		assertTrue(sanitized.contains("Safe text"))
		assertTrue(sanitized.contains("Unsafe link"))
		assertFalse(sanitized.contains("<script"))
		assertFalse(sanitized.contains("<iframe"))
		assertFalse(sanitized.contains("onclick"))
		assertFalse(sanitized.contains("onerror"))
		assertFalse(sanitized.contains("javascript:"))
		assertFalse(sanitized.contains("document.cookie"))
	}
}
