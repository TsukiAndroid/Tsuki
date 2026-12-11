package io.github.landwarderer.futon.moonlight.ui

import android.content.Context
import android.util.AttributeSet
import androidx.annotation.AttrRes
import coil3.request.transformations
import coil3.size.Dimension
import coil3.size.Size
import io.github.landwarderer.futon.core.image.CoilImageView
import io.github.landwarderer.futon.core.util.ext.mangaExtra
import org.koitharu.kotatsu.parsers.model.Manga

/**
 * Image view for the blurred home banner. It reuses the app's Coil setup
 * (source headers, cookies, disk cache) through CoilImageView, but decodes
 * small and applies [BannerBlurTransformation].
 */
class BannerImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    @AttrRes defStyleAttr: Int = 0,
) : CoilImageView(context, attrs, defStyleAttr) {

    init {
        exactImageSize = Size(Dimension(DECODE_WIDTH), Dimension(DECODE_HEIGHT))
    }

    override fun newRequestBuilder() = super.newRequestBuilder().apply {
        transformations(listOf(BannerBlurTransformation()))
    }

    fun setBannerAsync(url: String?, manga: Manga?) = enqueueRequest(
        newRequestBuilder()
            .data(url)
            .mangaExtra(manga)
            .build(),
    )

    private companion object {
        const val DECODE_WIDTH = 256
        const val DECODE_HEIGHT = 384
    }
}
