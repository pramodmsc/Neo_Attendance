package com.nyxses.attendance.adapters

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nyxses.attendance.R
import com.nyxses.attendance.data.StudentEntity

class StudentAdapter(
    private var studentList: List<StudentEntity>,
    private val onDeleteClick: (StudentEntity) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    inner class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgStudent: ImageView = itemView.findViewById(R.id.imgStudent)
        val tvName: TextView = itemView.findViewById(R.id.tvName)
        val tvRollNumber: TextView = itemView.findViewById(R.id.tvRollNumber)
        val tvEmail: TextView = itemView.findViewById(R.id.tvEmail)
        val btnDelete: ImageView = itemView.findViewById(R.id.btnDelete)
        val tvDate: TextView = itemView.findViewById(R.id.tvRegistrationDate)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.student_item, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = studentList[position]
        holder.tvName.text = "${student.firstName} ${student.lastName}"
        holder.tvRollNumber.text = "Roll No: ${student.rollNumber}"
        holder.tvEmail.text = student.email
        holder.tvDate.text = formatDate(student.registrationDate)

        // Display image if exists
        if (student.imagePath.isNotEmpty()) {
            holder.imgStudent.setImageURI(Uri.parse(student.imagePath))
        } else {
            holder.imgStudent.setImageResource(R.drawable.ic_launcher_background)
        }

        // Handle delete button click
        holder.btnDelete.setOnClickListener {
            onDeleteClick(student)
        }
    }

    override fun getItemCount(): Int = studentList.size

    private fun formatDate(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }

    fun updateData(newList: List<StudentEntity>) {
        studentList = newList
        notifyDataSetChanged()
    }
}
