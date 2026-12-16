package com.muchtho.seefood.classifier

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.google.ai.edge.litert.Accelerator
import com.google.ai.edge.litert.CompiledModel

/**
 * Runs MobileNet V3 (ImageNet, 1001 classes) on device with LiteRT.
 *
 * Model facts we read in Netron:
 *  - input:  float32 [1, 224, 224, 3], RGB, values in 0..1
 *  - output: float32 [1, 1001] logits; index 0 is "background", 1..1000 are ImageNet classes
 *
 * Not thread-safe: call [classify] from one thread at a time (the ViewModel guarantees that).
 */
class LiteRtImageClassifier(context: Context) : ImageClassifier {

    private val model: CompiledModel = CompiledModel.create(
        context.assets,
        MODEL_ASSET,
        CompiledModel.Options(Accelerator.CPU),
    )

    // Buffers are allocated once and reused for every frame: allocating native memory
    // per call would be slow and would churn the garbage collector.
    private val inputBuffers = model.createInputBuffers()
    private val outputBuffers = model.createOutputBuffers()

    // 1001 lines, one per output index, so labels[i] describes logits[i].
    private val labels: List<String> =
        context.assets.open(LABELS_ASSET).bufferedReader().use { it.readLines() }

    private val pixels = IntArray(INPUT_SIZE * INPUT_SIZE)

    override fun classify(bitmap: Bitmap): Classification {
        val start = SystemClock.elapsedRealtime()

        // 1. Resize to what the network was trained on. filter = true gives bilinear
        //    smoothing, which is closer to how training images were resized.
        val scaled = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true)
        scaled.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE)
        if (scaled !== bitmap) scaled.recycle()

        // 2. Pixels -> normalized float tensor, then copy it into the native input buffer.
        inputBuffers[0].writeFloat(ClassifierMath.argbToNormalizedRgb(pixels))

        // 3. Inference.
        model.run(inputBuffers, outputBuffers)

        // 4. Logits -> probabilities -> top-5 human-readable labels.
        val probabilities = ClassifierMath.softmax(outputBuffers[0].readFloat())
        val top = ClassifierMath.topKIndices(probabilities, TOP_K).map { i ->
            Prediction(label = labels.getOrElse(i) { "#$i" }, probability = probabilities[i])
        }

        return Classification(
            verdict = VerdictPolicy.decide(top),
            topPredictions = top,
            inferenceTimeMs = SystemClock.elapsedRealtime() - start,
        )
    }

    override fun close() {
        inputBuffers.forEach { it.close() }
        outputBuffers.forEach { it.close() }
        model.close()
    }

    private companion object {
        const val MODEL_ASSET = "mobilenet_v3_large_224.tflite"
        const val LABELS_ASSET = "labels.txt"
        const val INPUT_SIZE = 224
        const val TOP_K = 5
    }
}
