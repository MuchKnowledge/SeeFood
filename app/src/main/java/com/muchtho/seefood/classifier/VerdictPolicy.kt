package com.muchtho.seefood.classifier

/**
 * Decides "hotdog or not" from the model's ranked predictions.
 *
 * ImageNet knows 1000 classes; exactly one of them is "hotdog". We say HOTDOG only when
 * that class is the model's top guess AND the model is reasonably sure about it.
 * The threshold keeps a blurry sausage-ish blob from being called a hot dog.
 */
object VerdictPolicy {
    const val HOTDOG_LABEL = "hotdog"
    const val MIN_CONFIDENCE = 0.3f

    fun decide(rankedPredictions: List<Prediction>): Verdict {
        val top = rankedPredictions.firstOrNull() ?: return Verdict.NOT_HOTDOG
        val isHotdog = top.label == HOTDOG_LABEL && top.probability >= MIN_CONFIDENCE
        return if (isHotdog) Verdict.HOTDOG else Verdict.NOT_HOTDOG
    }
}
