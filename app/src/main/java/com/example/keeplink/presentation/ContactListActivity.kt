package com.example.keeplink.presentation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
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
            Contact(
                name = "Yuriy",
                surname = "Magus"
            ),
            Contact(
                name = "Nikita",
                surname = "Andryanov"
            ),
            Contact(
                name = "Алексей",
                surname = "Петров"
            ),
            Contact(
                name = "Мария",
                surname = "Сидорова"
            ),
            Contact(
                name = "Дмитрий",
                surname = "Иванов"
            ),
            Contact(
                name = "Елена",
                surname = "Кузнецова"
            ),
            Contact(
                name = "Сергей",
                surname = "Смирнов"
            ),
            Contact(
                name = "Анна",
                surname = "Федорова"
            ),
            Contact(
                name = "Игорь",
                surname = "Морозов"
            ),
            Contact(
                name = "Ольга",
                surname = "Николаева"
            ),
            Contact(
                name = "Виктор",
                surname = "Лебедев"
            ),
            Contact(
                name = "Татьяна",
                surname = "Зайцева"
            ),
        )
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        val adapter = ContactsAdapter(contacts)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
        adapter.onContactItemLongClickListener = {
            val intent = AddContactActivity.newIntent(this)
            startActivity(intent)

        }

        val dividerItemDecoration: DividerItemDecoration = DividerItemDecoration(recyclerView.context, 1)
        ContextCompat.getDrawable(this, R.drawable.divider)
            ?.let { dividerItemDecoration.setDrawable(it) }
        recyclerView.addItemDecoration(dividerItemDecoration)
    }

    private fun initRecyclerView(contacts: List<Contact>){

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
        fun newIntent(context: Context, name : String) : Intent {
            return Intent(context, ContactListActivity::class.java)
        }
        fun newIntent(context: Context) : Intent {
            return Intent(context, ContactListActivity::class.java)
        }

    }

}