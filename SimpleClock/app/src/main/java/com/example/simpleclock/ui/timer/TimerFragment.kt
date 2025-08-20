package com.example.simpleclock.ui.timer

import android.os.Bundle
import android.os.CountDownTimer
import android.text.InputFilter
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.simpleclock.databinding.FragmentTimerBinding

class TimerFragment : Fragment() {

    private var _binding: FragmentTimerBinding? = null
    private val binding get() = _binding!!

    private var timer: CountDownTimer? = null
    private var remainingMillis: Long = 0L
    private var running = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.etMinutes.inputType = InputType.TYPE_CLASS_NUMBER
        binding.etSeconds.inputType = InputType.TYPE_CLASS_NUMBER
        binding.etMinutes.filters = arrayOf(InputFilter.LengthFilter(3))
        binding.etSeconds.filters = arrayOf(InputFilter.LengthFilter(2))

        binding.btnStartPause.setOnClickListener {
            if (running) pauseTimer() else startTimer()
        }
        binding.btnReset.setOnClickListener { resetTimer() }

        updateDisplay(0L)
    }

    private fun startTimer() {
        if (remainingMillis <= 0L) {
            val min = binding.etMinutes.text.toString().toIntOrNull() ?: 0
            val sec = binding.etSeconds.text.toString().toIntOrNull() ?: 0
            val total = (min * 60L + sec) * 1000L
            if (total <= 0L) {
                Toast.makeText(requireContext(), "Masukkan durasi timer.", Toast.LENGTH_SHORT).show()
                return
            }
            remainingMillis = total
        }

        timer?.cancel()
        timer = object : CountDownTimer(remainingMillis, 100L) {
            override fun onTick(millisUntilFinished: Long) {
                remainingMillis = millisUntilFinished
                updateDisplay(remainingMillis)
            }

            override fun onFinish() {
                remainingMillis = 0L
                running = false
                updateDisplay(0L)
                Toast.makeText(requireContext(), "Timer selesai!", Toast.LENGTH_SHORT).show()
            }
        }.start()

        running = true
        binding.btnStartPause.text = "Jeda"
        binding.etMinutes.isEnabled = false
        binding.etSeconds.isEnabled = false
    }

    private fun pauseTimer() {
        timer?.cancel()
        running = false
        binding.btnStartPause.text = "Mulai"
    }

    private fun resetTimer() {
        timer?.cancel()
        running = false
        remainingMillis = 0L
        binding.btnStartPause.text = "Mulai"
        binding.etMinutes.isEnabled = true
        binding.etSeconds.isEnabled = true
        binding.etMinutes.text?.clear()
        binding.etSeconds.text?.clear()
        updateDisplay(0L)
    }

    private fun updateDisplay(ms: Long) {
        val totalSeconds = (ms + 500) / 1000 // rounding
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        binding.tvTime.text = String.format("%02d:%02d", minutes, seconds)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        timer?.cancel()
        _binding = null
    }
}
