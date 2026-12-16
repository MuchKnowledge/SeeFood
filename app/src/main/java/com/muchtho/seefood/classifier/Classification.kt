package com.muchtho.seefood.classifier

/** One class the model believes might be in the picture. */
data class Prediction(
    val label: String,
    /** Probability in 0..1 after softmax. */
    val probability: Float,
)

/** The only two answers this app will ever give. */
enum class Verdict { HOTDOG, NOT_HOTDOG }

/** Everything the UI needs to show after one run of the model. */
data class Classification(
    val verdict: Verdict,
    /** Most likely classes, highest probability first. */
    val topPredictions: List<Prediction>,
    val inferenceTimeMs: Long,
)
