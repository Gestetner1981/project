package com.example.distancemeter

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.example.distancemeter.sensors.OrientationProvider
import kotlin.math.tan

class MainActivity : ComponentActivity() {

	private lateinit var previewView: PreviewView
	private lateinit var distanceText: TextView
	private lateinit var angleText: TextView
	private lateinit var heightInput: EditText
	private lateinit var measureButton: Button

	private lateinit var orientationProvider: OrientationProvider
	private val uiHandler = Handler(Looper.getMainLooper())
	private val updateRunnable = object : Runnable {
		override fun run() {
			estimateDistance(live = true)
			uiHandler.postDelayed(this, 100L)
		}
	}

	private val requestPermissionLauncher =
		registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
			if (isGranted) startCamera() else finish()
		}

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_main)

		previewView = findViewById(R.id.previewView)
		distanceText = findViewById(R.id.distanceText)
		angleText = findViewById(R.id.angleText)
		heightInput = findViewById(R.id.heightInput)
		measureButton = findViewById(R.id.measureButton)

		orientationProvider = OrientationProvider(this)

		measureButton.setOnClickListener {
			estimateDistance(live = false)
		}

		if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
			startCamera()
		} else {
			requestPermissionLauncher.launch(Manifest.permission.CAMERA)
		}
	}

	override fun onResume() {
		super.onResume()
		orientationProvider.start()
		uiHandler.post(updateRunnable)
	}

	override fun onPause() {
		super.onPause()
		uiHandler.removeCallbacks(updateRunnable)
		orientationProvider.stop()
	}

	private fun startCamera() {
		val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
		cameraProviderFuture.addListener({
			val cameraProvider = cameraProviderFuture.get()
			val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
			val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
			try {
				cameraProvider.unbindAll()
				cameraProvider.bindToLifecycle(this, cameraSelector, preview)
			} catch (_: Exception) { }
		}, ContextCompat.getMainExecutor(this))
	}

	private fun estimateDistance(live: Boolean) {
		val cameraHeightMeters = heightInput.text.toString().toDoubleOrNull() ?: return
		val pitchDegrees = orientationProvider.pitchDegrees
		val pitchRadians = Math.toRadians(pitchDegrees)
		val tanValue = tan(pitchRadians)
		if (tanValue <= 0.0) return
		val distanceMeters = cameraHeightMeters / tanValue
		if (live) {
			distanceText.text = String.format("%.2f m", distanceMeters)
			angleText.text = String.format("Angle: %.0f°", pitchDegrees)
		} else {
			distanceText.text = String.format("%.2f m", distanceMeters)
			angleText.text = String.format("Angle: %.0f° (hold)", pitchDegrees)
		}
	}
}