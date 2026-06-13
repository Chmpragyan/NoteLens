package com.example.notelens.data.model

import com.example.notelens.ml.TextBlock

data class OcrResult(
    val fullText: String,
    val blocks: List<TextBlock>,
    val confidence: Float
)