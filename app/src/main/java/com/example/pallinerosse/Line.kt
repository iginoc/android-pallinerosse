package com.example.pallinerosse

import android.graphics.Color

data class Line(
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val color: Int = Color.RED
)
