package com.example.abiyyu_3tia

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.data.model.DukunganRequest
import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.data.model.JawabanRequest
import com.example.abiyyu_3tia.data.model.Pertanyaan
import com.example.abiyyu_3tia.databinding.ActivityDetailBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.RequestBody

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding
    private lateinit var adapter: JawabanAdapter
    private var pertanyaanId = -1L
    private var subject = ""
    private var username = ""
    private var isAdmin = false
    private var penanya = ""
    private var terbaikId: Long? = null
    private var sudahDukung = false

    private var lampiranUri: Uri? = null
    private var lampiranNama = ""
    private var lampiranTipe = ""

    private val tipeDiizinkan = arrayOf(
        "image/*",
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "text/plain"
    )

    private val pilihFile = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) siapkanLampiran(uri)
    }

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
        val avatarUrl = intent.getStringExtra("EXTRA_AVATAR") ?: "https://avatar.iran.liara.run/public/1"
        val adaFoto = intent.getBooleanExtra("EXTRA_FOTO", true)
        pertanyaanId = intent.getLongExtra("EXTRA_ID", -1L)
        penanya = user
        val idTerbaik = intent.getLongExtra("EXTRA_TERBAIK", -1L)
        terbaikId = if (idTerbaik == -1L) null else idTerbaik
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"
        isAdmin = sharedPref.getString("role", "user") == "admin"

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

        if (!adaFoto) {
            binding.layoutQuestionPhoto.visibility = View.GONE
        }

        adapter = JawabanAdapter(
            currentUsername = username,
            isAdmin = isAdmin,
            bisaPilihTerbaik = username == penanya,
            onDelete = { jawaban -> confirmDelete(jawaban) },
            onBukaLampiran = { jawaban -> bukaLampiran(jawaban) },
            onPilihTerbaik = { jawaban -> konfirmasiTerbaik(jawaban) }
        )
        adapter.terbaikId = terbaikId
        binding.rvJawaban.layoutManager = LinearLayoutManager(this)
        binding.rvJawaban.adapter = adapter

        binding.btnVoteQuestion.setOnClickListener { ubahDukungan() }
        binding.btnSend.setOnClickListener { kirimJawaban() }
        binding.btnAttach.setOnClickListener { pilihFile.launch(tipeDiizinkan) }
        binding.chipLampiran.closeIconContentDescription = getString(R.string.cd_remove_attachment)
        binding.chipLampiran.setOnCloseIconClickListener { hapusLampiran() }
    }

    override fun onResume() {
        super.onResume()
        loadJawaban()
        loadDukungan()
    }

    private fun loadDukungan() {
        if (pertanyaanId == -1L) {
            binding.btnVoteQuestion.text = "0"
            binding.tvViews.text = ""
            return
        }
        lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.dukunganService.getDukungan(
                    RetrofitClient.API_KEY, "eq.$pertanyaanId"
                )
                sudahDukung = hasil.any { it.username == username }
                binding.btnVoteQuestion.text = hasil.size.toString()
                PertanyaanAdapter.gayaVote(binding.btnVoteQuestion, sudahDukung)
                binding.tvViews.text =
                    if (hasil.isEmpty()) "Belum ada yang ikut ingin tahu"
                    else "${hasil.size} orang juga ingin tahu"
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Gagal memuat vote", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun ubahDukungan() {
        if (pertanyaanId == -1L) return
        if (penanya == username) {
            Toast.makeText(this, "Tidak bisa vote pertanyaan sendiri", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnVoteQuestion.isEnabled = false
        lifecycleScope.launch {
            try {
                if (sudahDukung) {
                    RetrofitClient.dukunganService.hapusDukungan(
                        RetrofitClient.API_KEY, "eq.$pertanyaanId", "eq.$username"
                    )
                } else {
                    RetrofitClient.dukunganService.tambahDukungan(
                        RetrofitClient.API_KEY, DukunganRequest(pertanyaanId, username)
                    )
                }
                loadDukungan()
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnVoteQuestion.isEnabled = true
            }
        }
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
                adapter.updateJawaban(hasil.sortedByDescending { it.id == terbaikId })
                tampilkanJumlah(hasil.size)
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Gagal memuat jawaban", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun kirimJawaban() {
        val isi = binding.edtAnswer.text.toString().trim()

        if (isi.isBlank() && lampiranUri == null) {
            Toast.makeText(this, "Tulis jawaban atau lampirkan file dulu!", Toast.LENGTH_SHORT).show()
            return
        }
        if (pertanyaanId == -1L) {
            Toast.makeText(this, "Pertanyaan contoh tidak bisa dijawab", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSend.isEnabled = false
        binding.btnAttach.isEnabled = false
        lifecycleScope.launch {
            try {
                var url: String? = null
                val uri = lampiranUri
                if (uri != null) {
                    url = unggahLampiran(uri) ?: return@launch
                }

                val request = JawabanRequest(
                    pertanyaanId = pertanyaanId,
                    username = username,
                    isi = isi,
                    lampiranUrl = url,
                    lampiranNama = if (url != null) lampiranNama else null,
                    lampiranTipe = if (url != null) lampiranTipe else null
                )
                val response = RetrofitClient.jawabanService.addJawaban(RetrofitClient.API_KEY, request)
                if (response.isSuccessful) {
                    hapusLampiran()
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
                binding.btnAttach.isEnabled = true
            }
        }
    }

    private fun siapkanLampiran(uri: Uri) {
        var nama = "lampiran"
        var ukuran = 0L
        contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                nama = cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                ukuran = cursor.getLong(cursor.getColumnIndexOrThrow(OpenableColumns.SIZE))
            }
        }

        if (ukuran > 5 * 1024 * 1024) {
            Toast.makeText(this, "Ukuran file maksimal 5 MB", Toast.LENGTH_SHORT).show()
            return
        }

        lampiranUri = uri
        lampiranNama = nama
        lampiranTipe = contentResolver.getType(uri) ?: "application/octet-stream"

        binding.chipLampiran.text = nama
        binding.chipLampiran.setChipIconResource(
            if (lampiranTipe.startsWith("image/")) R.drawable.ic_image else R.drawable.ic_file
        )
        binding.chipLampiran.visibility = View.VISIBLE
    }

    private fun hapusLampiran() {
        lampiranUri = null
        lampiranNama = ""
        lampiranTipe = ""
        binding.chipLampiran.visibility = View.GONE
    }

    private suspend fun unggahLampiran(uri: Uri): String? {
        val bytes = withContext(Dispatchers.IO) {
            contentResolver.openInputStream(uri)?.use { it.readBytes() }
        }
        if (bytes == null) {
            Toast.makeText(this, "File tidak bisa dibaca", Toast.LENGTH_SHORT).show()
            return null
        }

        val namaAman = lampiranNama.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val path = "jawaban/${System.currentTimeMillis()}_$namaAman"
        val body = RequestBody.create(MediaType.parse(lampiranTipe), bytes)

        val response = RetrofitClient.storageService.upload(RetrofitClient.API_KEY, path, body)
        if (!response.isSuccessful) {
            Toast.makeText(this, "Gagal unggah file: ${response.code()}", Toast.LENGTH_SHORT).show()
            return null
        }
        return RetrofitClient.publicUrl(path)
    }

    private fun konfirmasiTerbaik(jawaban: Jawaban) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Jawaban Terbaik")
            .setMessage("Jadikan jawaban dari ${jawaban.username} sebagai jawaban terbaik?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Ya") { _, _ -> pilihTerbaik(jawaban) }
            .show()
    }

    private fun pilihTerbaik(jawaban: Jawaban) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.pertanyaanService.setJawabanTerbaik(
                    RetrofitClient.API_KEY,
                    "eq.$pertanyaanId",
                    mapOf("jawaban_terbaik_id" to jawaban.id)
                )
                if (response.isSuccessful) {
                    terbaikId = jawaban.id
                    adapter.terbaikId = jawaban.id
                    Toast.makeText(this@DetailActivity, "Jawaban terbaik dipilih", Toast.LENGTH_SHORT).show()
                    loadJawaban()
                } else {
                    Toast.makeText(this@DetailActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DetailActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun bukaLampiran(jawaban: Jawaban) {
        val url = jawaban.lampiranUrl ?: return
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "Tidak ada aplikasi untuk membuka file ini", Toast.LENGTH_SHORT).show()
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

    companion object {
        fun buka(context: Context, data: Pertanyaan) {
            val (warnaBg, warnaTeks) = PertanyaanAdapter.warnaMapel(context, data.mapel)
            val intent = Intent(context, DetailActivity::class.java)
            intent.putExtra("EXTRA_ID", data.id)
            intent.putExtra("EXTRA_USER", data.username)
            intent.putExtra("EXTRA_META", "${data.jenjang} · ${PertanyaanAdapter.waktuRelatif(data.createdAt)}")
            intent.putExtra("EXTRA_SUBJECT", data.mapel)
            intent.putExtra("EXTRA_SUBJECT_BG", warnaBg)
            intent.putExtra("EXTRA_SUBJECT_COLOR", warnaTeks)
            intent.putExtra("EXTRA_TITLE", data.judul)
            intent.putExtra("EXTRA_DESC", data.isi)
            intent.putExtra("EXTRA_TERBAIK", data.jawabanTerbaikId ?: -1L)
            intent.putExtra("EXTRA_FOTO", false)
            context.startActivity(intent)
        }
    }
}
