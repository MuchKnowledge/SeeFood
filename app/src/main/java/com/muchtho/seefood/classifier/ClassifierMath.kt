package com.muchtho.seefood.classifier

import kotlin.math.exp

/**
 * Pure math that turns raw model output into something readable.
 * No Android imports here on purpose: this file is covered by plain JVM unit tests.
 */
object ClassifierMath {

    /**
     * Converts logits (raw scores, any sign, any scale) into probabilities that sum to 1.
     *
     * We subtract the max logit before exp() to avoid float overflow: exp(1000f) is Infinity,
     * while exp(1000f - 1000f) is 1. The result is mathematically identical.
     */
    fun softmax(logits: FloatArray): FloatArray {
        require(logits.isNotEmpty()) { "logits must not be empty" }
        val max = logits.max()
        val exps = FloatArray(logits.size) { i -> exp(logits[i] - max) }
        val sum = exps.sum()
        return FloatArray(exps.size) { i -> exps[i] / sum }
    }

    /** Indices of the [k] largest values, largest first. */
    fun topKIndices(values: FloatArray, k: Int): List<Int> {
        require(k > 0) { "k must be positive" }
        return values.indices.sortedByDescending { values[it] }.take(k)
    }

    /**
     * Converts Android ARGB_8888 pixels into the model's input layout:
     * float32, shape [height, width, 3], channels in RGB order, each value in 0..1.
     *
     * An ARGB pixel is one Int: 0xAARRGGBB. We shift and mask to pull out each channel,
     * then divide by 255 because the model was trained on values between 0.0 and 1.0.
     */
    fun argbToNormalizedRgb(pixels: IntArray): FloatArray {
        val out = FloatArray(pixels.size * 3)
        for (i in pixels.indices) {
            val p = pixels[i]
            out[i * 3] = ((p shr 16) and 0xFF) / 255f // R
            out[i * 3 + 1] = ((p shr 8) and 0xFF) / 255f // G
            out[i * 3 + 2] = (p and 0xFF) / 255f // B
        }
        return out
    }
}
