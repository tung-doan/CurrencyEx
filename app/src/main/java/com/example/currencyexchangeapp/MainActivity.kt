package com.example.currencyexchangeapp

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    // 1. Tỷ giá cố định (12 loại tiền)
    private val currencyRates = mapOf(
        "USD" to 1.0, "EUR" to 0.93, "JPY" to 148.87, "GBP" to 0.81,
        "AUD" to 1.57, "CAD" to 1.38, "CHF" to 0.91, "CNY" to 7.30,
        "INR" to 83.21, "VND" to 24410.0, "KRW" to 1345.0, "SGD" to 1.35
    )
    private val currencies = currencyRates.keys.toTypedArray()

    // Biến cờ để ngăn vòng lặp cập nhật
    private var isUpdating = false

    // Khai báo các View
    private lateinit var editTextAmountA: EditText
    private lateinit var editTextAmountB: EditText
    private lateinit var spinnerCurrencyA: Spinner
    private lateinit var spinnerCurrencyB: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ánh xạ View
        editTextAmountA = findViewById(R.id.editTextAmountA)
        editTextAmountB = findViewById(R.id.editTextAmountB)
        spinnerCurrencyA = findViewById(R.id.spinnerCurrencyA)
        spinnerCurrencyB = findViewById(R.id.spinnerCurrencyB)

        // Thiết lập Adapter cho Spinner
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, currencies)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCurrencyA.adapter = adapter
        spinnerCurrencyB.adapter = adapter

        // Thiết lập giá trị mặc định: USD ở A, VND ở B
        spinnerCurrencyA.setSelection(currencies.indexOf("USD"))
        spinnerCurrencyB.setSelection(currencies.indexOf("VND"))
        editTextAmountA.setText("1.0") // Thiết lập giá trị khởi tạo

        // 2. Thiết lập lắng nghe sự kiện
        setupSpinnersListener()
        setupEditTextWatchers()
    }

    // Hàm chuyển đổi chính
    private fun convert(amount: Double, fromCurrency: String, toCurrency: String): Double {
        val rateFrom = currencyRates[fromCurrency] ?: return 0.0
        val rateTo = currencyRates[toCurrency] ?: return 0.0
        return amount * (rateTo / rateFrom)
    }

    // Thiết lập TextWatcher cho cả hai EditText
    private fun setupEditTextWatchers() {
        // TextWatcher cho EditText A
        editTextAmountA.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isUpdating || s.isNullOrEmpty()) return

                isUpdating = true

                val amountA = s.toString().toDoubleOrNull() ?: 0.0
                val from = spinnerCurrencyA.selectedItem.toString()
                val to = spinnerCurrencyB.selectedItem.toString()

                val resultB = convert(amountA, from, to)
                editTextAmountB.setText(String.format("%.2f", resultB))

                isUpdating = false
            }
        })

        // TextWatcher cho EditText B
        editTextAmountB.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                if (isUpdating || s.isNullOrEmpty()) return

                isUpdating = true

                val amountB = s.toString().toDoubleOrNull() ?: 0.0
                val from = spinnerCurrencyB.selectedItem.toString()
                val to = spinnerCurrencyA.selectedItem.toString()

                val resultA = convert(amountB, from, to)

                // CHỈ HIỂN THỊ SỐ, XÓA BỎ KÝ HIỆU TIỀN TỆ
                editTextAmountA.setText(String.format("%.2f", resultA))

                isUpdating = false
            }
        })
    }

    // Thiết lập Listener cho Spinner
    private fun setupSpinnersListener() {
        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                if (isUpdating) return

                isUpdating = true

                // Lấy số tiền HIỆN TẠI ở EditTextA
                val currentText = editTextAmountA.text.toString()
                val currentAmount = currentText.toDoubleOrNull() ?: 0.0

                // cập nhật EditText B dựa trên EditText A
                val from = spinnerCurrencyA.selectedItem.toString()
                val to = spinnerCurrencyB.selectedItem.toString()

                val resultB = convert(currentAmount, from, to)

                // Chỉ hiển thị số
                editTextAmountB.setText(String.format("%.2f", resultB))

                editTextAmountA.setSelection(currentText.length)

                isUpdating = false
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerCurrencyA.onItemSelectedListener = listener
        spinnerCurrencyB.onItemSelectedListener = listener
    }
}