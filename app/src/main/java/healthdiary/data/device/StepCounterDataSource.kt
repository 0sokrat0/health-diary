package healthdiary.data.device

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

private const val SENSOR_TIMEOUT_MS = 3_000L

class StepCounterDataSource(private val context: Context) {
    suspend fun read(): Long? =
        withTimeoutOrNull(SENSOR_TIMEOUT_MS) {
            suspendCancellableCoroutine { continuation ->
                val manager = context.getSystemService(SensorManager::class.java)
                val sensor = manager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
                if (sensor == null) {
                    continuation.resume(null)
                    return@suspendCancellableCoroutine
                }
                val listener =
                    object : SensorEventListener {
                        override fun onSensorChanged(event: SensorEvent) {
                            manager.unregisterListener(this)
                            if (continuation.isActive) continuation.resume(event.values[0].toLong())
                        }

                        override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) = Unit
                    }
                manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
                continuation.invokeOnCancellation { manager.unregisterListener(listener) }
            }
        }
}
