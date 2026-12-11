package io.github.landwarderer.futon.moonlight.ui

import android.graphics.Bitmap
import coil3.size.Size
import coil3.transform.Transformation

/**
 * Cheap "frosted glass" blur for the home banner. Coil 3 ships no blur
 * transformation, so this one shrinks the cover to a tiny bitmap and runs a
 * small box blur on it. The ImageView stretches the result back up with
 * bilinear filtering, which smooths it even more. Works on any Android
 * version and costs almost nothing, which matters on older phones.
 */
class BannerBlurTransformation(
    private val targetWidth: Int = 64,
    private val radius: Int = 3,
) : Transformation() {

    override val cacheKey: String = "${javaClass.name}-$targetWidth-$radius"

    override suspend fun transform(input: Bitmap, size: Size): Bitmap {
        var current = input
        // Halve step by step: much better quality than one huge jump.
        while (current.width / 2 >= targetWidth && current.height / 2 >= 2) {
            val next = Bitmap.createScaledBitmap(current, current.width / 2, current.height / 2, true)
            if (current !== input) current.recycle()
            current = next
        }
        if (current.width > targetWidth) {
            val h = (current.height * targetWidth.toFloat() / current.width).toInt().coerceAtLeast(1)
            val next = Bitmap.createScaledBitmap(current, targetWidth, h, true)
            if (current !== input) current.recycle()
            current = next
        }

        val w = current.width
        val h = current.height
        val pixels = IntArray(w * h)
        current.getPixels(pixels, 0, w, 0, 0, w, h)
        if (current !== input) current.recycle()

        val tmp = IntArray(w * h)
        repeat(2) {
            boxPass(pixels, tmp, w, h, radius, horizontal = true)
            boxPass(tmp, pixels, w, h, radius, horizontal = false)
        }

        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        out.setPixels(pixels, 0, w, 0, 0, w, h)
        return out
    }

    private fun boxPass(src: IntArray, dst: IntArray, w: Int, h: Int, r: Int, horizontal: Boolean) {
        val n = 2 * r + 1
        for (y in 0 until h) {
            for (x in 0 until w) {
                var rs = 0
                var gs = 0
                var bs = 0
                for (k in -r..r) {
                    val sx = if (horizontal) (x + k).coerceIn(0, w - 1) else x
                    val sy = if (horizontal) y else (y + k).coerceIn(0, h - 1)
                    val p = src[sy * w + sx]
                    rs += (p shr 16) and 0xFF
                    gs += (p shr 8) and 0xFF
                    bs += p and 0xFF
                }
                dst[y * w + x] = (0xFF shl 24) or ((rs / n) shl 16) or ((gs / n) shl 8) or (bs / n)
            }
        }
    }
}
