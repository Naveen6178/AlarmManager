package com.alarmmanager.utils

import android.content.Context
import com.alarmmanager.models.Alarm
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import androidx.core.content.edit

class SharedPrefHelper(context: Context) {
    private val prefs =
        context.getSharedPreferences(AppConstants.PREFERENCE_NAME, Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveAlarm(alarm: Alarm) {
        val list = getAlarms()
        list.add(alarm)
        prefs.edit { putString(AppConstants.ALARM_LIST, gson.toJson(list)) }
    }

    fun saveAlarmList(list: MutableList<Alarm>) {
        prefs.edit { putString(AppConstants.ALARM_LIST, gson.toJson(list)) }
    }

    fun getAlarms(): MutableList<Alarm> {
        val json = prefs.getString(AppConstants.ALARM_LIST, null)
        return if (json != null) {
            val type = object : TypeToken<MutableList<Alarm>>() {}.type
            gson.fromJson(json, type)
        } else mutableListOf()
    }
}