package com.muchtho.seefood.classifier

import org.junit.Assert.assertEquals
import org.junit.Test

class VerdictPolicyTest {

    @Test
    fun `confident hotdog on top is a hotdog`() {
        val verdict = VerdictPolicy.decide(listOf(Prediction("hotdog", 0.9f), Prediction("burrito", 0.05f)))
        assertEquals(Verdict.HOTDOG, verdict)
    }

    @Test
    fun `hotdog in second place is not a hotdog`() {
        val verdict = VerdictPolicy.decide(listOf(Prediction("pizza", 0.6f), Prediction("hotdog", 0.3f)))
        assertEquals(Verdict.NOT_HOTDOG, verdict)
    }

    @Test
    fun `unsure hotdog below the threshold is not a hotdog`() {
        val verdict = VerdictPolicy.decide(listOf(Prediction("hotdog", 0.2f), Prediction("bagel", 0.19f)))
        assertEquals(Verdict.NOT_HOTDOG, verdict)
    }

    @Test
    fun `no predictions is not a hotdog`() {
        assertEquals(Verdict.NOT_HOTDOG, VerdictPolicy.decide(emptyList()))
    }
}
