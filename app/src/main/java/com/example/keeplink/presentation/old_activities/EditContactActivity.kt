package com.example.keeplink.presentation.old_activities//package com.example.keeplink.presentation
//
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import com.example.keeplink.R
//
//class EditContactActivity : AppCompatActivity() {
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_edit_contact)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.edit_contact_layout)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//    }
//    companion object
//    {
//        fun newIntent(context: Context) : Intent{
//            return Intent(context, EditContactActivity::class.java)
//        }
//    }
//}