package com.example.pw_3

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class Task2Activity : AppCompatActivity() {
    val words = listOf("андроїд", "програма", "екран", "кнопка", "змінна", "функція")
    val maxMistakes = 6
    var secretWord = ""
    var guessed = mutableSetOf<Char>()
    var mistakes = 0
// запуск при відкритті екрану
    override fun onCreate (savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    //підключення іксмлки
        setContentView(R.layout.activity_task2)
    // оголошуємо і ініціалізуємо змінні
        val tvWord = findViewById<TextView>(R.id.tvWord)
        val tvInfo = findViewById<TextView>(R.id.tvInfo)
        val etLetter = findViewById<EditText>(R.id.etLetter)
        val btnGuess = findViewById<Button>(R.id.btnGuess)
        val btnRestart = findViewById<Button>(R.id.btnRestart)
    //викликається функція запуску гри
        startGame(tvWord, tvInfo, btnGuess)
    // подія натискання на вгадування
        btnGuess.setOnClickListener {
            //перпеводимо в ловеркейс, очишуємо поле вводу,
            //повертаємо нічого, якщо на вході не було нічого
            val input = etLetter.text.toString().lowercase()
            etLetter.text.clear()
            if (input.isEmpty()) return@setOnClickListener
            // беремо першу літеру, перевіряємо її на минулі входження,
            // якщо була, повертаємо відображення повідомлення про це
            val letter = input[0]
            if (letter in guessed) {
                tvInfo.text = "Вже вводили! Помилки: $mistakes/$maxMistakes"
                return@setOnClickListener
            }
            // додаємо літеру у введені та перевіряємо на потрапляння в наше слово
            guessed.add(letter)
            if (letter !in secretWord) mistakes++

            // викликаємо функцію оновлення інтерфейсу
            updateUI(tvWord, tvInfo, btnGuess)
        }

    // подія рестарту, викликаємо функцію початку гри
        btnRestart.setOnClickListener {
            startGame(tvWord, tvInfo, btnGuess)
        }
    }

    //функція початку гри
    fun startGame (tvWord: TextView, tvInfo: TextView, btnGuess: Button) {
        // обираємо слово, скидаємо введені літери
        // та помилки, активуємо кнопку вгадування та викликаємо функцію оновлення екрану
        secretWord = words.random()
        guessed = mutableSetOf()
        mistakes = 0
        btnGuess.isEnabled = true
        updateUI(tvWord, tvInfo, btnGuess)
    }

    // функція оновлення екрану
    fun updateUI (tvWord: TextView, tvInfo: TextView, btnGuess: Button) {
        // проходимось по загаданому слову, якщо вгадали літеру,
        // показуємо її, якщо ні - показуємо нижнє підкреслення
        tvWord.text = secretWord.map {
            if (it in guessed) it
            else '_'
        }.joinToString(" ")

        when {
            // якщо всі літери вгадано, показуємо
            // повідомлення та блокуємо кнопку вгадування
            secretWord.all { it in guessed } -> {
                tvInfo.text = "Ви виграли"
                btnGuess.isEnabled = false
            }
            //якщо допустили 6 помилок, аналогічні дії до виграшу
            mistakes >= maxMistakes -> {
                tvInfo.text = "Програли, було - $secretWord"
                btnGuess.isEnabled = false
            }
            // показуємо помилки для гри
            else -> tvInfo.text = "Помилки: $mistakes/$maxMistakes"
        }
    }
}