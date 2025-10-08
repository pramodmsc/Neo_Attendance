package com.nyxses.attendance.ui

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nyxses.attendance.R
import com.nyxses.attendance.adapters.AttendanceAdapter
import com.nyxses.attendance.data.AppDatabase
import com.nyxses.attendance.data.AttendanceEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class AttendanceActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var capturedImageView: ImageView
    private lateinit var captureButton: Button
    private lateinit var cameraExecutor: ExecutorService
    private var imageCapture: ImageCapture? = null
    private var cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
    private lateinit var recyclerView: RecyclerView
    private lateinit var database: AppDatabase

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                startCamera()
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.attendance_layout)

        previewView = findViewById(R.id.previewView)
        capturedImageView = findViewById(R.id.capturedImageView)
        captureButton = findViewById(R.id.btnCapture)

        database = AppDatabase.getDatabase(this)
        cameraExecutor = Executors.newSingleThreadExecutor()

        // Request Camera Permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
        findViewById<Button>(R.id.btnToggleCamera).setOnClickListener {
            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            startCamera() // restart camera with new selector
        }
        captureButton.setOnClickListener {
            capturePhoto()
        }

        // Load today's attendance image if available
        lifecycleScope.launch {
            //  loadTodayAttendance()
        }

        recyclerView = findViewById(R.id.recyclerViewAttendance)
        recyclerView.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            loadAllAttendance()
        }
    }

    private fun displayAttendanceList(list: List<AttendanceEntity>) {
        val adapter = AttendanceAdapter(list)
        recyclerView.adapter = adapter
    }

    private suspend fun loadAllAttendance() {
        withContext(Dispatchers.IO) {
            val attendanceList = database.attendanceDao().getAllAttendance()
            withContext(Dispatchers.Main) {
                displayAttendanceList(attendanceList)
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)

        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            imageCapture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
                )
            } catch (exc: Exception) {
                Log.e("CameraX", "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun capturePhoto() {
        val imageCapture = imageCapture ?: return

        val photoFile = File(
            externalMediaDirs.first(),
            "attendance_${System.currentTimeMillis()}.jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exception: ImageCaptureException) {
                    Toast.makeText(
                        this@AttendanceActivity,
                        "Capture failed: ${exception.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.e("CameraX", "Photo capture failed", exception)
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    Toast.makeText(this@AttendanceActivity, "Photo captured", Toast.LENGTH_SHORT)
                        .show()

                    val todayDate = getTodayDate()

                    // Display in ImageView
                    val bitmap = BitmapFactory.decodeFile(photoFile.absolutePath)
                    capturedImageView.setImageBitmap(bitmap)

                    // Save attendance record to DB
                    lifecycleScope.launch {
                        saveAttendance(todayDate, photoFile.absolutePath)
                    }
                }
            }
        )
    }

    private suspend fun saveAttendance(date: String, imagePath: String) {
        withContext(Dispatchers.IO) {
            val existingRecord = database.attendanceDao().getAttendanceByDate(date)
            if (existingRecord != null) {
                // Update existing record for today
//                database.attendanceDao().updateAttendance(imagePath, date)
//                Log.d("AttendanceDB", "Attendance updated for $date")
//            } else {
                // Insert new record
                val attendance = AttendanceEntity(date = date, imagePath = imagePath)
                database.attendanceDao().insertAttendance(attendance)
                Log.d("AttendanceDB", "Attendance inserted for $date")
            }
        }
        Toast.makeText(this@AttendanceActivity, "Attendance recorded", Toast.LENGTH_SHORT).show()

    }


//    private suspend fun loadTodayAttendance() {
//        withContext(Dispatchers.IO) {
//            val todayDate = getTodayDate()
//            val record = database.attendanceDao().getAttendanceByDate(todayDate)
//            withContext(Dispatchers.Main) {
//                if (record != null) {
//                    val bitmap = BitmapFactory.decodeFile(record.imagePath)
//                    capturedImageView.setImageBitmap(bitmap)
//                } else {
//                    capturedImageView.setImageResource(android.R.color.transparent)
//                }
//            }
//        }
//    }

    private fun getTodayDate(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        return sdf.format(Date())
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
