package com.example.keeplink.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.keeplink.R

class AddContactActivity : AppCompatActivity() {
    private lateinit var buttonSave : Button
    private lateinit var buttonChooseTag: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_contact)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initViews()
        initListeners()
    }

    private fun initViews(){
        buttonSave = findViewById(R.id.buttonSave)
        buttonChooseTag = findViewById(R.id.add_tag_button)
    }

    private fun initListeners(){
        buttonSave.setOnClickListener {
            val intent = ContactListActivity.newIntent(this, "Name")
            startActivity(intent)
        }
        buttonChooseTag.setOnClickListener {
            showCustomDialog()
        }
    }

    private fun showCustomDialog() {
        // Инициализация макета диалога
        val dialogView = layoutInflater.inflate(R.layout.dialog_choose_tag_layout, null)

        val checkboxClose = dialogView.findViewById<CheckBox>(R.id.checkbox_close)
        val checkboxClassmates = dialogView.findViewById<CheckBox>(R.id.checkbox_classmates)
        val newGroupText = dialogView.findViewById<TextView>(R.id.new_group_text)

        // Создание AlertDialog
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setCancelable(true)
            .setNegativeButton("Отмена", null)
            .setPositiveButton("OK") { _, _ ->
                // Обработка нажатия OK
                val isCloseChecked = checkboxClose.isChecked
                val isClassmatesChecked = checkboxClassmates.isChecked
                // Обработка выбора пользователя
            }
            .create()

        dialog.show()

        // Обработка нажатия на "Создать новую группу"
        newGroupText.setOnClickListener {
            // Логика для создания новой группы
        }
    }

    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, AddContactActivity::class.java)
        }
    }
}