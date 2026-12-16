package com.muchtho.seefood.ui

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muchtho.seefood.classifier.Classification
import com.muchtho.seefood.classifier.Verdict

/** Stateful entry point: wires the ViewModel and the system photo picker. */
@Composable
fun SeeFoodRoute(viewModel: ClassifierViewModel = viewModel()) {
    // collectAsStateWithLifecycle stops collecting when the app goes to background,
    // unlike plain collectAsState.
    val state by viewModel.state.collectAsStateWithLifecycle()

    // Photo Picker: no storage permission needed, the user grants access to one photo only.
    val pickPhoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri -> if (uri != null) viewModel.onPhotoPicked(uri) }

    SeeFoodScreen(
        state = state,
        onPickPhoto = {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
    )
}

/** Stateless screen: only renders [state]. Easy to preview and to test. */
@Composable
fun SeeFoodScreen(state: ScreenState, onPickPhoto: () -> Unit) {
    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("SeeFood", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)

            when (state) {
                ScreenState.Idle -> Text("Pick a photo and I will tell you if it is a hot dog.")
                is ScreenState.Thinking -> {
                    Photo(state.image)
                    CircularProgressIndicator()
                }
                is ScreenState.Done -> {
                    Photo(state.image)
                    VerdictBanner(state.result.verdict)
                    TopPredictions(state.result)
                }
                is ScreenState.Failed -> Text("Something went wrong: ${state.message}", color = MaterialTheme.colorScheme.error)
            }

            Button(onClick = onPickPhoto) { Text("Pick a photo") }
        }
    }
}

@Composable
private fun Photo(bitmap: Bitmap) {
    Image(
        bitmap = bitmap.asImageBitmap(),
        contentDescription = "Selected photo",
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .clip(RoundedCornerShape(16.dp)),
    )
}

@Composable
private fun VerdictBanner(verdict: Verdict) {
    val (text, color) = when (verdict) {
        Verdict.HOTDOG -> "Hotdog!" to Color(0xFF2E7D32)
        Verdict.NOT_HOTDOG -> "Not hotdog!" to Color(0xFFC62828)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.displaySmall, color = color, fontWeight = FontWeight.Black)
    }
}

/** Debug view: shows what the network actually "thinks". Very useful while learning. */
@Composable
private fun TopPredictions(result: Classification) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        result.topPredictions.forEach { prediction ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(prediction.label)
                Text("%.1f%%".format(prediction.probability * 100))
            }
            LinearProgressIndicator(progress = { prediction.probability }, modifier = Modifier.fillMaxWidth())
        }
        Text("Inference: ${result.inferenceTimeMs} ms", style = MaterialTheme.typography.labelSmall)
    }
}
