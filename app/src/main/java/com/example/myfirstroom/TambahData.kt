package com.example.myfirstroom

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.example.myfirstroom.databinding.ActivityTambahDataBinding
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import nit2x.paba.conlistview.database.Note
import nit2x.paba.conlistview.database.NoteRoomDatabase
import nit2x.paba.conlistview.helper.DateHelper.getCurrentDate

class TambahData : AppCompatActivity() {
    private lateinit var binding: ActivityTambahDataBinding
    private lateinit var DB: NoteRoomDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTambahDataBinding.inflate(layoutInflater)
        setContentView(binding.root)

        DB = NoteRoomDatabase.getDatabase(this)
        val tanggal = getCurrentDate()

        // No. 47
        val iID = intent.getIntExtra("noteId", 0)
        val iAddEdit = intent.getIntExtra("addEdit", 0)

        // No. 48–49
        if (iAddEdit == 0) {
            binding.btnTambah.visibility = View.VISIBLE
            binding.btnUpdate.visibility = View.GONE
            binding.etJudul.isEnabled = true
        } else {
            binding.btnTambah.visibility = View.GONE
            binding.btnUpdate.visibility = View.VISIBLE
            binding.etJudul.isEnabled = false

            CoroutineScope(Dispatchers.IO).async {
                val noteItem = DB.noteDao().getNote(iID)

                withContext(Dispatchers.Main) {
                    binding.etJudul.setText(noteItem.judul)
                    binding.etDeskripsi.setText(noteItem.deskripsi)
                }
            }
        }

        binding.btnTambah.setOnClickListener {
            val note = Note(
                id = 0,
                judul = binding.etJudul.text.toString(),
                deskripsi = binding.etDeskripsi.text.toString(),
                tanggal = tanggal
            )

            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().insert(note)

                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }

        binding.btnUpdate.setOnClickListener {
            val judul = binding.etJudul.text.toString()
            val deskripsi = binding.etDeskripsi.text.toString()

            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().update(
                    isi_judul = judul,
                    isi_deskripsi = deskripsi,
                    isi_id = iID
                )

                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}