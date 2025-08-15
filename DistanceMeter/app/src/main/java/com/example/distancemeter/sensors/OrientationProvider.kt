package com.example.distancemeter.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.view.Surface
import android.view.WindowManager
import kotlin.math.PI

class OrientationProvider(context: Context) : SensorEventListener {

	private val sensorManager: SensorManager =
		context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
	private val rotationVectorSensor: Sensor? =
		sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
	private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

	private val rotationMatrix = FloatArray(9)
	private val adjustedRotationMatrix = FloatArray(9)
	private val orientationAngles = FloatArray(3)

	@Volatile
	var pitchDegrees: Double = 0.0
		private set

	fun start() {
		rotationVectorSensor?.also {
			sensorManager.registerListener(
				this,
				it,
				SensorManager.SENSOR_DELAY_GAME
			)
		}
	}

	fun stop() {
		sensorManager.unregisterListener(this)
	}

	override fun onSensorChanged(event: SensorEvent) {
		if (event.sensor.type != Sensor.TYPE_ROTATION_VECTOR) return

		SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)

		val displayRotation = windowManager.defaultDisplay.rotation
		when (displayRotation) {
			Surface.ROTATION_0 -> SensorManager.remapCoordinateSystem(
				rotationMatrix,
				SensorManager.AXIS_X,
				SensorManager.AXIS_Z,
				adjustedRotationMatrix
			)
			Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(
				rotationMatrix,
				SensorManager.AXIS_Z,
				SensorManager.AXIS_MINUS_X,
				adjustedRotationMatrix
			)
			Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(
				rotationMatrix,
				SensorManager.AXIS_MINUS_X,
				SensorManager.AXIS_MINUS_Z,
				adjustedRotationMatrix
			)
			Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(
				rotationMatrix,
				SensorManager.AXIS_MINUS_Z,
				SensorManager.AXIS_X,
				adjustedRotationMatrix
			)
		}

		SensorManager.getOrientation(adjustedRotationMatrix, orientationAngles)
		// orientationAngles[1] is pitch in radians, range [-PI/2, PI/2]
		pitchDegrees = orientationAngles[1] * 180.0 / PI
	}

	override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
		// No-op
	}
}