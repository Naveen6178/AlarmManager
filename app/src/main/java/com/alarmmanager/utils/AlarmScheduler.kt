package com.alarmmanager.utils

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.alarmmanager.models.Alarm
import java.util.Calendar
import java.util.concurrent.TimeUnit

object AlarmScheduler {
    fun schedule(context: Context, alarm: Alarm) {
        val now = Calendar.getInstance()
        val alarmTime = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, alarm.hour)
            set(Calendar.MINUTE, alarm.minute)
            set(Calendar.SECOND, 0)
        }

        if (alarmTime.before(now)) alarmTime.add(Calendar.DAY_OF_MONTH, 1)

        val delay = alarmTime.timeInMillis - now.timeInMillis

        val data = Data.Builder()
            .putInt("hour", alarm.hour)
            .putInt("minute", alarm.minute)
            .build()

        val workRequest = OneTimeWorkRequestBuilder<AlarmWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(data)
            .build()

        WorkManager.getInstance(context).enqueue(workRequest)
    }
}
