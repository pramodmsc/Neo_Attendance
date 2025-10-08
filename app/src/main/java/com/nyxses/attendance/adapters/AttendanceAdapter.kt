package com.nyxses.attendance.adapters

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nyxses.attendance.R
import com.nyxses.attendance.data.AttendanceEntity

class AttendanceAdapter(private val list: List<AttendanceEntity>) :
    RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    class AttendanceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imageView: ImageView = itemView.findViewById(R.id.attendanceImage)
        val dateView: TextView = itemView.findViewById(R.id.dateText)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance, parent, false)
        return AttendanceViewHolder(view)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        val attendance = list[position]
        holder.dateView.text = attendance.date
        holder.imageView.setImageBitmap(BitmapFactory.decodeFile(attendance.imagePath))
    }
}
