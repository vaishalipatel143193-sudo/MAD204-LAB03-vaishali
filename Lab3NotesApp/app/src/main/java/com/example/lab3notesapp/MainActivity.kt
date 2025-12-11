package com.example.lab3notesapp

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: MyAdapter
    private lateinit var edtNote: EditText
    private lateinit var btnAdd: Button

    private var notesList = mutableListOf<String>()

    private val PREF_NAME = "notes_pref"
    private val KEY_NOTES = "notes_key"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        edtNote = findViewById(R.id.edtNote)
        btnAdd = findViewById(R.id.btnAdd)
        recyclerView = findViewById(R.id.recyclerView)

        loadNotes()

        adapter = MyAdapter(notesList) { position ->
            deleteNote(position)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        btnAdd.setOnClickListener {
            val note = edtNote.text.toString()

            if (note.isNotEmpty()) {
                notesList.add(note)
                adapter.notifyItemInserted(notesList.size - 1)
                edtNote.text.clear()
                Toast.makeText(this, "Note Added", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Long press → delete → Snackbar undo
    private fun deleteNote(position: Int) {
        val deletedNote = notesList[position]
        notesList.removeAt(position)
        adapter.notifyItemRemoved(position)

        val snackbar = Snackbar.make(recyclerView, "Note deleted", Snackbar.LENGTH_LONG)
        snackbar.setAction("UNDO") {
            notesList.add(position, deletedNote)
            adapter.notifyItemInserted(position)
        }
        snackbar.show()
    }

    // Save to SharedPreferences using Gson
    override fun onPause() {
        super.onPause()
        saveNotes()
    }

    private fun saveNotes() {
        val sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        val gson = Gson()
        val jsonString = gson.toJson(notesList)

        editor.putString(KEY_NOTES, jsonString)
        editor.apply()
    }

    // Load on startup
    private fun loadNotes() {
        val sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE)

        val jsonString = sharedPreferences.getString(KEY_NOTES, null)

        if (jsonString != null) {
            val gson = Gson()
            val type = object : TypeToken<MutableList<String>>() {}.type
            notesList = gson.fromJson(jsonString, type)
        }
    }
}