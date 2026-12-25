# Java TTS Wrapper

A unified Java wrapper for Text-to-Speech (TTS) engines that aligns **Piper**, **PTTS (Phonon)**, and **Kokoro Fast API** under a single, consistent interface.

> **Platform Note:** In this setup, **Piper** and **PTTS (Phonon)** are configured for **Windows only**, while **Kokoro Fast API** is cross-platform and can run on any supported operating system (Windows, macOS, Linux).

---

## Features

- **Unified API:** Switch between local/Windows engines and HTTP-based Kokoro synthesis without rewriting application code.
- **Engine Support:**
    - **Piper** (Windows, local binary + ONNX voice models)
    - **XN-PTTS / Phonon** (Windows, local integration)
    - **Kokoro Fast API** (Cross-platform, HTTP/REST endpoint)
- **Extensible Architecture:** Clean provider/adapter boundary so additional TTS backends can be added later.

---

## Installation & Directory Layout

### 1. Piper (Windows Only)

Place the Piper installation under your configured piper home directory (e.g., `/piper_exe`) using the following layout:

```text
/piper_exe/
├── espeak-ng-data/
├── models/
├───    de/, fr/, etc. with all the model files
│   └── en/
│       └── cori/
│           └── high/
│               ├── en_GB-cori-high.onnx
│               └── en_GB-cori-high.onnx.json
├── pkconfig/
└── all windows executables and dlls (like piper.exe, espeak-ng.dll, etc.)
```

### 2. Phonon (Windows Only)
Place the xn-ptts installation (from https://github.com/gradium-ai/xn-ptts) under your configured ptts home directory (e.g., `/ptts`) using the following layout:
```text
/ptts/
├── models/
│   └── models--gradium--phonon-31m-en (with all the needed model files)
│   └── models--gradium--phonon-30m-de (with all the needed model files)
│   └── etc.
├── pkconfig/
└── all windows executables and dlls (like ptts.exe, etc.)
```

### 3. Kokoro Fast API
The simpliest way to get started is to use the [Kokoro Fast API](https://github.com/remsky/Kokoro-FastAPI) Docker image.
It's a lightweight, cross-platform, HTTP/REST server that can be used to synthesize text to speech.
Sadly, German voices are not supported yet and I did not found any other way to get them working.

Start it with 
```text
docker run -p 8880:8880 ghcr.io/remsky/kokoro-fastapi-cpu:latest
```