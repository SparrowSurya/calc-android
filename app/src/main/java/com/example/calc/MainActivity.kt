package com.example.calc

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.color.DynamicColors

class MainActivity : AppCompatActivity() {

    private lateinit var display: TextView
    private lateinit var expression: TextView
    private var currentInput = "0"
    private var firstOperand: Double? = null
    private var pendingOp: String? = null
    private var resetOnNextDigit = false
    private var limitToast: Toast? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        DynamicColors.applyToActivityIfAvailable(this)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        val topbar = findViewById<View>(R.id.topbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            topbar.setPadding(0, systemBars.top, 0, 0)
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            insets
        }

        display = findViewById<TextView>(R.id.display)
        expression = findViewById<TextView>(R.id.expr)
        setupCalculator()
    }

    private fun setupCalculator() {
        val digitButtons = listOf(
            R.id.button_0 to "0", R.id.button_1 to "1", R.id.button_2 to "2",
            R.id.button_3 to "3", R.id.button_4 to "4", R.id.button_5 to "5",
            R.id.button_6 to "6", R.id.button_7 to "7", R.id.button_8 to "8",
            R.id.button_9 to "9",
        )
        digitButtons.forEach { (id, digit) ->
            findViewById<Button>(id).setOnClickListener { onDigit(digit) }
        }

        val opButtons = listOf(
            R.id.button_plus to "+",
            R.id.button_minus to "-",
            R.id.button_mul to "*",
            R.id.button_div to "/",
        )
        opButtons.forEach { (id, op) ->
            findViewById<Button>(id).setOnClickListener { onOperator(op) }
        }

        findViewById<Button>(R.id.button_dot).setOnClickListener { onDot() }
        findViewById<Button>(R.id.button_mod).setOnClickListener { onPercent() }
        findViewById<Button>(R.id.button_eql).setOnClickListener { onEqual() }
        findViewById<Button>(R.id.button_ac).setOnClickListener { onClear() }
        findViewById<Button>(R.id.button_plus_minus).setOnClickListener { onPlusMinus() }
        findViewById<Button>(R.id.button_bksp).setOnClickListener { onBackspace() }
    }

    private fun onDigit(digit: String) {
        if (resetOnNextDigit && pendingOp == null) {
            expression.text = ""
        }
        if (!resetOnNextDigit && currentInput != "0" && currentInput.count { it.isDigit() } >= 15) {
            limitToast?.cancel()
            limitToast = Toast.makeText(this, "Maximum 15 digits allowed", Toast.LENGTH_SHORT)
            limitToast?.show()
            return
        }
        currentInput = if (resetOnNextDigit || currentInput == "0") {
            resetOnNextDigit = false
            digit
        } else {
            currentInput + digit
        }
        display.text = currentInput
    }

    private fun onOperator(op: String) {
        val value = currentInput.toDoubleOrNull() ?: return
        if (firstOperand != null && pendingOp != null && !resetOnNextDigit) {
            val result = compute(firstOperand!!, value, pendingOp!!) ?: return
            firstOperand = result
            currentInput = formatResult(result)
            display.text = currentInput
        } else {
            firstOperand = value
        }
        pendingOp = op
        resetOnNextDigit = true
        expression.text = "${formatResult(firstOperand!!)} $op"
    }

    private fun compute(a: Double, b: Double, op: String): Double? {
        return when (op) {
            "+" -> a+b
            "-" -> a-b
            "*" -> a*b
            "/" -> if (b == 0.0) {
                onClear("Error")
                null
            } else a/b
            else -> null

        }
    }

    private fun onEqual() {
        val left = firstOperand ?: return
        val op = pendingOp ?: return
        val right = currentInput.toDoubleOrNull() ?: return
        val result = compute(left, right, op) ?: return

        currentInput = formatResult(result)
        display.text = currentInput
        firstOperand = null
        pendingOp = null
        resetOnNextDigit = true
        expression.text = "${formatResult(left)} $op ${formatResult(right)}"
    }

    private fun onClear(text: String = "0") {
        currentInput = "0"
        firstOperand = null
        pendingOp = null
        resetOnNextDigit = true
        display.text = text
        expression.text = ""
    }

    private fun onDot() {
        if (resetOnNextDigit) {
            currentInput = "0."
            resetOnNextDigit = false
        } else if (!currentInput.contains(".")) {
            currentInput += "."
        }
        display.text = currentInput
    }

    private fun onBackspace() {
        if (resetOnNextDigit && pendingOp != null) {
            pendingOp = null
            firstOperand = null
            resetOnNextDigit = false
            expression.text = ""
            return
        }
        if (resetOnNextDigit && pendingOp == null) {
            resetOnNextDigit = false
            expression.text = ""
        }

        currentInput = if (currentInput.length > 1 && !(currentInput.length == 2 && currentInput.startsWith("-"))) {
            currentInput.dropLast(1)
        } else {
            "0"
        }
        display.text = currentInput
    }

    private fun onPlusMinus() {
        val value = currentInput.toDoubleOrNull() ?: return
        if (value != 0.0) {
            currentInput = formatResult(-value)
            display.text = currentInput
        }
    }

    private fun onPercent() {
        val value = currentInput.toDoubleOrNull() ?: return
        currentInput = formatResult(value / 100.0)
        display.text = currentInput
    }

    private fun formatResult(value: Double): String {
        if (value.isNaN() || value.isInfinite()) return "Error"
        return if (value % 1.0 == 0.0) {
            value.toLong().toString()
        } else {
            value.toBigDecimal().stripTrailingZeros().toPlainString()
        }
    }
}