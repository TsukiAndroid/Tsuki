package io.github.landwarderer.futon.achievements.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

/** The reader's local profile: a display name and a picture. Nothing leaves the device. */
@Singleton
class ProfileStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val avatarFile: File
        get() = File(File(context.filesDir, DIR).apply { mkdirs() }, AVATAR_NAME)

    var displayName: String
        get() = prefs.getString(KEY_NAME, null).orEmpty()
        set(value) = prefs.edit { putString(KEY_NAME, value.trim().take(MAX_NAME_LENGTH)) }

    val hasAvatar: Boolean
        get() = avatarFile.isFile && avatarFile.length() > 0L

    fun loadAvatar(): Bitmap? = if (hasAvatar) {
        runCatching { BitmapFactory.decodeFile(avatarFile.absolutePath) }.getOrNull()
    } else {
        null
    }

    /** Copies, crops to a square and shrinks the picked image. Returns false on any failure. */
    fun saveAvatar(uri: Uri): Boolean = runCatching {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return false
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
        var sample = 1
        while (bounds.outWidth / (sample * 2) >= TARGET_SIZE && bounds.outHeight / (sample * 2) >= TARGET_SIZE) {
            sample *= 2
        }
        val decoded = BitmapFactory.decodeByteArray(
            bytes, 0, bytes.size,
            BitmapFactory.Options().apply { inSampleSize = sample },
        ) ?: return false

        val rotation = readRotation(bytes)
        val side = minOf(decoded.width, decoded.height)
        val matrix = Matrix().apply {
            postRotate(rotation.toFloat())
            val scale = TARGET_SIZE.toFloat() / side
            postScale(scale, scale)
        }
        val square = Bitmap.createBitmap(
            decoded,
            (decoded.width - side) / 2,
            (decoded.height - side) / 2,
            side,
            side,
            matrix,
            true,
        )
        avatarFile.outputStream().use { square.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        true
    }.getOrDefault(false)

    private fun readRotation(bytes: ByteArray): Int {
        val temp = File(context.cacheDir, "avatar_probe.tmp")
        return try {
            temp.writeBytes(bytes)
            when (ExifInterface(temp.absolutePath).getAttributeInt(ExifInterface.TAG_ORIENTATION, 1)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } catch (_: Exception) {
            0
        } finally {
            temp.delete()
        }
    }

    private companion object {
        const val FILE = "tsuki_profile"
        const val KEY_NAME = "display_name"
        const val DIR = "profile"
        const val AVATAR_NAME = "avatar.jpg"
        const val MAX_NAME_LENGTH = 24
        const val TARGET_SIZE = 384
    }
}
