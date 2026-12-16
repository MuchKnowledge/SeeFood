package com.muchtho.seefood.classifier

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassifierMathTest {

    @Test
    fun `softmax sums to one`() {
        val probabilities = ClassifierMath.softmax(floatArrayOf(2f, 1f, 0.1f, -3f))
        assertEquals(1f, probabilities.sum(), 1e-5f)
    }

    @Test
    fun `softmax keeps the order of logits`() {
        val probabilities = ClassifierMath.softmax(floatArrayOf(0.5f, 3f, -1f))
        assertTrue(probabilities[1] > probabilities[0])
        assertTrue(probabilities[0] > probabilities[2])
    }

    @Test
    fun `softmax of equal logits is uniform`() {
        val probabilities = ClassifierMath.softmax(floatArrayOf(7f, 7f, 7f, 7f))
        assertArrayEquals(floatArrayOf(0.25f, 0.25f, 0.25f, 0.25f), probabilities, 1e-6f)
    }

    @Test
    fun `softmax does not overflow on huge logits`() {
        val probabilities = ClassifierMath.softmax(floatArrayOf(1000f, 999f))
        assertTrue(probabilities.none { it.isNaN() })
        assertEquals(1f, probabilities.sum(), 1e-5f)
    }

    @Test
    fun `topK returns indices of the largest values, largest first`() {
        val top = ClassifierMath.topKIndices(floatArrayOf(0.1f, 0.5f, 0.05f, 0.35f), k = 2)
        assertEquals(listOf(1, 3), top)
    }

    @Test
    fun `argb pixel is split into normalized RGB in that order`() {
        // 0xAARRGGBB: alpha is ignored, red = 255, green = 0, blue = 51
        val floats = ClassifierMath.argbToNormalizedRgb(intArrayOf(0x80FF0033.toInt()))
        assertArrayEquals(floatArrayOf(1f, 0f, 0.2f), floats, 1e-6f)
    }

    @Test
    fun `pixels are laid out one after another as RGB triples`() {
        val black = 0xFF000000.toInt()
        val white = 0xFFFFFFFF.toInt()
        val floats = ClassifierMath.argbToNormalizedRgb(intArrayOf(black, white))
        assertArrayEquals(floatArrayOf(0f, 0f, 0f, 1f, 1f, 1f), floats, 1e-6f)
    }
}
