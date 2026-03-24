package com.hello.sleeptracker

import android.os.Bundle
import android.os.SystemClock
import android.widget.Button
import android.widget.Chronometer
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs

class MainActivity : AppCompatActivity() {

    private lateinit var chronometer: Chronometer
    private lateinit var sleepStageText: TextView
    private lateinit var startBtn: Button
    private lateinit var stopBtn: Button
    private lateinit var resetBtn: Button
    private lateinit var avgSleepText: TextView
    private lateinit var goalSleepText: TextView
    private lateinit var settingsBtn: Button

    private var isRunning = false
    private var totalSleepTime: Long = 0
    private var sleepSessions: Int = 0
    private var goalSleepTime: Long = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("SleepData", MODE_PRIVATE)

        totalSleepTime = prefs.getLong("TOTAL_TIME", 0)
        sleepSessions = prefs.getInt("SESSION_COUNT", 0)
        goalSleepTime = prefs.getLong("GOAL_SLEEP_TIME", 0)

        chronometer = findViewById(R.id.chronometer)
        sleepStageText = findViewById(R.id.sleepStageText)
        startBtn = findViewById(R.id.startBtn)
        stopBtn = findViewById(R.id.stopBtn)
        resetBtn = findViewById(R.id.resetBtn)
        avgSleepText = findViewById(R.id.avgSleepText)
        goalSleepText = findViewById(R.id.goalSleepText)
        settingsBtn = findViewById(R.id.settingsBtn)

        updateGoalText()

        startBtn.setOnClickListener {

            if (!isRunning) {
                chronometer.base = SystemClock.elapsedRealtime()
                chronometer.start()
                isRunning = true
            }

        }

        stopBtn.setOnClickListener {

            if (isRunning) {

                chronometer.stop()
                isRunning = false

                val elapsedMillis = SystemClock.elapsedRealtime() - chronometer.base

                // Update total sleep
                totalSleepTime += elapsedMillis
                sleepSessions++

                val editor = prefs.edit()
                editor.putLong("TOTAL_TIME", totalSleepTime)
                editor.putInt("SESSION_COUNT", sleepSessions)
                editor.apply()

                // Average sleep calculation
                val avg = totalSleepTime / sleepSessions
                val avgSeconds = avg / 1000
                val avgMinutes = avgSeconds / 60
                val avgRemainSeconds = avgSeconds % 60

                avgSleepText.text = "Avg Sleep: ${avgMinutes}m ${avgRemainSeconds}s"

                // Goal comparison
                // Goal comparison
                if (goalSleepTime > 0) {

                    val difference = goalSleepTime - elapsedMillis
                    val diffSeconds = abs(difference) / 1000
                    val diffMinutes = diffSeconds / 60
                    val remainSeconds = diffSeconds % 60

                    if (difference > 0) {

                        sleepStageText.text =
                            "You slept ${diffMinutes}m ${remainSeconds}s less than goal 😴"

                    } else if (difference < 0) {

                        sleepStageText.text =
                            "You exceeded goal by ${diffMinutes}m ${remainSeconds}s 💤"

                    } else {

                        sleepStageText.text = "Goal achieved exactly! 🎉"

                    }

                } else {

                    sleepStageText.text = "No sleep goal set"

                }

            }

        }

        resetBtn.setOnClickListener {

            chronometer.base = SystemClock.elapsedRealtime()
            sleepStageText.text = "Sleep Stage: Awake"
            isRunning = false

        }

        chronometer.setOnChronometerTickListener {

            val elapsedMillis = SystemClock.elapsedRealtime() - chronometer.base
            val seconds = elapsedMillis / 1000

            if (seconds < 10) {
                sleepStageText.text = "Sleep Stage: 😴 Light Sleep"
            } else {
                sleepStageText.text = "Sleep Stage: 💤 Deep Sleep"
            }

        }

        settingsBtn.setOnClickListener {

            val timePicker = android.app.TimePickerDialog(
                this,
                { _, hourOfDay, minute ->

                    goalSleepTime = (hourOfDay * 3600000L) + (minute * 60000L)

                    val editor = prefs.edit()
                    editor.putLong("GOAL_SLEEP_TIME", goalSleepTime)
                    editor.apply()

                    updateGoalText()

                },
                0,
                0,
                true
            )

            timePicker.show()
        }

    }

    private fun updateGoalText() {

        if (goalSleepTime > 0) {

            val totalSeconds = goalSleepTime / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60

            goalSleepText.text = "Goal Sleep: ${minutes}m ${seconds}s"

        } else {

            goalSleepText.text = "Goal Sleep: Not Set"

        }

    }

}