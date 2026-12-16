# SeeFood

[![Android CI](https://github.com/MuchKnowledge/SeeFood/actions/workflows/android.yml/badge.svg)](https://github.com/MuchKnowledge/SeeFood/actions/workflows/android.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white)

> "Shazam for food." It recognizes exactly one food. It is very good at it.

An Android app that tells you whether the thing in front of your camera is a **hot dog** or **not a hot dog**,
using a neural network that runs entirely **on device**. No server, no cloud, no data leaves the phone.
A tribute to Jian-Yang's legendary app from HBO's *Silicon Valley*.

## Demo

_Coming soon._

## Tech stack

| Layer | Technology |
| --- | --- |
| UI | Jetpack Compose, Material 3 |
| Camera | CameraX (Preview + ImageAnalysis, `camera-compose`) |
| On-device ML | LiteRT (formerly TensorFlow Lite), MobileNet |
| Architecture | MVVM / UDF, Kotlin Coroutines + Flow |
| Build | AGP 9, Gradle version catalog |
| CI | GitHub Actions |

## How it works

1. CameraX streams frames to an `ImageAnalysis` analyzer.
2. Each frame is resized and converted into the model's input tensor.
3. LiteRT runs the model on device.
4. The top predictions are mapped to a single verdict: **Hotdog** or **Not hotdog**.

## Getting started

```bash
git clone https://github.com/MuchKnowledge/SeeFood.git
```

Open the project in Android Studio, let Gradle sync, and run the `app` configuration on a device with a camera.

## Roadmap

- [ ] Classify a single image from the gallery
- [ ] Live camera classification
- [ ] Verdict screen with animation
- [ ] Multi-module architecture + DI
- [ ] Custom fine-tuned binary model
- [ ] Baseline Profiles and benchmarks

## Disclaimer

This is a fan-made learning project, not affiliated with HBO.
