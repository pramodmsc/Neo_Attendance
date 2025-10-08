package com.nyxses.attendance.ui
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.nyxses.attendance.R
import com.nyxses.attendance.adapters.StudentAdapter
import com.nyxses.attendance.data.AppDatabase
import com.nyxses.attendance.data.StudentEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class StudentListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvNoData: TextView
    private lateinit var adapter: StudentAdapter
    private val db by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_student_list)

        recyclerView = findViewById(R.id.recyclerViewStudents)
        progressBar = findViewById(R.id.progressBar)
        tvNoData = findViewById(R.id.tvNoData)

        adapter = StudentAdapter(emptyList()) { student ->
            confirmDeleteStudent(student)
        }
        recyclerView.addItemDecoration(
            DividerItemDecoration(
                this,
                DividerItemDecoration.VERTICAL
            )
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        loadStudents()
    }

    private fun loadStudents() {
        progressBar.visibility = View.VISIBLE
        CoroutineScope(Dispatchers.IO).launch {
            val students = db.studentDao().getAllStudents()
            runOnUiThread {
                progressBar.visibility = View.GONE
                if (students.isEmpty()) {
                    tvNoData.visibility = View.VISIBLE
                    recyclerView.visibility = View.GONE
                } else {
                    tvNoData.visibility = View.GONE
                    recyclerView.visibility = View.VISIBLE
                    adapter.updateData(students)
                }
            }
        }
    }

    private fun confirmDeleteStudent(student: StudentEntity) {
        CoroutineScope(Dispatchers.IO).launch {
            db.studentDao().deleteStudentById(student.id)
            runOnUiThread {
                Toast.makeText(
                    this@StudentListActivity,
                    "Deleted ${student.firstName} ${student.lastName}",
                    Toast.LENGTH_SHORT
                ).show()
                loadStudents() // Refresh list
            }
        }
    }

}
