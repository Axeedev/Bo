package com.example.keeplink.presentation

import Screen.AddContactViewModel
import Screen.ContactsViewModel
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.get
import com.example.keeplink.R
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.magus.database.model.Contact

class AddContactActivity : AppCompatActivity() {
    private lateinit var buttonSave : Button
    private lateinit var textInputEditTextName: TextInputEditText
    private lateinit var textInputEditTextLastname: TextInputEditText
    private lateinit var viewModel: AddContactViewModel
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
        textInputEditTextName = findViewById(R.id.name_field)
        textInputEditTextLastname = findViewById(R.id.lastname_field)
    }
    private fun initListeners(){
        buttonSave.setOnClickListener {
            val intent= ContactListActivity.newIntent(this, "Name")
            val nameField = textInputEditTextName.text?.toString()
            val lastnameField = textInputEditTextLastname.text?.toString()
            viewModel.insertContact(Contact().apply {
                this.name = nameField
                this.surname = lastnameField
            })
            startActivity(intent)
        }


    }
    private fun initViewModel(){
        viewModel = ViewModelProvider(this)[AddContactViewModel::class.java]

    }
    companion object {
        fun newIntent(context: Context): Intent {
            return Intent(context, AddContactActivity::class.java)
        }
    }
}