package com.example.pallinerosse

import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import java.util.Random

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var bouncingBallView: BouncingBallView
    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private lateinit var gameOverTextView: TextView
    private lateinit var restartButton: Button
    private lateinit var closeButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableFullScreen()
        setContentView(R.layout.activity_main)

        bouncingBallView = findViewById(R.id.bouncingBallView)
        gameOverTextView = findViewById(R.id.gameOverTextView)
        restartButton = findViewById(R.id.restartButton)
        closeButton = findViewById(R.id.closeButton)

        restartButton.setOnClickListener {
            startGame()
        }

        closeButton.setOnClickListener {
            finishAffinity() // Closes the app
        }

        bouncingBallView.setOnGameOverListener { hasWon ->
            runOnUiThread {
                gameOverTextView.text = if (hasWon) "HAI VINTO!" else "GAME OVER"
                gameOverTextView.visibility = View.VISIBLE
                restartButton.visibility = View.VISIBLE
                closeButton.visibility = View.VISIBLE
            }
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // It's important to wait for the view to be laid out before getting its dimensions
        bouncingBallView.post { startGame() }
    }

    private fun enableFullScreen() {
        // This is the modern way to enable edge-to-edge display.
        WindowCompat.setDecorFitsSystemWindows(window, false)
    }

    private fun startGame() {
        bouncingBallView.reset()
        gameOverTextView.visibility = View.GONE
        restartButton.visibility = View.GONE
        closeButton.visibility = View.GONE

        bouncingBallView.addBall(Ball(200f, 200f))

        val random = Random()
        for (i in 0..2) {
            val staticBallX = random.nextFloat() * (bouncingBallView.width - 80) + 40
            val staticBallY = random.nextFloat() * (bouncingBallView.height - 80) + 40
            bouncingBallView.addBall(Ball(staticBallX, staticBallY, color = Color.YELLOW, isStatic = true))
        }

        val shortSide = minOf(bouncingBallView.width, bouncingBallView.height)
        val lineLength = shortSide / 2f
        val halfLine = lineLength / 2f

        for (i in 0..2) {
            val angle = random.nextFloat() * 2 * Math.PI.toFloat()

            // Generate the center of the line in a safe area
            val cx = random.nextFloat() * (bouncingBallView.width - lineLength) + halfLine
            val cy = random.nextFloat() * (bouncingBallView.height - lineLength) + halfLine

            // Calculate start and end points from the center
            val startX = cx - halfLine * kotlin.math.cos(angle)
            val endX = cx + halfLine * kotlin.math.cos(angle)
            val startY = cy - halfLine * kotlin.math.sin(angle)
            val endY = cy + halfLine * kotlin.math.sin(angle)

            bouncingBallView.addLine(Line(startX, startY, endX, endY))
        }

        bouncingBallView.invalidate() // Redraw the view with the new balls
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also { accel ->
            sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val ax = -event.values[0] / 10f
            val ay = event.values[1] / 10f
            bouncingBallView.updateBalls(ax, ay)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used
    }
}
