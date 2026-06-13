package com.example.notelens.data.model

data class OcrResult(
    val fullText: String,
    val blocks: List<TextBlock>,
    val confidence: Float
)