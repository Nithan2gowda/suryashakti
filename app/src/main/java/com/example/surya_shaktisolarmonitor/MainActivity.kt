
package com.example.surya_shaktisolarmonitor

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast

import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.room.Room

import com.example.surya_shaktisolarmonitor.database.EnergyDatabase
import com.example.surya_shaktisolarmonitor.model.EnergyData

import com.google.android.material.progressindicator.CircularProgressIndicator

import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var db: EnergyDatabase

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        // DATABASE
        db = Room.databaseBuilder(
            applicationContext,
            EnergyDatabase::class.java,
            "energy_db"
        ).build()

        // INPUTS
        val generated =
            findViewById<EditText>(R.id.etGenerated)

        val consumed =
            findViewById<EditText>(R.id.etConsumed)

        val weatherSpinner =
            findViewById<Spinner>(R.id.spWeather)

        val saveBtn =
            findViewById<Button>(R.id.btnSave)

        // OUTPUTS
        val suggestion =
            findViewById<TextView>(R.id.tvSuggestion)

        val savingsText =
            findViewById<TextView>(R.id.tvSavings)

        val gridText =
            findViewById<TextView>(R.id.tvGrid)

        val scoreText =
            findViewById<TextView>(R.id.tvScore)

        val batteryText =
            findViewById<TextView>(R.id.tvBattery)

        // PROGRESS BAR
        val progress =
            findViewById<CircularProgressIndicator>(
                R.id.circularProgress
            )

        // WEATHER OPTIONS
        val weatherOptions =
            arrayOf("Sunny", "Cloudy", "Rainy")

        weatherSpinner.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            weatherOptions
        )

        // SAVE BUTTON
        saveBtn.setOnClickListener {

            val gen =
                generated.text.toString()
                    .toFloatOrNull() ?: 0f

            val con =
                consumed.text.toString()
                    .toFloatOrNull() ?: 0f

            val weather =
                weatherSpinner.selectedItem.toString()

            // SAVE TO ROOM DATABASE
            val data = EnergyData(
                date = "Today",
                generated = gen,
                consumed = con,
                weather = weather
            )

            lifecycleScope.launch {

                db.energyDao().insert(data)
            }

            // AI SUGGESTION
            val message =
                getSuggestion(weather, gen)

            suggestion.text =
                "AI Suggestion: $message"

            // SAVINGS
            val savings =
                (gen - con) * 8

            savingsText.text =
                "Savings: ₹${String.format("%.2f", savings)}"

            // EXPORT TO GRID
            if (gen > con) {

                val export = gen - con

                gridText.text =
                    "Export to Grid: ${
                        String.format("%.2f", export)
                    } kWh"

            } else {

                gridText.text =
                    "Export to Grid: 0 kWh"
            }

            // ENERGY SCORE
            val score =
                if (con > 0) {
                    ((gen / con) * 100).toInt()
                } else {
                    0
                }

            // SCORE DISPLAY
            if (score > 100) {

                scoreText.text =
                    "Energy Independence Score: 100%+"

            } else {

                scoreText.text =
                    "Energy Independence Score: $score%"
            }

            // BATTERY STATUS
            val batteryLevel =
                score.coerceAtMost(100)

            batteryText.text =
                "Battery Status: $batteryLevel%"

            // CIRCULAR PROGRESS
            progress.progress =
                batteryLevel

            Toast.makeText(
                this,
                "Data Saved Successfully",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // AI SUGGESTION FUNCTION
    private fun getSuggestion(
        weather: String,
        generated: Float
    ): String {

        return when {

            weather == "Sunny"
                    && generated > 5 -> {

                "High Sun: Ideal time for heavy appliances."
            }

            weather == "Cloudy" -> {

                "Low solar generation expected."
            }

            weather == "Rainy" -> {

                "Battery saving mode recommended."
            }

            else -> {

                "Normal energy usage."
            }
        }
    }
}

