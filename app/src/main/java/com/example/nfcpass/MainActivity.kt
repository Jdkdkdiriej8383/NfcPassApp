package com.example.nfcpass

import android.app.AlertDialog
import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var nfcAdapter: NfcAdapter
    private val passes = mutableListOf<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        nfcAdapter = NfcAdapter.getDefaultAdapter(this) ?: run {
            Toast.makeText(this, "NFC не поддерживается", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        val listView = findViewById<ListView>(R.id.listView)
        val addButton = findViewById<Button>(R.id.addButton)

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, passes)
        listView.adapter = adapter

        addButton.setOnClickListener {
            showAddPassDialog()
        }

        if (!nfcAdapter.isEnabled) {
            Toast.makeText(this, "Включите NFC в настройках", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showAddPassDialog() {
        val options = arrayOf("Считать с карты", "Ввести вручную")

        AlertDialog.Builder(this)
            .setTitle("Как добавить пропуск?")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "Поднесите карту к телефону", Toast.LENGTH_SHORT).show()
                    1 -> addPassManually()
                }
            }
            .show()
    }

    private fun addPassManually() {
        val input = EditText(this)
        input.hint = "Пример: 1A2B3C4D"

        AlertDialog.Builder(this)
            .setTitle("Введите UID пропуска")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->
                val uid = input.text.toString().trim().uppercase(Locale.getDefault())
                if (uid.isNotEmpty() && uid.length >= 4) {
                    passes.add("Ручной ввод: $uid")
                    adapter.notifyDataSetChanged()
                } else {
                    Toast.makeText(this, "Некорректный UID", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val tag: Tag? = intent?.getParcelableExtra(NfcAdapter.EXTRA_TAG)
        val id = tag?.id
        val uid = id?.let { bytesToHex(it) }
        if (uid != null) {
            passes.add("Считано: $uid")
            adapter.notifyDataSetChanged()
            Toast.makeText(this, "Добавлено: $uid", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02X".format(it) }
    }
}
