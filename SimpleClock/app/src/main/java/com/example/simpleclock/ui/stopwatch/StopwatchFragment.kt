package com.example.simpleclock.ui.stopwatch

import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.simpleclock.databinding.FragmentStopwatchBinding

class StopwatchFragment : Fragment() {

    private var _binding: FragmentStopwatchBinding? = null
    private val binding get() = _binding!!

    private var running = false
    private var pauseOffset = 0L
    private val laps = mutableListOf<String>()
    private var lapCount = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentStopwatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        resetChronometer()

        binding.btnStartPause.setOnClickListener {
            if (running) pause() else start()
        }
        binding.btnReset.setOnClickListener { reset() }
        binding.btnLap.setOnClickListener { addLap() }
    }

    private fun start() {
        if (!running) {
            binding.chronometer.base = SystemClock.elapsedRealtime() - pauseOffset
            binding.chronometer.start()
            running = true
            binding.btnStartPause.text = "Jeda"
        }
    }

    private fun pause() {
        if (running) {
            binding.chronometer.stop()
            pauseOffset = SystemClock.elapsedRealtime() - binding.chronometer.base
            running = false
            binding.btnStartPause.text = "Mulai"
        }
    }

    private fun reset() {
        pause()
        pauseOffset = 0L
        resetChronometer()
        laps.clear()
        lapCount = 0
        binding.tvLaps.text = ""
    }

    private fun addLap() {
        val now = SystemClock.elapsedRealtime() - binding.chronometer.base
        val minutes = (now / 1000) / 60
        val seconds = (now / 1000) % 60
        val millis = now % 1000 / 10
        lapCount += 1
        val lap = String.format("#%02d   %02d:%02d.%02d", lapCount, minutes, seconds, millis)
        laps.add(lap)
        binding.tvLaps.text = laps.joinToString(separator = "\n")
    }

    private fun resetChronometer() {
        binding.chronometer.base = SystemClock.elapsedRealtime()
        binding.btnStartPause.text = "Mulai"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
