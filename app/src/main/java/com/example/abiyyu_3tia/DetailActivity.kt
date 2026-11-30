package com.example.abiyyu_3tia

import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.data.model.JawabanRequest
import com.example.abiyyu_3tia.databinding.ActivityDetailBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var adapter: JawabanAdapter
    private var pertanyaanId = -1L
    private var subject = ""
    private var username = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, 0, systemBars.right, maxOf(systemBars.bottom, ime.bottom))
            binding.appBar.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        val user = intent.getStringExtra("EXTRA_USER") ?: "rina_a"
        val meta = intent.getStringExtra("EXTRA_META") ?: "SMA · Kelas 11 · 2 jam lalu"
        subject = intent.getStringExtra("EXTRA_SUBJECT") ?: "Matematika"
        val subjectBg = intent.getIntExtra("EXTRA_SUBJECT_BG", R.color.subj_math_bg)
        val subjectColor = intent.getIntExtra("EXTRA_SUBJECT_COLOR", R.color.subj_math_fg)
        val title = intent.getStringExtra("EXTRA_TITLE") ?: getString(R.string.detail_q_title)
        val desc = intent.getStringExtra("EXTRA_DESC") ?: getString(R.string.detail_q_body)
        val votes = intent.getIntExtra("EXTRA_VOTES", 12)
        val avatarUrl = intent.getStringExtra("EXTRA_AVATAR") ?: "https://avatar.iran.liara.run/public/1"
        val adaFoto = intent.getBooleanExtra("EXTRA_FOTO", true)
        pertanyaanId = intent.getLongExtra("EXTRA_ID", -1L)
        username = getSharedPreferences("user_pref", MODE_PRIVATE)
            .getString("username", "Pengguna") ?: "Pengguna"

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            this.title = "Detail Pertanyaan"
            this.subtitle = subject
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        Glide.with(this)
            .load(avatarUrl)
            .into(binding.imgAvatar)

        binding.tvUser.text = user
        binding.tvMeta.text = meta
        binding.tvSubject.text = subject
        binding.tvSubject.backgroundTintList = ContextCompat.getColorStateList(this, subjectBg)
        binding.tvSubject.setTextColor(ContextCompat.getColor(this, subjectColor))
        binding.tvQuestionTitle.text = title
        binding.tvQuestionBody.text = desc
        binding.btnVoteQuestion.text = votes.toString()

        if (!adaFoto) {
            binding.layoutQuestionPhoto.visibility = View.GONE
        }

        adapter = JawabanAdapter(
            currentUsername = username,
            onDelete = { jawaban -> confirmDelete(jawaban) }
        )
        binding.rvJawaban.layoutManager = LinearLayoutManager(this)
        binding.rvJawaban.adapter = adapter

        binding.btnSend.setOnClickListener { kirimJawaban() }
        binding.btnAttach.setOnClickListener {
            Toast.makeText(this, "Lampiran file menyusul", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        loadJawaban()
    }

    private fun tampilkanJumlah(jumlah: Int) {
        binding.tvAnswerCount.text = "$jumlah Jawaban"
        supportActionBar?.subtitle = "$subject · $jumlah jawaban"
        binding.tvEmptyJawaban.visibility = if (jumlah == 0) View.VISIBLE else View.GONE
    }

    private fun loadJawaban() {
        if (pertanyaanId == -1L) {
            tampilkanJumlah(0)
            return
        }
        lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.jawabanService.getJawaban(
                    RetrofitClient.API_KEY, "eq.$pertanyaanId"
                )
                adapter.updateJawaban(hasil)
                tampilkanJumlah(hasil.size)
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Gagal memuat jawaban", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun kirimJawaban() {
        val isi = binding.edtAnswer.text.toString().trim()

        if (isi.isBlank()) {
            Toast.makeText(this, "Tulis jawaban dulu!", Toast.LENGTH_SHORT).show()
            return
        }
        if (pertanyaanId == -1L) {
            Toast.makeText(this, "Pertanyaan contoh tidak bisa dijawab", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSend.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.jawabanService.addJawaban(
                    RetrofitClient.API_KEY,
                    JawabanRequest(pertanyaanId = pertanyaanId, username = username, isi = isi)
                )
                if (response.isSuccessful) {
                    binding.edtAnswer.text?.clear()
                    binding.edtAnswer.clearFocus()
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(binding.edtAnswer.windowToken, 0)
                    Toast.makeText(this@DetailActivity, "Jawaban terkirim", Toast.LENGTH_SHORT).show()
                    loadJawaban()
                } else {
                    Toast.makeText(this@DetailActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnSend.isEnabled = true
            }
        }
    }

    private fun confirmDelete(jawaban: Jawaban) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Jawaban")
            .setMessage("Yakin ingin menghapus jawaban ini?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.jawabanService.deleteJawaban(
                            RetrofitClient.API_KEY, "eq.${jawaban.id}"
                        )
                        if (response.isSuccessful) {
                            loadJawaban()
                        } else {
                            Toast.makeText(this@DetailActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@DetailActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.detail_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressedDispatcher.onBackPressed()
                true
            }
            R.id.action_bookmark, R.id.action_share, R.id.action_report -> {
                Toast.makeText(this, "${item.title} Clicked", Toast.LENGTH_SHORT).show()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
