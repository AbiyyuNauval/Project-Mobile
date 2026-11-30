package com.example.abiyyu_3tia.Draf

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abiyyu_3tia.BuatPertanyaanActivity
import com.example.abiyyu_3tia.data.AppDatabase
import com.example.abiyyu_3tia.data.entity.DrafEntity
import com.example.abiyyu_3tia.databinding.ActivityDrafBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class DrafActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDrafBinding
    private lateinit var db: AppDatabase
    private lateinit var adapter: DrafAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDrafBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            binding.appBar.setPadding(0, systemBars.top, 0, 0)
            insets
        }

        setSupportActionBar(binding.toolbar)
        supportActionBar?.apply {
            title = "Draf Saya"
            setDisplayHomeAsUpEnabled(true)
            setDisplayShowHomeEnabled(true)
        }

        db = AppDatabase.getInstance(this)
        adapter = DrafAdapter(
            onItemClick = { draf -> bukaDraf(draf) },
            onDelete = { draf -> confirmDelete(draf) }
        )
        binding.rvDraf.layoutManager = LinearLayoutManager(this)
        binding.rvDraf.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadDraf()
    }

    private fun loadDraf() {
        lifecycleScope.launch {
            val hasil = db.drafDao().getAll()
            adapter.updateDraf(hasil)
            binding.tvEmpty.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun bukaDraf(draf: DrafEntity) {
        val intent = Intent(this, BuatPertanyaanActivity::class.java)
        intent.putExtra("drafId", draf.id)
        intent.putExtra("mapel", draf.mapel)
        intent.putExtra("jenjang", draf.jenjang)
        intent.putExtra("judul", draf.judul)
        intent.putExtra("isi", draf.isi)
        startActivity(intent)
        finish()
    }

    private fun confirmDelete(draf: DrafEntity) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Hapus Draf")
            .setMessage("Hapus draf '${draf.judul.ifBlank { "(Tanpa judul)" }}'?")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                lifecycleScope.launch {
                    db.drafDao().delete(draf)
                    loadDraf()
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
