package com.example.keeplink.presentation.old_activities//package com.example.keeplink.presentation
//
//import android.content.Context
//import android.util.Log
//import android.view.LayoutInflater
//import android.view.ViewGroup
//import android.widget.AdapterView.OnItemLongClickListener
//import android.widget.Filter
//import android.widget.Filterable
//import android.widget.ImageButton
//import androidx.recyclerview.widget.RecyclerView
//import com.example.keeplink.R
//import com.example.keeplink.databinding.ItemContactBinding
//import dev.magus.database.model.Contact
//
//class ContactsAdapter(
//    private val contacts: List<Contact>
//) : RecyclerView.Adapter<ContactsAdapter.ContactViewHolder>() {
//
//    private lateinit var context: Context
//    private var filteredList = contacts.toMutableList()
//    var onContactItemLongClickListener: ((Contact) -> Unit)? = null
//
//    class ContactViewHolder(private var binding: ItemContactBinding) :
//        RecyclerView.ViewHolder(binding.root) {
//        fun bind(contact: Contact) {
//            binding.contactName.text =
//                "${contact.name} ${contact.surname ?: ""} ${contact.patronymic ?: ""}"
//            var letterText = contact.name
//            if (letterText != null) {
//                letterText = letterText.first().toString()
//            } else {
//                letterText = "A"
//            }
//            binding.firstLetter.text = letterText
//        }
//    }
//
//    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ContactViewHolder {
//        Log.d("RecyclerViewHolder", "onCreateViewHolder called")
//        context = parent.context
//        val binding = ItemContactBinding.inflate(
//            LayoutInflater.from(parent.context), parent, false
//        )
//        return ContactViewHolder(binding)
//    }
//
//    override fun onBindViewHolder(holder: ContactViewHolder, position: Int) {
//        val contact = contacts[position]
//        holder.itemView.findViewById<ImageButton>(R.id.editButton).setOnClickListener {
//            onContactItemLongClickListener?.invoke(contact)
//        }
//        Log.d(
//            "onBindViewHolder",
//            "onBindViewHolder for position $position with name: ${contact.name}"
//        )
//        holder.bind(contact)
//    }
//
//    override fun getItemCount(): Int = contacts.size
//
//}