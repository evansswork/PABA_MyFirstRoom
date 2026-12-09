package com.example.myfirstroom

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doOnTextChanged
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myfirstroom.databinding.ActivityMainBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import nit2x.paba.conlistview.database.Note
import nit2x.paba.conlistview.database.NoteRoomDatabase

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var DB: NoteRoomDatabase
    private lateinit var adapterN: adapterNote
    private var arNote: MutableList<Note> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DB = NoteRoomDatabase.getDatabase(this)

        adapterN = adapterNote(arNote)
        binding.rvNotes.layoutManager = LinearLayoutManager(this)
        binding.rvNotes.adapter = adapterN

        adapterN.setOnItemClickCallBack(
            object : adapterNote.OnItemClickCallback {
                override fun delData(note: Note) {
                    CoroutineScope(Dispatchers.IO).async {
                        DB.noteDao().delete(note)
                        val daftarNote = DB.noteDao().selectAll()
                        Log.d("data ROOM", daftarNote.toString())

                        withContext(Dispatchers.Main) {
                            arNote = daftarNote
                            filterNotes(binding.etSearch.text)
                        }
                    }
                }
            }
        )

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(this, TambahData::class.java))
        }

        binding.etSearch.doOnTextChanged { text, _, _, _ ->
            filterNotes(text)
        }
    }

    override fun onStart() {
        super.onStart()

        CoroutineScope(Dispatchers.Main).async {
            arNote = DB.noteDao().selectAll()
            Log.d("data ROOM", arNote.toString())
            filterNotes(binding.etSearch.text)
        }
    }

    private fun filterNotes(text: CharSequence?) {
        val filter = text?.toString().orEmpty().trim()
        val hasilFilter = if (filter.isEmpty()) {
            arNote
        } else {
            arNote.filter { item ->
                item.judul.orEmpty().contains(filter, ignoreCase = true) ||
                        item.deskripsi.orEmpty().contains(filter, ignoreCase = true)
            }
        }

        adapterN.isiData(hasilFilter)
    }
}