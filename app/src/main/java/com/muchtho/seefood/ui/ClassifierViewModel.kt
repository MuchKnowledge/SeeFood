package com.muchtho.seefood.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muchtho.seefood.classifier.Classification
import com.muchtho.seefood.classifier.ImageClassifier
import com.muchtho.seefood.classifier.LiteRtImageClassifier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** Everything the screen can show. One sealed type = the UI can never be in two states at once. */
sealed interface ScreenState {
    data object Idle : ScreenState
    data class Thinking(val image: Bitmap) : ScreenState
    data class Done(val image: Bitmap, val result: Classification) : ScreenState
    data class Failed(val message: String) : ScreenState
}

/**
 * Holds the classifier and the screen state across configuration changes (rotation).
 *
 * AndroidViewModel gives us an Application context for assets. It is the simplest option for
 * a single-module app; in stage 5 we replace it with constructor injection via DI.
 */
class ClassifierViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow<ScreenState>(ScreenState.Idle)
    val state: StateFlow<ScreenState> = _state.asStateFlow()

    // Loading the model takes ~100 ms and 22 MB; `lazy` defers it until the first photo,
    // so app start stays fast.
    private val classifierLazy = lazy<ImageClassifier> { LiteRtImageClassifier(application) }
    private val classifier: ImageClassifier by classifierLazy

    // The native model is not thread-safe, so only one inference runs at a time.
    private val inferenceLock = Mutex()
    private var currentJob: Job? = null

    fun onPhotoPicked(uri: Uri) {
        currentJob?.cancel() // a newer photo makes the old result irrelevant
        currentJob = viewModelScope.launch {
            try {
                val bitmap = withContext(Dispatchers.IO) {
                    BitmapLoader.load(getApplication<Application>().contentResolver, uri)
                }
                _state.value = ScreenState.Thinking(bitmap)
                // Inference is pure CPU work, so it belongs on Dispatchers.Default,
                // never on the main thread where it would freeze the UI.
                val result = withContext(Dispatchers.Default) {
                    inferenceLock.withLock { classifier.classify(bitmap) }
                }
                _state.value = ScreenState.Done(bitmap, result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = ScreenState.Failed(e.message ?: e.javaClass.simpleName)
            }
        }
    }

    override fun onCleared() {
        // Native memory is not freed by the GC on its own, so we release it explicitly.
        // viewModelScope is already cancelled here, but a native run() cannot be interrupted,
        // so we wait for the lock (at most one inference, a few dozen ms) before closing.
        if (classifierLazy.isInitialized()) {
            runBlocking { inferenceLock.withLock { classifier.close() } }
        }
    }
}
