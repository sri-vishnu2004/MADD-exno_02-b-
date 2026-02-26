package com.example.exno_2b

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView
    private var firstValue = 0.0
    private var currentOperator = ""
    private var isNewOp = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        display = findViewById(R.id.display)

        val numberButtons = listOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9, R.id.btn_dot
        )

        for (id in numberButtons) {
            findViewById<Button>(id).setOnClickListener { onNumberClick((it as Button).text.toString()) }
        }

        val operatorButtons = mapOf(
            R.id.btn_add to "+",
            R.id.btn_sub to "-",
            R.id.btn_mul to "×",
            R.id.btn_div to "÷"
        )

        for ((id, op) in operatorButtons) {
            findViewById<Button>(id).setOnClickListener { onOperatorClick(op) }
        }

        findViewById<Button>(R.id.btn_equal).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btn_c).setOnClickListener { clear() }

        // Scientific functions
        findViewById<Button>(R.id.btn_sin).setOnClickListener { applyScientific { sin(Math.toRadians(it)) } }
        findViewById<Button>(R.id.btn_cos).setOnClickListener { applyScientific { cos(Math.toRadians(it)) } }
        findViewById<Button>(R.id.btn_tan).setOnClickListener { applyScientific { tan(Math.toRadians(it)) } }
        findViewById<Button>(R.id.btn_log).setOnClickListener { applyScientific { log10(it) } }
        findViewById<Button>(R.id.btn_sqrt).setOnClickListener { applyScientific { sqrt(it) } }
    }

    private fun onNumberClick(number: String) {
        if (isNewOp) {
            display.text = ""
            isNewOp = false
        }
        if (number == "." && display.text.contains(".")) return
        val currentText = if (display.text == "0") "" else display.text
        display.text = "$currentText$number"
    }

    private fun onOperatorClick(op: String) {
        firstValue = display.text.toString().toDoubleOrNull() ?: 0.0
        currentOperator = op
        isNewOp = true
    }

    private fun calculateResult() {
        val secondValue = display.text.toString().toDoubleOrNull() ?: 0.0
        val result = when (currentOperator) {
            "+" -> firstValue + secondValue
            "-" -> firstValue - secondValue
            "×" -> firstValue * secondValue
            "÷" -> if (secondValue != 0.0) firstValue / secondValue else Double.NaN
            else -> secondValue
        }
        display.text = formatResult(result)
        isNewOp = true
        currentOperator = ""
    }

    private fun applyScientific(operation: (Double) -> Double) {
        val value = display.text.toString().toDoubleOrNull() ?: 0.0
        val result = operation(value)
        display.text = formatResult(result)
        isNewOp = true
    }

    private fun clear() {
        display.text = "0"
        firstValue = 0.0
        currentOperator = ""
        isNewOp = true
    }

    private fun formatResult(result: Double): String {
        return if (result.isNaN()) "Error"
        else if (result == result.toLong().toDouble()) result.toLong().toString()
        else String.format("%.4f", result).trimEnd('0').trimEnd('.')
    }
}