package com.example.keeplink.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.keeplink.R
import com.example.keeplink.databinding.ActivityContactListBinding
import com.example.keeplink.model.Contact
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ContactListActivity : AppCompatActivity() {

    private lateinit var addContactFAB: FloatingActionButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_contact_list)
        initViews()
        addListeners()
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val contacts = listOf(
            Contact(
                name = "Yuriy",
                surname = "Magus"
            ),
            Contact(
                name = "Nikita",
                surname = "Andryanov"
            ),
        )

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        Log.d("ContactList", "Contacts: $contacts")
        recyclerView.adapter = ContactsAdapter(contacts)
        Log.d("RecyclerView", "Adapter set with item count: ${recyclerView.adapter?.itemCount}")
    }

    private fun initViews() {
        addContactFAB = findViewById(R.id.fab)
    }

    private fun addListeners() {
        addContactFAB.setOnClickListener {
            val intent = AddContactActivity.newIntent(this)
            startActivity(intent)
        }
    }
    companion object {
        fun newIntent(context: Context) : Intent {
            return Intent(context, ContactListActivity::class.java)
        }
    }

}