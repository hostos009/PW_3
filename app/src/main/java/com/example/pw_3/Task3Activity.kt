package com.example.pw_3

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class Task3Activity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task3)

        //отримуємо елемени екрану за айді
        val btnLoadFile = findViewById<Button>(R.id.btnLoadFile)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        val tvWords = findViewById<TextView>(R.id.tvWords)

        // реєструємо очікування результату від іншого екрану
        val pickFile = registerForActivityResult(
            //контракт для отримання файду
            ActivityResultContracts.GetContent()) {
            // отримаємо адресу файлу або нулл
            uri: Uri? ->
            // виконуємо код якщо шлях не нулл
            uri?.let {
                // читаємо файл за адресою, відкриваємо потік читання файлу,
                // якщо потік відкрився, обгортаємо в буферний читач
                //якщо читач відкрився, читаємо текст
                // в іншому випадку повертаємо порожній рядок
                val text = contentResolver
                    .openInputStream(it)
                    ?.bufferedReader()
                    ?.readText() ?: ""
                //передаємо результа читання в функцію
                // підрахунку слів та елементи відображення
                countWords(text, tvResult, tvWords)
            }
        }
        //подія, при натисканні відкриваємо провідник тільки для текстових файлів
        btnLoadFile.setOnClickListener {
            pickFile.launch("text/*")
        }
    }

    // функція підрахунку слів
    fun countWords(text: String, tvResult: TextView, tvWords: TextView) {
        //прибираємо пробіли, розбиваємо тексти за допомогою
        // регулярного виразу та прибираємо порожні елементи рядка
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        // словник для входжень слів
        val wordCount = mutableMapOf<String, Int>()
        //проходимось по словах, переводимо в нижній регістер, прибираємо розділові знаки
        for (word in words) {
            val clean = word.lowercase().replace(Regex("[^а-яёїієa-z]"), "")
            // додаємо значення в словник
            if (clean.isNotBlank()) {
                wordCount[clean] = (wordCount[clean] ?: 0) + 1
            }
        }

        tvResult.text = "Всього слів: ${words.size} | Унікальних: ${wordCount.size}"

        val sb = StringBuilder()
        //сортуємо по кількості входжень
        wordCount.entries.sortedByDescending { it.value }.forEach {
            sb.appendLine("${it.key}: ${it.value}")
        }
        tvWords.text = sb.toString()
    }
}