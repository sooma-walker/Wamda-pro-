package com.wamdapro.app.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream

object ImageBase64Helper {

    /**
     * يحول الصورة المختارة من المعرض إلى Data URI (JPEG) مضغوطة بأقل من 1.5MB
     * لتتوافق تماماً مع فحص Magic Bytes وحد الـ 5MB في خادم ومضة برو.
     */
    fun uriToDataUri(context: Context, uri: Uri, maxDimension: Int = 1280): String? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return null

            val ratio = minOf(
                maxDimension.toFloat() / original.width,
                maxDimension.toFloat() / original.height,
                1f
            )
            val scaled = if (ratio < 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width * ratio).toInt().coerceAtLeast(1),
                    (original.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (scaled !== original) scaled.recycle()
            original.recycle()
            "data:image/jpeg;base64,$encoded"
        } catch (_: Exception) {
            null
        }
    }
}
