package com.example.pallinerosse

import android.graphics.Color

data class Ball(
    var x: Float,
    var y: Float,
    var vx: Float = 0f,
    var vy: Float = 0f,
    val radius: Float = 40f,
    val color: Int = Color.RED,
    val isStatic: Boolean = false,
    var rotation: Float = 0f
)
