package com.muchtho.seefood.classifier

import android.graphics.Bitmap

/**
 * What the rest of the app knows about the neural network: give it a picture, get a verdict.
 * The UI depends on this interface, not on LiteRT, so the model can be swapped later
 * (our own fine-tuned model in stage 6) without touching the screen code.
 */
interface ImageClassifier : AutoCloseable {
    fun classify(bitmap: Bitmap): Classification
}
