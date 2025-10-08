package com.nyxses.attendance.ui

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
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
import androidx.core.net.toUri
import com.nyxses.attendance.R
import com.nyxses.attendance.data.AppDatabase
import com.nyxses.attendance.data.StudentEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class RegisterActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private lateinit var btnCapture: Button
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var imgPreview: ImageView
    private lateinit var btnUpload: Button
    private lateinit var btnSeeAll: Button
    private lateinit var etFirstName: EditText
    private lateinit var etLastName: EditText
    private lateinit var etRollNumber: EditText
    private lateinit var etEmail: EditText
    private var capturedImagePath: String? = null

    private var imageCapture: ImageCapture? = null
    private var cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startCamera()
        } else {
            Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        previewView = findViewById(R.id.previewView)
        btnCapture = findViewById(R.id.btnSubmit)
        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        etRollNumber = findViewById(R.id.etRollNumber)
        etEmail = findViewById(R.id.etEmail)
        imgPreview = findViewById(R.id.imgPreview)
        btnUpload = findViewById(R.id.btnUpload)
        btnSeeAll = findViewById(R.id.btnViewAll) // Add this button in layout

        cameraExecutor = Executors.newSingleThreadExecutor()

        checkCameraPermission()

        btnCapture.setOnClickListener {
            takePhoto()
        }
        findViewById<Button>(R.id.btnToggleCamera).setOnClickListener {
            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                CameraSelector.DEFAULT_FRONT_CAMERA
            } else {
                CameraSelector.DEFAULT_BACK_CAMERA
            }
            startCamera() // restart camera with new selector
        }
        btnUpload.setOnClickListener {
            if (validateFields()) {
                saveStudentToDatabase()
            }
        }

        btnSeeAll.setOnClickListener {
            val intent = Intent(this, StudentListActivity::class.java)
            startActivity(intent)
        }

    }

    private fun validateFields(): Boolean {
        var isValid = true

        if (etFirstName.text.toString().trim().isEmpty()) {
            etFirstName.error = "First name is required"
            isValid = false
        }
        if (etLastName.text.toString().trim().isEmpty()) {
            etLastName.error = "Last name is required"
            isValid = false
        }
        if (etRollNumber.text.toString().trim().isEmpty()) {
            etRollNumber.error = "Roll number is required"
            isValid = false
        }
        if (etEmail.text.toString().trim().isEmpty()) {
            etEmail.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(etEmail.text.toString().trim())
                .matches()
        ) {
            etEmail.error = "Invalid email format"
            isValid = false
        }
        if (capturedImagePath == null) {
            Toast.makeText(this, "Please capture a photo", Toast.LENGTH_SHORT).show()
            isValid = false
        }
        return isValid
    }

    private fun saveStudentToDatabase() {
        val currentTimestamp = System.currentTimeMillis() // current date & time

        val student = StudentEntity(
            firstName = etFirstName.text.toString().trim(),
            lastName = etLastName.text.toString().trim(),
            rollNumber = etRollNumber.text.toString().trim(),
            email = etEmail.text.toString().trim(),
            imagePath = capturedImagePath ?: "",
            registrationDate = currentTimestamp
        )

        CoroutineScope(Dispatchers.IO).launch {
            db.studentDao().insertStudent(student)
            runOnUiThread {
                Toast.makeText(
                    this@RegisterActivity,
                    "Student saved successfully!",
                    Toast.LENGTH_SHORT
                ).show()
                clearFields()
            }
        }
    }


    private fun clearFields() {
        etFirstName.text.clear()
        etLastName.text.clear()
        etRollNumber.text.clear()
        etEmail.text.clear()
        capturedImagePath = null
        imgPreview.setImageDrawable(null)
        previewView.visibility = View.VISIBLE
        imgPreview.visibility = View.GONE
    }

    private fun checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                android.Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        ) {
            startCamera()
        } else {
            requestPermissionLauncher.launch(android.Manifest.permission.CAMERA)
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
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture)
            } catch (exc: Exception) {
                Log.e("CameraX", "Use case binding failed", exc)
            }

        }, ContextCompat.getMainExecutor(this))
    }

    private fun takePhoto() {
        val imageCapture = imageCapture ?: return

        val photoFile = File(
            externalMediaDirs.first(),
            SimpleDateFormat(
                "yyyy-MM-dd-HH-mm-ss",
                Locale.US
            ).format(System.currentTimeMillis()) + ".jpg"
        )

        val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(this),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("CameraX", "Photo capture failed: ${exc.message}", exc)
                    Toast.makeText(applicationContext, "Capture failed", Toast.LENGTH_SHORT).show()
                }

                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    capturedImagePath = photoFile.absolutePath
                    previewView.visibility = View.GONE
                    imgPreview.visibility = View.VISIBLE
                    imgPreview.setImageURI(photoFile.toUri())
                    Toast.makeText(
                        applicationContext,
                        "Photo saved: ${photoFile.absolutePath}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}
