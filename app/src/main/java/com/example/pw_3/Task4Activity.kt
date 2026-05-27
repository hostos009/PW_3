package com.example.pw_3

import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.documentfile.provider.DocumentFile
import java.security.MessageDigest


class Task4Activity : AppCompatActivity() {
    //змінна словник для зберігання дублікатів файлів з однаковим кешем
    var duplics = mutableMapOf<String, MutableList<Uri>>()
    //збереження Uri потрібної папки
    var selectedFolder: Uri? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_task4)
        //змінні елементів екрану
        val btnSelectFolder = findViewById<Button>(R.id.btnSelectFolder)
        val btnDelete = findViewById<Button>(R.id.btnDelete)
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val tvResult = findViewById<TextView>(R.id.tvResult)
        //реєструємо вибір папки та отримуємо Uri папки після вибору
        val pickFolder = registerForActivityResult(
            ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
            uri?.let {
                selectedFolder = it
                // даємо дозвіл на читання і запис в папку
                contentResolver.takePersistableUriPermission(
                    it, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                            android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
                //шукаєм одублікати в папці
                findDuplicates(it, tvStatus, tvResult, btnDelete)
            }
        }

        //подія відкриття провідника для вибору папки
        btnSelectFolder.setOnClickListener {
            pickFolder.launch(null)
        }

        //подія видалення дубліканів
        btnDelete.setOnClickListener {
            deleteDuplicates(tvStatus, tvResult, btnDelete)
        }
    }

    //рахуємо хеш файлу
    fun getFileHash(uri: Uri): String {
        //читаємо всі байти, створюємо генератор,
        // рахуємо хеш з байтів і перетворюємо хкеш байти в рядок
        val bytes = contentResolver.openInputStream(uri)?.readBytes() ?: return ""
        val md = MessageDigest.getInstance("MD5")
        val hash = md.digest(bytes)
        return hash.joinToString("") { "%02x".format(it) }
    }

    // шукаємо дублікати в папці
    fun findDuplicates(folderUri: Uri, tvStatus: TextView, tvResult: TextView, btnDelete: Button) {
        //отримуємо об'єкт папки та отримуємо список всіх файлів у папці
        val folder = DocumentFile.fromTreeUri(this, folderUri) ?: return
        val files = folder.listFiles()

        // групуємо файли по хешу
        val hashMap = mutableMapOf<String, MutableList<Uri>>()
        for (file in files) {
            //пропуск папок
            if (file.isFile) {
                //рахуємо хеш файлу
                val hash = getFileHash(file.uri)
                if (hash.isNotBlank()) {
                    //якщо хеш є, додаємо Uri в список
                    // якщо нема, створюємо новий список
                    hashMap.getOrPut(hash) { mutableListOf() }.add(file.uri)
                }
            }
        }

        // залишаємо тільки групи з дублікатами
        duplics = hashMap.filter { it.value.size > 1 }.toMutableMap() as MutableMap<String, MutableList<Uri>>

        if (duplics.isEmpty()) {
            tvStatus.text = "Дублікатів не знайдено"
            tvResult.text = ""
            btnDelete.isEnabled = false
            return
        }

        // виводимо знайдені дублікати
        val sb = StringBuilder()
        var count = 0
        duplics.values.forEach { uris ->
            sb.appendLine("Група дублікатів:")
            uris.forEach { uri ->
                // отримуємо ім'я файлу або частину uri якщо ім'я недоступне
                val name = DocumentFile.fromSingleUri(this, uri)?.name ?: uri.lastPathSegment
                sb.appendLine("  - $name")
                count++
            }
            sb.appendLine()
        }
        //виводимо кількість дублікатів
        tvStatus.text = "Знайдено дублікатів: $count файлів у ${duplics.size} групах"
        tvResult.text = sb.toString()
        btnDelete.isEnabled = true
    }

    // видаляємо дублікати, залишаємо перший файл кожної групи
    fun deleteDuplicates(tvStatus: TextView, tvResult: TextView, btnDelete: Button) {
        var deleted = 0
        duplics.values.forEach { uris ->
            // пропускаємо перший файл, видаляємо решту
            uris.drop(1).forEach { uri ->
                val file = DocumentFile.fromSingleUri(this, uri)
                if (file?.delete() == true) deleted++
            }
        }

        tvStatus.text = "Видалено $deleted файлів"
        tvResult.text = ""
        btnDelete.isEnabled = false
        //очистка списку
        duplics.clear()
    }
}