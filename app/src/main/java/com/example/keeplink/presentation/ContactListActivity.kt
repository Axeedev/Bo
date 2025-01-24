package com.example.keeplink.presentation

import Screen.ContactsViewModel
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.keeplink.R
import com.example.keeplink.model.Contact
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ContactListActivity : AppCompatActivity() {

    private lateinit var addContactFAB: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var viewModel: ContactsViewModel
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

        val contacts = listOf<Contact>()
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val adapter = ContactsAdapter(contacts)
        initViewModel()
        recyclerView.adapter = adapter
        recyclerView.layoutManager = LinearLayoutManager(this)

        val dividerItemDecoration: DividerItemDecoration = DividerItemDecoration(recyclerView.context, 1)
        ContextCompat.getDrawable(this, R.drawable.divider)
            ?.let { dividerItemDecoration.setDrawable(it) }
        recyclerView.addItemDecoration(dividerItemDecoration)
        adapter.onContactItemLongClickListener = {
            val intent = EditContactActivity.newIntent(this)
            startActivity(intent)
        }
    }

    private fun initViews() {
        addContactFAB = findViewById(R.id.fab)
    }

    private fun initViewModel(){
        viewModel = ViewModelProvider(this)[ContactsViewModel::class.java]
    }

    private fun addListeners() {
        addContactFAB.setOnClickListener {
            val intent = AddContactActivity.newIntent(this)
            startActivity(intent)
        }
    }
    companion object {
        fun newIntent(context: Context, name : String) : Intent {
            return Intent(context, ContactListActivity::class.java)
        }
        fun newIntent(context: Context) : Intent {
            return Intent(context, ContactListActivity::class.java)
        }
    }

}