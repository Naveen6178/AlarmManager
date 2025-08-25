package com.alarmmanager.activities

import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.alarmmanager.R
import com.alarmmanager.adapters.AlarmAdapter
import com.alarmmanager.databinding.ActivityMainBinding
import com.alarmmanager.models.Alarm
import com.alarmmanager.utils.AlarmScheduler
import com.alarmmanager.utils.SharedPrefHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }

    private lateinit var alarmAdapter: AlarmAdapter
    private lateinit var sharedPref: SharedPrefHelper


    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted: Boolean ->
            if (!isGranted) {
                Toast.makeText(
                    this,
                    getString(R.string.notification_permission_required),
                    Toast.LENGTH_LONG
                ).show()
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        initCode()

    }

    private fun initCode() {
        sharedPref = SharedPrefHelper(this)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED
            ) {
                requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }

        alarmAdapter = AlarmAdapter(sharedPref.getAlarms())
        binding.rvAlarms.adapter = alarmAdapter

        alarmAdapter.onDeleteClick = { model ->

            showYesNoDialog {
                if (it) {
                    val list = sharedPref.getAlarms()
                    list.remove(model)

                    sharedPref.saveAlarmList(list)
                    alarmAdapter.updateList(sharedPref.getAlarms())
                }
            }

        }


        binding.fab.setOnClickListener {
            pickTimeAndSchedule()
        }
    }

    private fun pickTimeAndSchedule() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)


        TimePickerDialog(this, { _, h, m ->
            val alarm = Alarm(h, m)
            sharedPref.saveAlarm(alarm)
            alarmAdapter.updateList(sharedPref.getAlarms())
            AlarmScheduler.schedule(this, alarm)
        }, hour, minute, true).show()
    }


    private fun showYesNoDialog(onResult: (Boolean) -> Unit) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.delete_item))
            .setMessage(getString(R.string.are_you_sure_delete))
            .setPositiveButton(getString(R.string.yes)) { _, _ -> onResult(true) }
            .setNegativeButton(getString(R.string.no)) { _, _ -> onResult(false) }
            .show()
    }

}