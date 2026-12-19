package com.example.abiyyu_3tia.Laporan

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abiyyu_3tia.DetailActivity
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.databinding.ActivityLaporanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

// Halaman khusus Admin: membaca laporan dari user, lalu menindaklanjutinya
class LaporanActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLaporanBinding
    private lateinit var adapter: LaporanAdapter
    private var semuaItem: List<ItemLaporan> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLaporanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            binding.appBar.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Daftar Laporan"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        // Pengaman: kalau bukan admin, halaman langsung ditutup
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        if (sharedPref.getString("role", "user") != "admin") {
            Toast.makeText(this, "Halaman ini khusus Admin", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        adapter = LaporanAdapter(
            onLihat = { item -> DetailActivity.buka(this, item.pertanyaan) },
            onHapus = { item -> konfirmasiHapus(item) },
            onSelesai = { item -> tandaiSelesai(item) }
        )
        binding.rvLaporan.layoutManager = LinearLayoutManager(this)
        binding.rvLaporan.adapter = adapter

        binding.tabStatus.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = tampilkanDaftar()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    override fun onResume() {
        super.onResume()
        loadLaporan()
    }

    // Ambil laporan + pertanyaan, lalu gabungkan supaya judul pertanyaan bisa ditampilkan
    private fun loadLaporan() {
        lifecycleScope.launch {
            try {
                val laporan = RetrofitClient.laporanService.getSemuaLaporan(RetrofitClient.API_KEY)
                val pertanyaan = RetrofitClient.pertanyaanService.getPertanyaan(RetrofitClient.API_KEY)
                // "*" supaya kolom lampiran ikut terambil
                val jawaban = RetrofitClient.jawabanService.getSemuaJawaban(RetrofitClient.API_KEY, "*")
                val pertanyaanById = pertanyaan.associateBy { it.id }
                val jawabanById = jawaban.associateBy { it.id }

                semuaItem = laporan.mapNotNull { lap ->
                    val p = pertanyaanById[lap.pertanyaanId] ?: return@mapNotNull null
                    // Laporan jawaban: kalau jawabannya sudah tidak ada, laporannya dilewati
                    val j = if (lap.jawabanId == null) null
                            else jawabanById[lap.jawabanId] ?: return@mapNotNull null
                    ItemLaporan(lap, p, j)
                }
                tampilkanDaftar()
            } catch (e: Exception) {
                Toast.makeText(this@LaporanActivity, "Gagal memuat laporan", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Tab 0 = laporan baru, tab 1 = laporan yang sudah selesai
    private fun tampilkanDaftar() {
        val tabBaru = binding.tabStatus.selectedTabPosition == 0
        val hasil = semuaItem.filter { (it.laporan.status == "baru") == tabBaru }

        adapter.updateLaporan(hasil)
        binding.tvEmpty.text = if (tabBaru) "Belum ada laporan baru." else "Belum ada laporan yang selesai."
        binding.tvEmpty.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE

        // Jumlah laporan baru ditampilkan di judul tab
        val jumlahBaru = semuaItem.count { it.laporan.status == "baru" }
        binding.tabStatus.getTabAt(0)?.text = if (jumlahBaru > 0) "Baru ($jumlahBaru)" else "Baru"
    }

    private fun tandaiSelesai(item: ItemLaporan) {
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.laporanService.ubahStatus(
                    RetrofitClient.API_KEY, "eq.${item.laporan.id}", mapOf("status" to "selesai")
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@LaporanActivity, "Laporan ditandai selesai", Toast.LENGTH_SHORT).show()
                    loadLaporan()
                } else {
                    Toast.makeText(this@LaporanActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@LaporanActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // Hapus yang dilaporkan: jawaban (kalau laporan jawaban) atau pertanyaan.
    // Laporannya ikut terhapus otomatis karena on delete cascade di tabel laporan.
    private fun konfirmasiHapus(item: ItemLaporan) {
        val jawaban = item.jawaban
        val pesan = if (jawaban == null) {
            "Hapus pertanyaan '${item.pertanyaan.judul}'? Semua jawaban dan laporannya ikut terhapus."
        } else {
            "Hapus jawaban dari @${jawaban.username}? Laporannya ikut terhapus."
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (jawaban == null) "Hapus Pertanyaan" else "Hapus Jawaban")
            .setMessage(pesan)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        val response = if (jawaban == null) {
                            RetrofitClient.pertanyaanService.deletePertanyaan(
                                RetrofitClient.API_KEY, "eq.${item.pertanyaan.id}"
                            )
                        } else {
                            RetrofitClient.jawabanService.deleteJawaban(
                                RetrofitClient.API_KEY, "eq.${jawaban.id}"
                            )
                        }
                        if (response.isSuccessful) {
                            Toast.makeText(this@LaporanActivity, "Berhasil dihapus", Toast.LENGTH_SHORT).show()
                            loadLaporan()
                        } else {
                            Toast.makeText(this@LaporanActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(this@LaporanActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == android.R.id.home) {
            onBackPressedDispatcher.onBackPressed()
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }
}
