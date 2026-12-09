package com.example.myfirstroom

import android.os.Bundle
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

        binding.btnTambah.setOnClickListener {
            CoroutineScope(Dispatchers.IO).async {
                DB.noteDao().insert(
                    Note(
                        id = 0,
                        judul = binding.etJudul.text.toString(),
                        deskripsi = binding.etDeskripsi.text.toString(),
                        tanggal = tanggal
                    )
                )

                withContext(Dispatchers.Main) {
                    finish()
                }
            }
        }
    }
}