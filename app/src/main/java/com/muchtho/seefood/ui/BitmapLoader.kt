package com.muchtho.seefood.ui

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build

/**
 * Decodes a picked photo into a Bitmap we can read pixels from.
 *
 * Two details matter for ML:
 *  - ImageDecoder may return a HARDWARE bitmap that lives in GPU memory; getPixels() on it
 *    throws. We force a SOFTWARE allocator so the classifier can read the pixels.
 *  - ImageDecoder also applies EXIF rotation, so a portrait photo is not fed to the model sideways.
 *  - We downsample big photos while decoding: a 12 MP image would waste ~48 MB of RAM
 *    only to be shrunk to 224x224 a moment later.
 */
object BitmapLoader {
    private const val MAX_SIDE = 1024

    fun load(resolver: ContentResolver, uri: Uri): Bitmap =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(resolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > MAX_SIDE) {
                    val scale = MAX_SIDE.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt(),
                        (info.size.height * scale).toInt(),
                    )
                }
            }
        } else {
            // Pre-Android 9 fallback. No EXIF rotation here, acceptable for a pet project.
            val options = BitmapFactory.Options().apply { inSampleSize = 2 }
            resolver.openInputStream(uri).use { stream ->
                requireNotNull(BitmapFactory.decodeStream(stream, null, options)) {
                    "Cannot decode image $uri"
                }
            }
        }
}
