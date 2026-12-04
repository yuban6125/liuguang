package com.shiningmemory.cards.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sign

/**
 * Restored 1.3.0 responsive gravity-aligned tilt controller (SENSOR_DELAY_UI).
 */
@Composable
fun rememberGyroTiltOffset(
    enabled: Boolean,
    recenterTrigger: Int = 0
): State<Offset> {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val tiltState = remember { mutableStateOf(Offset.Zero) }

    DisposableEffect(enabled, recenterTrigger, lifecycleOwner) {
        if (!enabled) {
            tiltState.value = Offset.Zero
            return@DisposableEffect onDispose {}
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
        val accelSensor = if (gravitySensor == null) {
            sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        } else null
        val activeSensor = gravitySensor ?: accelSensor

        var lowPassGx = 0f
        var lowPassGy = 0f
        var lowPassGz = 9.81f
        var initialized = false

        var refPitchDeg = 0f
        var prevPitchDeg = 0f
        var smoothedNormX = 0f
        var smoothedNormY = 0f
        var lastTimestampNs = 0L
        var isRegistered = false

        fun applyDeadzone(deg: Float, deadzoneDeg: Float = 1.5f): Float {
            return if (abs(deg) <= deadzoneDeg) {
                0f
            } else {
                deg - sign(deg) * deadzoneDeg
            }
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val dt = if (lastTimestampNs == 0L) {
                    0.05f
                } else {
                    ((event.timestamp - lastTimestampNs) * 1e-9f).coerceIn(0.005f, 0.25f)
                }
                lastTimestampNs = event.timestamp

                val gx: Float
                val gy: Float
                val gz: Float
                if (event.sensor.type == Sensor.TYPE_GRAVITY) {
                    gx = event.values[0]
                    gy = event.values[1]
                    gz = event.values[2]
                } else {
                    if (!initialized) {
                        lowPassGx = event.values[0]
                        lowPassGy = event.values[1]
                        lowPassGz = event.values[2]
                    } else {
                        val alpha = (dt / (0.14f + dt)).coerceIn(0.08f, 0.45f)
                        lowPassGx += (event.values[0] - lowPassGx) * alpha
                        lowPassGy += (event.values[1] - lowPassGy) * alpha
                        lowPassGz += (event.values[2] - lowPassGz) * alpha
                    }
                    gx = lowPassGx
                    gy = lowPassGy
                    gz = lowPassGz
                }

                val rollDeg = Math.toDegrees(
                    atan2(-gx.toDouble(), hypot(gy.toDouble(), gz.toDouble()))
                ).toFloat()
                val pitchDeg = Math.toDegrees(
                    atan2(gy.toDouble(), hypot(gx.toDouble(), gz.toDouble()))
                ).toFloat()

                if (!initialized) {
                    initialized = true
                    refPitchDeg = if (abs(pitchDeg) < 13f) 0f else pitchDeg
                    prevPitchDeg = pitchDeg
                } else {
                    val pitchVelocity = abs(pitchDeg - prevPitchDeg) / dt
                    prevPitchDeg = pitchDeg

                    if (abs(pitchDeg) < 11f && gz > 0f) {
                        val flatSnapAlpha = (dt * 6.5f).coerceIn(0f, 1f)
                        refPitchDeg += (0f - refPitchDeg) * flatSnapAlpha
                    } else {
                        val adaptRate = if (pitchVelocity < 10f) 0.95f else 0.14f
                        val adaptAlpha = (dt * adaptRate).coerceIn(0f, 1f)
                        refPitchDeg += (pitchDeg - refPitchDeg) * adaptAlpha
                    }
                }

                val cleanRoll = applyDeadzone(rollDeg, deadzoneDeg = 1.5f)
                val cleanPitch = applyDeadzone(pitchDeg - refPitchDeg, deadzoneDeg = 1.5f)

                val targetNormX = (cleanRoll / 20f).coerceIn(-1f, 1f)
                val targetNormY = (cleanPitch / 18f).coerceIn(-1f, 1f)

                val smoothFactor = (dt * 11f).coerceIn(0.15f, 0.65f)
                smoothedNormX += (targetNormX - smoothedNormX) * smoothFactor
                smoothedNormY += (targetNormY - smoothedNormY) * smoothFactor

                val finalX = if (abs(smoothedNormX) < 0.009f && targetNormX == 0f) 0f else smoothedNormX
                val finalY = if (abs(smoothedNormY) < 0.009f && targetNormY == 0f) 0f else smoothedNormY

                val current = tiltState.value
                if (hypot(finalX - current.x, finalY - current.y) > 0.007f ||
                    ((finalX == 0f && finalY == 0f) && (current.x != 0f || current.y != 0f))
                ) {
                    tiltState.value = Offset(finalX, finalY)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        fun startListening() {
            if (!isRegistered && activeSensor != null) {
                initialized = false
                lastTimestampNs = 0L
                sensorManager?.registerListener(listener, activeSensor, SensorManager.SENSOR_DELAY_UI)
                isRegistered = true
            }
        }

        fun stopListening() {
            if (isRegistered) {
                sensorManager?.unregisterListener(listener)
                isRegistered = false
            }
        }

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> startListening()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> stopListening()
                else -> Unit
            }
        }

        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            startListening()
        }

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            stopListening()
        }
    }

    return tiltState
}
