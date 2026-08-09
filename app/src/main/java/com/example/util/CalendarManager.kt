package com.example.util

import android.content.Context
import android.content.Intent
import android.provider.CalendarContract
import android.widget.Toast
import com.example.data.TaskEntity

object CalendarManager {

    /**
     * Launches the native Android Calendar App to insert a new event for the specified task.
     */
    fun insertCalendarEvent(context: Context, task: TaskEntity) {
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, "[AndyCoded] ${task.title}")
            putExtra(CalendarContract.Events.DESCRIPTION, "${task.description}\nCategory: ${task.category}\nStatus: ${task.status}")
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, task.targetDate - (2 * 3600_000L))
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, task.targetDate)
            putExtra(CalendarContract.Events.EVENT_LOCATION, "AndyCoded Workspace")
            putExtra(CalendarContract.Events.AVAILABILITY, CalendarContract.Events.AVAILABILITY_BUSY)
        }
        
        try {
            context.startActivity(intent)
            Toast.makeText(context, "Opening System Calendar to add '${task.title}'...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open System Calendar", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Launches system calendar app to view schedule.
     */
    fun openCalendarView(context: Context) {
        val builder = CalendarContract.CONTENT_URI.buildUpon().appendPath("time")
        builder.appendPath(System.currentTimeMillis().toString())
        val intent = Intent(Intent.ACTION_VIEW, builder.build())
        try {
            context.startActivity(intent)
            Toast.makeText(context, "Opening Calendar Agenda...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open System Calendar", Toast.LENGTH_SHORT).show()
        }
    }
}
