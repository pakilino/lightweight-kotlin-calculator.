package com.editek.calculator

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class MainActivity : Activity() {
    private lateinit var expressionView: TextView
    private lateinit var answerView: TextView
    private val history = mutableListOf<String>()
    private var expression = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(245, 247, 251)
        window.navigationBarColor = Color.rgb(245, 247, 251)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        buildInterface()
        render()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(18))
            setBackgroundColor(Color.rgb(245, 247, 251))
        }

        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val heading = TextView(this).apply {
            text = "Calculator"
            textSize = 22f
            setTextColor(Color.rgb(25, 35, 55))
            typeface = Typeface.DEFAULT_BOLD
        }
        top.addView(heading, LinearLayout.LayoutParams(0, dp(52), 1f))
        val historyButton = TextView(this).apply {
            text = "HISTORY"
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(37, 99, 235))
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, dp(12), 0)
            setOnClickListener { showHistory() }
        }
        top.addView(historyButton, LinearLayout.LayoutParams(dp(84), dp(44)))
        root.addView(top)

        val display = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(dp(8), dp(12), dp(8), dp(22))
        }
        expressionView = TextView(this).apply {
            textSize = 27f
            gravity = Gravity.END
            setTextColor(Color.rgb(92, 103, 122))
            maxLines = 2
        }
        answerView = TextView(this).apply {
            textSize = 42f
            gravity = Gravity.END
            setTextColor(Color.rgb(20, 30, 48))
            typeface = Typeface.DEFAULT_BOLD
            maxLines = 1
        }
        display.addView(expressionView, LinearLayout.LayoutParams(-1, 0, 1f))
        display.addView(answerView, LinearLayout.LayoutParams(-1, dp(66)))
        root.addView(display, LinearLayout.LayoutParams(-1, 0, 1f))

        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
            useDefaultMargins = false
        }
        val keys = arrayOf(
            "AC", "DEL", "%", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "00", "0", ".", "="
        )
        keys.forEach { key ->
            val button = Button(this).apply {
                text = key
                textSize = if (key.length > 1) 16f else 22f
                isAllCaps = false
                minWidth = 0
                minimumWidth = 0
                minHeight = 0
                minimumHeight = 0
                setPadding(0, 0, 0, 0)
                setTextColor(
                    when (key) {
                        "AC", "DEL" -> Color.rgb(37, 99, 235)
                        "÷", "×", "−", "+" -> Color.rgb(37, 99, 235)
                        "=" -> Color.WHITE
                        else -> Color.rgb(31, 41, 55)
                    }
                )
                background = roundedBackground(
                    if (key == "=") Color.rgb(37, 99, 235)
                    else if (key in listOf("AC", "DEL", "%", "÷", "×", "−", "+")) Color.rgb(229, 237, 250)
                    else Color.WHITE
                )
                setOnClickListener { onKey(key) }
            }
            val params = GridLayout.LayoutParams().apply {
                width = 0
                height = 0
                columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                setMargins(dp(5), dp(5), dp(5), dp(5))
            }
            grid.addView(button, params)
        }
        root.addView(grid, LinearLayout.LayoutParams(-1, 0, 1.35f))
        setContentView(root)
    }

    private fun onKey(key: String) {
        when (key) {
            "AC" -> expression = ""
            "DEL" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
            "=" -> calculate()
            else -> {
                val value = when (key) {
                    "÷" -> "/"
                    "×" -> "*"
                    "−" -> "-"
                    else -> key
                }
                expression += value
            }
        }
        render()
    }

    private fun calculate() {
        if (expression.isBlank()) return
        try {
            val result = CalculatorParser(expression).parse()
            val formatted = formatNumber(result)
            history.add(0, "$expression = $formatted")
            expression = formatted
        } catch (_: Exception) {
            Toast.makeText(this, "Check the expression", Toast.LENGTH_SHORT).show()
        }
    }

    private fun render() {
        expressionView.text = expression.replace("*", "×").replace("/", "÷").replace("-", "−")
        answerView.text = if (expression.isEmpty()) "0" else expressionView.text
    }

    private fun showHistory() {
        if (history.isEmpty()) {
            Toast.makeText(this, "No calculations yet", Toast.LENGTH_SHORT).show()
            return
        }
        AlertDialog.Builder(this)
            .setTitle("Recent calculations")
            .setItems(history.take(30).toTypedArray()) { _, which ->
                expression = history[which].substringBefore(" = ")
                render()
            }
            .setNeutralButton("Clear history") { _, _ -> history.clear() }
            .setPositiveButton("Close", null)
            .show()
    }

    private fun formatNumber(value: Double): String {
        if (!value.isFinite()) throw IllegalArgumentException("Invalid result")
        val rounded = if (abs(value) < 1e-12) 0.0 else value
        return if (rounded == rounded.toLong().toDouble()) rounded.toLong().toString()
        else rounded.toString()
    }

    private fun roundedBackground(color: Int) =
        android.graphics.drawable.GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(18).toFloat()
        }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private class CalculatorParser(private val input: String) {
        private var position = 0

        fun parse(): Double {
            val result = expression()
            skipSpaces()
            if (position != input.length) error("Unexpected character")
            if (!result.isFinite()) error("Invalid result")
            return result
        }

        private fun expression(): Double {
            var value = term()
            while (true) {
                skipSpaces()
                value = when {
                    take('+') -> value + term()
                    take('-') -> value - term()
                    else -> return value
                }
            }
        }

        private fun term(): Double {
            var value = factor()
            while (true) {
                skipSpaces()
                value = when {
                    take('*') -> value * factor()
                    take('/') -> {
                        val divisor = factor()
                        if (divisor == 0.0) error("Division by zero")
                        value / divisor
                    }
                    else -> return value
                }
            }
        }

        private fun factor(): Double {
            skipSpaces()
            val sign = when {
                take('+') -> 1.0
                take('-') -> -1.0
                else -> 1.0
            }
            var value = sign * primary()
            while (true) {
                skipSpaces()
                if (take('%')) value /= 100.0 else return value
            }
        }

        private fun primary(): Double {
            skipSpaces()
            if (take('(')) {
                val value = expression()
                skipSpaces()
                if (!take(')')) error("Missing closing bracket")
                return value
            }
            val start = position
            var dots = 0
            while (position < input.length) {
                val c = input[position]
                if (c == '.') {
                    dots++
                    if (dots > 1) error("Invalid decimal")
                    position++
                } else if (c.isDigit()) {
                    position++
                } else break
            }
            if (start == position) error("Number expected")
            return input.substring(start, position).toDouble()
        }

        private fun take(char: Char): Boolean {
            if (position < input.length && input[position] == char) {
                position++
                return true
            }
            return false
        }

        private fun skipSpaces() {
            while (position < input.length && input[position].isWhitespace()) position++
        }
    }
}
