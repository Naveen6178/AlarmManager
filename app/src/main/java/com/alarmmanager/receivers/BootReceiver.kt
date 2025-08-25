package com.alarmmanager.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.alarmmanager.utils.AlarmScheduler
import com.alarmmanager.utils.SharedPrefHelper

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val sharedPref = SharedPrefHelper(context)
            val alarms = sharedPref.getAlarms()
            alarms.forEach { AlarmScheduler.schedule(context, it) }
        }
    }
}