package com.example.keeplink.presentation.old_activities//package com.example.keeplink.presentation
//
//import Screen.ContactsViewModel
//import android.app.Application
//import android.content.Context
//import android.content.Intent
//import android.os.Bundle
//import android.util.Log
//import androidx.activity.enableEdgeToEdge
//import androidx.activity.viewModels
//import androidx.appcompat.app.AppCompatActivity
//import androidx.compose.runtime.getValue
//import androidx.core.content.ContextCompat
//import androidx.core.view.ViewCompat
//import androidx.core.view.WindowInsetsCompat
//import androidx.lifecycle.ViewModelProvider
//import androidx.recyclerview.widget.DividerItemDecoration
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.example.keeplink.R
//import com.google.android.material.floatingactionbutton.FloatingActionButton
//import dagger.hilt.android.AndroidEntryPoint
//
//@AndroidEntryPoint
//class ContactListActivity : AppCompatActivity() {
//
//    private lateinit var addContactFAB: FloatingActionButton
//    private lateinit var recyclerView: RecyclerView
//    private val viewModel: ContactsViewModel by viewModels()
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        Log.d("ContactListActivity", "super.onCreate() finished")
//
//        enableEdgeToEdge()
//        setContentView(R.layout.activity_contact_list)
//        initViews()
//        addListeners()
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
//
//        val data by viewModel.data
//        val contacts: List<dev.magus.database.model.Contact> = data
//        Log.d("ContactListActivity", "Loaded contacts: $contacts")
//
//        // Observe data from ViewModel
//        viewModel.data.observe(this) { contacts ->
//            Log.d("ContactListActivity", "Loaded contacts: $contacts")
//            setupRecyclerView(contacts)
//        }
//    }
//
//    fun setupRecyclerView(contacts: List<dev.magus.database.model.Contact>) {
//        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
//        val adapter = ContactsAdapter(contacts)
//        recyclerView.adapter = adapter
//        recyclerView.layoutManager = LinearLayoutManager(this)
//
//        val dividerItemDecoration: DividerItemDecoration = DividerItemDecoration(recyclerView.context, 1)
//        ContextCompat.getDrawable(this, R.drawable.divider)
//            ?.let { dividerItemDecoration.setDrawable(it) }
//        recyclerView.addItemDecoration(dividerItemDecoration)
//        adapter.onContactItemLongClickListener = {
//            val intent = EditContactActivity.newIntent(this)
//            startActivity(intent)
//        }
//    }
//
//    private fun initViews() {
//        addContactFAB = findViewById(R.id.fab)
//    }
//
//    private fun addListeners() {
//        addContactFAB.setOnClickListener {
//            val intent = AddContactActivity.newIntent(this)
//            startActivity(intent)
//        }
//    }
//    companion object {
//        fun newIntent(context: Context, name : String) : Intent {
//            return Intent(context, ContactListActivity::class.java)
//        }
//        fun newIntent(context: Context) : Intent {
//            return Intent(context, ContactListActivity::class.java)
//        }
//    }
//
//}