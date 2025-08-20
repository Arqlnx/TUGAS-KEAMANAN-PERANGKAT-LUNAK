package com.example.simpleclock.ui.alarm

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.simpleclock.data.alarm.AlarmReceiver
import com.example.simpleclock.databinding.FragmentAlarmBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AlarmFragment : Fragment() {

    private var _binding: FragmentAlarmBinding? = null
    private val binding get() = _binding!!

    private lateinit var alarmManager: AlarmManager
    private lateinit var alarmPendingIntent: PendingIntent

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAlarmBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        alarmManager = requireContext().getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val intent = Intent(requireContext(), AlarmReceiver::class.java).apply {
            action = "com.example.simpleclock.ALARM"
        }

        alarmPendingIntent = PendingIntent.getBroadcast(
            requireContext(),
            1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        binding.timePicker.setIs24HourView(true)

        binding.btnSetAlarm.setOnClickListener { scheduleAlarm() }
        binding.btnCancelAlarm.setOnClickListener { cancelAlarm() }

        updateStatus(null)
    }

    private fun scheduleAlarm() {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                requireContext(), Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Toast.makeText(requireContext(), "Izinkan notifikasi agar alarm berbunyi.", Toast.LENGTH_LONG).show()
        }

        if (Build.VERSION.SDK_INT >= 31) {
            if (!alarmManager.canScheduleExactAlarms()) {
                Toast.makeText(requireContext(), "Aktifkan izin 'Schedule exact alarm' untuk akurasi.", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM))
                return
            }
        }

        val cal = Calendar.getInstance().apply {
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            set(Calendar.HOUR_OF_DAY, binding.timePicker.hour)
            set(Calendar.MINUTE, binding.timePicker.minute)
        }

        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1) // jadwalkan besok
        }

        val info = AlarmManager.AlarmClockInfo(cal.timeInMillis, contentIntent())
        alarmManager.setAlarmClock(info, alarmPendingIntent)

        updateStatus(cal.timeInMillis)
        Toast.makeText(requireContext(), "Alarm disetel.", Toast.LENGTH_SHORT).show()
    }

    private fun cancelAlarm() {
        alarmManager.cancel(alarmPendingIntent)
        updateStatus(null)
        Toast.makeText(requireContext(), "Alarm dibatalkan.", Toast.LENGTH_SHORT).show()
    }

    private fun contentIntent(): PendingIntent {
        val openIntent = requireContext().packageManager.getLaunchIntentForPackage(requireContext().packageName)
        return PendingIntent.getActivity(
            requireContext(),
            2000,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun updateStatus(nextTimeMillis: Long?) {
        if (nextTimeMillis == null) {
            binding.tvNextAlarm.text = "Tidak ada alarm terjadwal."
        } else {
            val fmt = SimpleDateFormat("EEE, dd MMM yyyy HH:mm", Locale.getDefault())
            binding.tvNextAlarm.text = "Alarm berikutnya: ${fmt.format(nextTimeMillis)}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
