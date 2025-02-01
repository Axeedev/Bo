package com.example.keeplink.presentation.old_activities//package com.example.keeplink.presentation
//
//import Screen.AddContactViewModel
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.widget.Button
//import androidx.activity.enableEdgeToEdge
//import androidx.activity.viewModels
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import com.example.keeplink.R
//import com.google.android.material.textfield.TextInputEditText
//import dagger.hilt.android.AndroidEntryPoint
//import dev.magus.database.model.Contact
//
//@AndroidEntryPoint
//class AddContactActivity : AppCompatActivity() {
//    private lateinit var buttonSave : Button
//    private lateinit var textInputEditTextName: TextInputEditText
//    private lateinit var textInputEditTextSurname: TextInputEditText
//    private lateinit var textInputEditTextPatronymic: TextInputEditText
//    private val viewModel: AddContactViewModel by viewModels()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_add_contact)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//        initViews()
//        initListeners()
//    }
//
//    private fun initViews(){
//        buttonSave = findViewById(R.id.buttonSave)
//        textInputEditTextName = findViewById(R.id.name_field)
//        textInputEditTextSurname = findViewById(R.id.surname_field)
//        textInputEditTextPatronymic = findViewById(R.id.patronymic_field)
//    }
//
//    private fun initListeners(){
//        buttonSave.setOnClickListener {
//            val intent = ContactListActivity.newIntent(this, "Name")
//            viewModel.name.value = textInputEditTextName.text?.toString() ?: ""
//            viewModel.surname.value = textInputEditTextSurname.text?.toString() ?: ""
//            viewModel.patronymic.value = textInputEditTextPatronymic.text?.toString() ?: ""
//            viewModel.insertContact()
//            startActivity(intent)
//        }
//
//
//    }
//
//    companion object {
//        fun newIntent(context: Context): Intent {
//            return Intent(context, AddContactActivity::class.java)
//        }
//    }
//}