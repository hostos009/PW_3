package com.example.pw_3

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Task1Activity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task1)

        val enum1 = findViewById<EditText>(R.id.etNumber1)
        val enum2 = findViewById<EditText>(R.id.etNumber2)
        val btn = findViewById<Button>(R.id.btnMultiply)
        val tv = findViewById<TextView>(R.id.tvResult)

        btn.setOnClickListener {
            val num1 = enum1.text.toString().toDoubleOrNull()
            val num2 = enum2.text.toString().toDoubleOrNull()

            if (num1 == null || num2 == null) {
                tv.text = "Введіть коректні числа"
            } else {
                val result = num1 * num2
                tv.text = "Результат: $result"
            }
        }
    }
}