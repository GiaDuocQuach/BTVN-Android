package com.example.bt2numberlist

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.sqrt

class MainActivity : AppCompatActivity() {

    private lateinit var editNumber: EditText
    private lateinit var radioGroup: RadioGroup
    private lateinit var listView: ListView
    private lateinit var textEmpty: TextView

    private lateinit var adapter: ArrayAdapter<String>
    private val numbers = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editNumber = findViewById(R.id.edit_number)
        radioGroup = findViewById(R.id.radio_group)
        listView = findViewById(R.id.list_numbers)
        textEmpty = findViewById(R.id.text_empty)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, numbers)
        listView.adapter = adapter

        radioGroup.check(R.id.rb_odd)

        editNumber.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateList()
            }
        })

        radioGroup.setOnCheckedChangeListener { _, _ ->
            updateList()
        }

        updateList()
    }

    private fun updateList() {
        val text = editNumber.text.toString().trim()
        val n = text.toIntOrNull()

        numbers.clear()

        if (n == null || n <= 0) {
            showNoResult()
            return
        }

        val checkedId = radioGroup.checkedRadioButtonId
        if (checkedId == -1) {
            showNoResult()
            return
        }

        for (i in 1 until n) {
            if (matchesType(i, checkedId)) {
                numbers.add(i.toString())
            }
        }

        if (numbers.isEmpty()) {
            showNoResult()
        } else {
            showList()
        }

        adapter.notifyDataSetChanged()
    }

    private fun showNoResult() {
        adapter.notifyDataSetChanged()
        listView.visibility = View.GONE
        textEmpty.visibility = View.VISIBLE
        textEmpty.text = getString(R.string.no_result)
    }

    private fun showList() {
        listView.visibility = View.VISIBLE
        textEmpty.visibility = View.GONE
    }

    private fun matchesType(value: Int, checkedId: Int): Boolean {
        return when (checkedId) {
            R.id.rb_odd -> value % 2 != 0
            R.id.rb_even -> value % 2 == 0
            R.id.rb_prime -> isPrime(value)
            R.id.rb_perfect -> isPerfect(value)
            R.id.rb_square -> isSquare(value)
            R.id.rb_fibo -> isFibonacci(value)
            else -> false
        }
    }

    private fun isPrime(n: Int): Boolean {
        if (n < 2) return false
        if (n == 2) return true
        if (n % 2 == 0) return false
        var i = 3
        while (i * i <= n) {
            if (n % i == 0) return false
            i += 2
        }
        return true
    }

    private fun isPerfect(n: Int): Boolean {
        if (n <= 1) return false
        var sum = 1
        var i = 2
        while (i * i <= n) {
            if (n % i == 0) {
                sum += i
                val other = n / i
                if (other != i) sum += other
            }
            i++
        }
        return sum == n
    }

    private fun isSquare(n: Int): Boolean {
        if (n < 0) return false
        val r = sqrt(n.toDouble()).toInt()
        return r * r == n
    }

    private fun isFibonacci(n: Int): Boolean {
        if (n < 0) return false
        // Điều kiện Fibonacci: 5n^2 ± 4 là số chính phương
        val t1 = 5L * n * n + 4
        val t2 = 5L * n * n - 4
        return isSquareLong(t1) || isSquareLong(t2)
    }

    private fun isSquareLong(x: Long): Boolean {
        if (x < 0) return false
        val r = kotlin.math.sqrt(x.toDouble()).toLong()
        return r * r == x || (r + 1) * (r + 1) == x
    }
}
