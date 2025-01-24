package com.example.keeplink.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.keeplink.R
import com.example.keeplink.model.Contact
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ContactListActivity : AppCompatActivity() {

    private lateinit var addContactFAB: FloatingActionButton
    private lateinit var recyclerView: RecyclerView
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
            Contact().apply {
                name = "Yuriy"
                surname = "Magus"
            },
            Contact().apply {
                name = "Nikita"
                surname = "Andryanov"
            },
            Contact().apply {
                name = "Алексей"
                surname = "Петров"
            },
            Contact().apply {
                name = "Мария"
                surname = "Сидорова"
            },
            Contact().apply {
                name = "Дмитрий"
                surname = "Иванов"
            },
            Contact().apply {
                name = "Елена"
                surname = "Кузнецова"
            },
            Contact().apply {
                name = "Сергей"
                surname = "Смирнов"
            },
            Contact().apply {
                name = "Анна"
                surname = "Федорова"
            },
            Contact().apply {
                name = "Игорь"
                surname = "Морозов"
            },
            Contact().apply {
                name = "Ольга"
                surname = "Николаева"
            },
            Contact().apply {
                name = "Виктор"
                surname = "Лебедев"
            },
            Contact().apply {
                name = "Татьяна"
                surname = "Зайцева"
            },
        )
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val adapter = ContactsAdapter(contacts)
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