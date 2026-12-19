package com.example.abiyyu_3tia.Laporan

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.data.model.Laporan
import com.example.abiyyu_3tia.data.model.Pertanyaan
import com.example.abiyyu_3tia.databinding.ItemLaporanBinding

// Satu item di daftar = laporannya + pertanyaan terkait (untuk judul)
// + jawaban yang dilaporkan (null kalau yang dilaporkan pertanyaannya)
data class ItemLaporan(
    val laporan: Laporan,
    val pertanyaan: Pertanyaan,
    val jawaban: Jawaban?
)

class LaporanAdapter(
    private val onLihat: (ItemLaporan) -> Unit,
    private val onHapus: (ItemLaporan) -> Unit,
    private val onSelesai: (ItemLaporan) -> Unit
) : RecyclerView.Adapter<LaporanAdapter.LaporanViewHolder>() {

    private val items = mutableListOf<ItemLaporan>()

    class LaporanViewHolder(val binding: ItemLaporanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LaporanViewHolder {
        val binding = ItemLaporanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return LaporanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: LaporanViewHolder, position: Int) {
        val item = items[position]
        val laporan = item.laporan

        with(holder.binding) {
            val jawaban = item.jawaban
            // Label merah menunjukkan jenis yang dilaporkan + alasannya
            tvAlasan.text = if (jawaban == null) "Pertanyaan · ${laporan.alasan}" else "Jawaban · ${laporan.alasan}"
            tvJudul.text = item.pertanyaan.judul

            // Untuk laporan jawaban, tampilkan potongan isi jawaban + nama lampirannya (kalau ada)
            if (jawaban != null) {
                val lampiran = if (jawaban.lampiranNama.isNullOrBlank()) "" else "\n📎 ${jawaban.lampiranNama}"
                tvKutipan.text = "Jawaban dari @${jawaban.username}:\n${jawaban.isi.ifBlank { "(tanpa teks)" }}$lampiran"
                tvKutipan.visibility = View.VISIBLE
            } else {
                tvKutipan.visibility = View.GONE
            }
            tvKeterangan.text = "\"${laporan.keterangan}\""
            tvKeterangan.visibility = if (laporan.keterangan.isNullOrBlank()) View.GONE else View.VISIBLE
            tvMeta.text = "Dilaporkan oleh @${laporan.pelapor} · ${PertanyaanAdapter.waktuRelatif(laporan.createdAt)}"

            // Tombol "Selesai" hanya perlu untuk laporan yang belum ditangani
            btnSelesai.visibility = if (laporan.status == "baru") View.VISIBLE else View.GONE

            btnLihat.setOnClickListener { onLihat(item) }
            btnHapus.text = if (jawaban == null) "Hapus Pertanyaan" else "Hapus Jawaban"
            btnHapus.setOnClickListener { onHapus(item) }
            btnSelesai.setOnClickListener { onSelesai(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateLaporan(newList: List<ItemLaporan>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}
