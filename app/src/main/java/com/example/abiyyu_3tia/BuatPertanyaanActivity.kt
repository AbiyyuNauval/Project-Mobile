package com.example.abiyyu_3tia

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.abiyyu_3tia.Draf.DrafActivity
import com.example.abiyyu_3tia.data.AppDatabase
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.entity.DrafEntity
import com.example.abiyyu_3tia.databinding.ActivityBuatPertanyaanBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class BuatPertanyaanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityBuatPertanyaanBinding
    private lateinit var db: AppDatabase
    private var isEdit = false
    private var drafId = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityBuatPertanyaanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, 0, systemBars.right, maxOf(systemBars.bottom, ime.bottom))
            binding.appBar.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val editId = intent.getLongExtra("id", -1L)
        isEdit = editId != -1L
        drafId = intent.getIntExtra("drafId", -1)
        db = AppDatabase.getInstance(this)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = if (isEdit) "Edit Pertanyaan" else "Buat Pertanyaan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_close_white)
        }

        if (isEdit) {
            isiFormLama()
            binding.btnSubmit.text = "Simpan Perubahan"
        } else if (drafId != -1) {
            isiFormLama()
        }

        binding.btnSubmit.setOnClickListener {
            val chipId = binding.chipGroupSubject.checkedChipId
            val judul = binding.edtTitle.text.toString().trim()
            val isi = binding.edtBody.text.toString().trim()

            if (chipId == View.NO_ID) {
                Toast.makeText(this, "Pilih mata pelajaran dulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (judul.isBlank() || isi.isBlank()) {
                Toast.makeText(this, "Isi semua kolom!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (judul.length < 10) {
                Toast.makeText(this, "Judul minimal 10 karakter!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val mapel = findViewById<Chip>(chipId).text.toString()
            val jenjang = findViewById<MaterialButton>(binding.toggleLevel.checkedButtonId).text.toString()
            val body = mapOf(
                "mapel" to mapel,
                "jenjang" to jenjang,
                "judul" to judul,
                "isi" to isi
            )

            binding.btnSubmit.isEnabled = false
            lifecycleScope.launch {
                try {
                    val response = if (isEdit) {
                        RetrofitClient.pertanyaanService.editPertanyaan(
                            RetrofitClient.API_KEY, "eq.$editId", body
                        )
                    } else {
                        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
                        val username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"
                        RetrofitClient.pertanyaanService.addPertanyaan(
                            RetrofitClient.API_KEY, body + ("username" to username)
                        )
                    }

                    if (response.isSuccessful) {
                        if (!isEdit && drafId != -1) db.drafDao().deleteById(drafId)
                        val pesan = if (isEdit) "Perubahan disimpan" else "Pertanyaan terkirim"
                        Toast.makeText(this@BuatPertanyaanActivity, pesan, Toast.LENGTH_SHORT).show()
                        finish()
                    } else {
                        binding.btnSubmit.isEnabled = true
                        Toast.makeText(
                            this@BuatPertanyaanActivity,
                            "Gagal: ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } catch (e: Exception) {
                    binding.btnSubmit.isEnabled = true
                    Toast.makeText(
                        this@BuatPertanyaanActivity,
                        "Koneksi gagal",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    private fun isiFormLama() {
        val mapel = intent.getStringExtra("mapel")
        val jenjang = intent.getStringExtra("jenjang")
        binding.edtTitle.setText(intent.getStringExtra("judul"))
        binding.edtBody.setText(intent.getStringExtra("isi"))

        for (i in 0 until binding.chipGroupSubject.childCount) {
            val chip = binding.chipGroupSubject.getChildAt(i) as? Chip ?: continue
            if (chip.text.toString() == mapel) binding.chipGroupSubject.check(chip.id)
        }
        for (i in 0 until binding.toggleLevel.childCount) {
            val button = binding.toggleLevel.getChildAt(i) as? MaterialButton ?: continue
            if (button.text.toString() == jenjang) binding.toggleLevel.check(button.id)
        }
    }

    private fun simpanDraf() {
        val chipId = binding.chipGroupSubject.checkedChipId
        val judul = binding.edtTitle.text.toString().trim()
        val isi = binding.edtBody.text.toString().trim()

        if (judul.isBlank() && isi.isBlank()) {
            Toast.makeText(this, "Draf masih kosong!", Toast.LENGTH_SHORT).show()
            return
        }

        val mapel = if (chipId == View.NO_ID) "" else findViewById<Chip>(chipId).text.toString()
        val jenjang = findViewById<MaterialButton>(binding.toggleLevel.checkedButtonId).text.toString()

        lifecycleScope.launch {
            if (drafId == -1) {
                db.drafDao().insert(
                    DrafEntity(mapel = mapel, jenjang = jenjang, judul = judul, isi = isi)
                )
            } else {
                db.drafDao().update(
                    DrafEntity(id = drafId, mapel = mapel, jenjang = jenjang, judul = judul, isi = isi)
                )
            }
            Toast.makeText(this@BuatPertanyaanActivity, "Draf disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.buat_menu, menu)
        return true
    }

    override fun onPrepareOptionsMenu(menu: Menu): Boolean {
        menu.findItem(R.id.action_draft)?.isVisible = !isEdit
        menu.findItem(R.id.action_my_drafts)?.isVisible = !isEdit
        return super.onPrepareOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }

            R.id.action_draft -> {
                simpanDraf()
                true
            }

            R.id.action_my_drafts -> {
                startActivity(Intent(this, DrafActivity::class.java))
                finish()
                true
            }

            R.id.action_guide, R.id.action_clear -> {
                Toast.makeText(this, "${item.title} Clicked", Toast.LENGTH_SHORT).show()
                true
            }

            else -> super.onOptionsItemSelected(item)
        }
    }
}
