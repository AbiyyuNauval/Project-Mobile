package com.example.abiyyu_3tia

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.databinding.ItemJawabanBinding

class JawabanAdapter(
    private val currentUsername: String,
    private val isAdmin: Boolean,
    private val bisaPilihTerbaik: Boolean,
    private val onDelete: (Jawaban) -> Unit,
    private val onBukaLampiran: (Jawaban) -> Unit,
    private val onPilihTerbaik: (Jawaban) -> Unit,
    private val onLaporkan: (Jawaban) -> Unit,
    private val onEdit: (Jawaban) -> Unit,
    private val onBatalTerbaik: (Jawaban) -> Unit
) : RecyclerView.Adapter<JawabanAdapter.JawabanViewHolder>() {

    private val items = mutableListOf<Jawaban>()
    var terbaikId: Long? = null

    class JawabanViewHolder(val binding: ItemJawabanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JawabanViewHolder {
        val binding = ItemJawabanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return JawabanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: JawabanViewHolder, position: Int) {
        val jawaban = items[position]

        with(holder.binding) {
            PertanyaanAdapter.aturAvatar(tvAvatar, jawaban.username)
            tvUser.text = jawaban.username
            tvMeta.text = PertanyaanAdapter.waktuRelatif(jawaban.createdAt)
            tvIsi.text = jawaban.isi
            tvIsi.visibility = if (jawaban.isi.isBlank()) View.GONE else View.VISIBLE
            btnDelete.visibility =
                if (jawaban.username == currentUsername || isAdmin) View.VISIBLE else View.GONE
            btnDelete.setOnClickListener { onDelete(jawaban) }

            // Tombol bendera (Laporkan) hanya untuk jawaban milik orang lain
            btnLaporkan.visibility =
                if (jawaban.username != currentUsername) View.VISIBLE else View.GONE
            btnLaporkan.setOnClickListener { onLaporkan(jawaban) }

            // Tombol pensil (Edit) hanya untuk jawaban milik sendiri
            btnEdit.visibility = if (jawaban.username == currentUsername) View.VISIBLE else View.GONE
            btnEdit.setOnClickListener { onEdit(jawaban) }

            val adaLampiran = !jawaban.lampiranUrl.isNullOrBlank()
            val gambar = adaLampiran && jawaban.lampiranTipe?.startsWith("image/") == true

            imgLampiran.visibility = if (gambar) View.VISIBLE else View.GONE
            cardFile.visibility = if (adaLampiran && !gambar) View.VISIBLE else View.GONE

            if (gambar) {
                Glide.with(imgLampiran)
                    .load(jawaban.lampiranUrl)
                    .into(imgLampiran)
            } else if (adaLampiran) {
                val nama = jawaban.lampiranNama ?: "Lampiran"
                val jenis = nama.substringAfterLast('.', "file").uppercase()
                tvFileName.text = nama
                tvFileInfo.text = "$jenis · Ketuk untuk membuka"
            }

            val terbaik = jawaban.id == terbaikId
            tvTerbaik.visibility = if (terbaik) View.VISIBLE else View.GONE
            // Penanya bisa memilih jawaban terbaik, atau membatalkannya kalau sudah terpilih.
            // Satu tombol yang sama, teks dan aksinya berganti sesuai keadaan.
            btnPilihTerbaik.visibility =
                if (bisaPilihTerbaik && jawaban.username != currentUsername) View.VISIBLE else View.GONE
            if (terbaik) {
                btnPilihTerbaik.text = root.context.getString(R.string.btn_cancel_best)
                btnPilihTerbaik.icon = null
                btnPilihTerbaik.setOnClickListener { onBatalTerbaik(jawaban) }
            } else {
                btnPilihTerbaik.text = root.context.getString(R.string.btn_choose_best)
                btnPilihTerbaik.icon = ContextCompat.getDrawable(root.context, R.drawable.ic_check_small)
                btnPilihTerbaik.setOnClickListener { onPilihTerbaik(jawaban) }
            }

            imgLampiran.setOnClickListener { onBukaLampiran(jawaban) }
            cardFile.setOnClickListener { onBukaLampiran(jawaban) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateJawaban(newList: List<Jawaban>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}
