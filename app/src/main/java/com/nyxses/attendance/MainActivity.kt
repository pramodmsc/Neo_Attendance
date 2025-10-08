package com.nyxses.attendance

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.nyxses.attendance.ui.AttendanceActivity
import com.nyxses.attendance.ui.RegisterActivity

class MainActivity : AppCompatActivity() {

    private lateinit var btnRegister: Button
    private lateinit var btnAttendance: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btnRegister = findViewById(R.id.btnRegister)
        btnAttendance = findViewById(R.id.btnAttendance)

        btnRegister.setOnClickListener {
            // Example navigation to RegisterActivity
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        btnAttendance.setOnClickListener {
            // Example navigation to AttendanceActivity
            startActivity(Intent(this, AttendanceActivity::class.java))
        }
    }
}
