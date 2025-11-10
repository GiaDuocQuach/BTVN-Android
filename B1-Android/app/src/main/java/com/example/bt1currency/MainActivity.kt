package com.example.bt1currency

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var spinnerFrom: Spinner
    private lateinit var spinnerTo: Spinner
    private lateinit var editFrom: EditText
    private lateinit var editTo: EditText

    private var isUpdating = false

    private val currencies = arrayOf(
        "USD", "EUR", "VND", "JPY", "GBP",
        "AUD", "CAD", "CHF", "SGD", "KRW"
    )

    // Tỷ giá cố định so với USD
    private val rateToUSD = mapOf(
        "USD" to 1.0,
        "EUR" to 1.08,
        "VND" to 0.000040,
        "JPY" to 0.0066,
        "GBP" to 1.27,
        "AUD" to 0.66,
        "CAD" to 0.73,
        "CHF" to 1.10,
        "SGD" to 0.74,
        "KRW" to 0.00074
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        spinnerFrom = findViewById(R.id.spinner_from)
        spinnerTo = findViewById(R.id.spinner_to)
        editFrom = findViewById(R.id.edit_from)
        editTo = findViewById(R.id.edit_to)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            currencies
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFrom.adapter = adapter
        spinnerTo.adapter = adapter

        spinnerFrom.setSelection(0)
        spinnerTo.setSelection(2)

        spinnerFrom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                recalculate()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerTo.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: android.view.View?,
                position: Int,
                id: Long
            ) {
                recalculate()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        editFrom.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdating || !editFrom.hasFocus()) return
                convertFrom()
            }
        })

        editTo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                if (isUpdating || !editTo.hasFocus()) return
                convertTo()
            }
        })
    }

    private fun recalculate() {
        if (editFrom.hasFocus()) {
            convertFrom()
        } else if (editTo.hasFocus()) {
            convertTo()
        } else {
            convertFrom()
        }
    }

    private fun convertFrom() {
        val text = editFrom.text.toString()
        if (text.isBlank()) {
            isUpdating = true
            editTo.setText("")
            isUpdating = false
            return
        }

        val amount = text.toDoubleOrNull()
        if (amount == null) {
            isUpdating = true
            editTo.setText("")
            isUpdating = false
            return
        }

        val fromCurrency = spinnerFrom.selectedItem as String
        val toCurrency = spinnerTo.selectedItem as String
        val result = convert(amount, fromCurrency, toCurrency)

        isUpdating = true
        editTo.setText(if (result == 0.0) "" else String.format("%.4f", result))
        isUpdating = false
    }

    private fun convertTo() {
        val text = editTo.text.toString()
        if (text.isBlank()) {
            isUpdating = true
            editFrom.setText("")
            isUpdating = false
            return
        }

        val amount = text.toDoubleOrNull()
        if (amount == null) {
            isUpdating = true
            editFrom.setText("")
            isUpdating = false
            return
        }

        val fromCurrency = spinnerTo.selectedItem as String
        val toCurrency = spinnerFrom.selectedItem as String
        val result = convert(amount, fromCurrency, toCurrency)

        isUpdating = true
        editFrom.setText(if (result == 0.0) "" else String.format("%.4f", result))
        isUpdating = false
    }

    private fun convert(amount: Double, from: String, to: String): Double {
        val fromRate = rateToUSD[from] ?: return 0.0
        val toRate = rateToUSD[to] ?: return 0.0
        val inUsd = amount * fromRate
        return inUsd / toRate
    }
}
