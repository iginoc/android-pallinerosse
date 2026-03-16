package com.example.pallinerosse

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import kotlin.math.pow
import kotlin.math.sqrt

class BouncingBallView(context: Context, attrs: AttributeSet?) : View(context, attrs) {

    private val balls = mutableListOf<Ball>()
    private val lines = mutableListOf<Line>()
    private val paint = Paint()
    private var gameOver = false
    private var gameOverListener: ((Boolean) -> Unit)? = null

    init {
        paint.style = Paint.Style.FILL
        paint.strokeWidth = 10f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        for (ball in balls) {
            // Draw the 3D ball without rotation
            val lightColor = Color.WHITE
            val shadowColor = Color.DKGRAY

            paint.shader = RadialGradient(
                ball.x - ball.radius / 3,
                ball.y - ball.radius / 3,
                ball.radius,
                intArrayOf(lightColor, ball.color, shadowColor),
                floatArrayOf(0f, 0.8f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(ball.x, ball.y, ball.radius, paint)
            paint.shader = null

            // Draw a rotating cross on top
            canvas.save()
            canvas.rotate(ball.rotation, ball.x, ball.y)
            paint.color = Color.argb(100, 255, 255, 255) // Semi-transparent white
            paint.strokeWidth = 5f
            canvas.drawLine(ball.x - ball.radius, ball.y, ball.x + ball.radius, ball.y, paint)
            canvas.drawLine(ball.x, ball.y - ball.radius, ball.x, ball.y + ball.radius, paint)
            canvas.restore()
        }

        paint.strokeWidth = 10f // Reset stroke width for lines
        for (line in lines) {
            paint.color = line.color
            canvas.drawLine(line.startX, line.startY, line.endX, line.endY, paint)
        }
    }

    fun setOnGameOverListener(listener: (Boolean) -> Unit) {
        gameOverListener = listener
    }

    fun updateBalls(ax: Float, ay: Float) {
        if (gameOver) return

        val movingBalls = balls.filter { !it.isStatic }.toMutableList()
        val staticBalls = balls.filter { it.isStatic }.toMutableList()

        val ballsToRemove = mutableListOf<Ball>()

        for (ball in movingBalls) {
            ball.vx += ax
            ball.vy += ay

            ball.x += ball.vx
            ball.y += ball.vy
            ball.rotation += sqrt(ball.vx.pow(2) + ball.vy.pow(2)) // Update rotation based on speed

            if (ball.x < ball.radius) {
                ball.x = ball.radius
                ball.vx *= -0.8f
            } else if (ball.x > width - ball.radius) {
                ball.x = width - ball.radius
                ball.vx *= -0.8f
            }

            if (ball.y < ball.radius) {
                ball.y = ball.radius
                ball.vy *= -0.8f
            } else if (ball.y > height - ball.radius) {
                ball.y = height - ball.radius
                ball.vy *= -0.8f
            }

            for (staticBall in staticBalls) {
                val dx = ball.x - staticBall.x
                val dy = ball.y - staticBall.y
                val distance = sqrt(dx * dx + dy * dy)
                if (distance < ball.radius + staticBall.radius) {
                    ballsToRemove.add(staticBall)
                }
            }

            for (line in lines) {
                if (isBallTouchingLine(ball, line)) {
                    gameOver = true
                    gameOverListener?.invoke(false)
                    return
                }
            }
        }

        if (ballsToRemove.isNotEmpty()) {
            balls.removeAll(ballsToRemove)
            if (balls.none { it.isStatic }) {
                gameOver = true
                gameOverListener?.invoke(true)
            }
        }

        invalidate()
    }

    private fun isBallTouchingLine(ball: Ball, line: Line): Boolean {
        val startX = line.startX
        val startY = line.startY
        val endX = line.endX
        val endY = line.endY

        val lineLengthSq = (endX - startX).pow(2) + (endY - startY).pow(2)
        if (lineLengthSq == 0.0f) {
            return sqrt((ball.x - startX).pow(2) + (ball.y - startY).pow(2)) < ball.radius
        }

        var t = ((ball.x - startX) * (endX - startX) + (ball.y - startY) * (endY - startY)) / lineLengthSq
        t = t.coerceIn(0f, 1f)

        val closestX = startX + t * (endX - startX)
        val closestY = startY + t * (endY - startY)

        val distanceSq = (ball.x - closestX).pow(2) + (ball.y - closestY).pow(2)
        return distanceSq < ball.radius.pow(2)
    }

    fun addBall(ball: Ball) {
        balls.add(ball)
    }

    fun addLine(line: Line) {
        lines.add(line)
    }

    fun reset() {
        balls.clear()
        lines.clear()
        gameOver = false
        invalidate()
    }
}
