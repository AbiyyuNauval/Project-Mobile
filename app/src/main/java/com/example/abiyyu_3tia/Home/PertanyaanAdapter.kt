package com.example.abiyyu_3tia.Home

import android.content.Context
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.google.android.material.button.MaterialButton
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.data.DataForum
import com.example.abiyyu_3tia.data.model.Pertanyaan
import com.example.abiyyu_3tia.databinding.ItemPertanyaanBinding
import java.time.OffsetDateTime

class PertanyaanAdapter(
    private val currentUsername: String,
    private val isAdmin: Boolean,
    private val onItemClick: (Pertanyaan) -> Unit,
    private val onEdit: (Pertanyaan) -> Unit = {},
    private val onDelete: (Pertanyaan) -> Unit = {},
    private val tampilkanAksi: Boolean = true,
    private val onVote: ((Pertanyaan) -> Unit)? = null
) : RecyclerView.Adapter<PertanyaanAdapter.PertanyaanViewHolder>() {

    private val items = mutableListOf<Pertanyaan>()
    private var forum: DataForum? = null

    class PertanyaanViewHolder(val binding: ItemPertanyaanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PertanyaanViewHolder {
        val binding = ItemPertanyaanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PertanyaanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PertanyaanViewHolder, position: Int) {
        val data = items[position]
        val context = holder.itemView.context
        val (warnaBg, warnaTeks) = warnaMapel(context, data.mapel)
        val milikSendiri = data.username == currentUsername

        with(holder.binding) {
            aturAvatar(tvAvatar, data.username)
            tvUser.text = data.username
            tvMeta.text = "${data.jenjang} · ${waktuRelatif(data.createdAt)}"
            tvSubject.text = data.mapel
            tvSubject.backgroundTintList = ContextCompat.getColorStateList(context, warnaBg)
            tvSubject.setTextColor(ContextCompat.getColor(context, warnaTeks))
            tvTitle.text = data.judul
            tvSnippet.text = data.isi
            val jumlah = forum?.jumlahJawaban(data.id) ?: 0
            val adaTerbaik = forum?.adaTerbaik(data) ?: false
            tvAnswers.text = "$jumlah jawaban"
            btnVote.text = (forum?.jumlahDukungan(data.id) ?: 0).toString()
            gayaVote(btnVote, forum?.sudahDukung(data.id, currentUsername) ?: false)
            if (onVote != null) {
                btnVote.setOnClickListener { onVote.invoke(data) }
            } else {
                btnVote.setOnClickListener(null)
                btnVote.isClickable = false
            }
            tvBest.visibility = if (adaTerbaik) View.VISIBLE else View.GONE
            tvUnanswered.visibility = if (jumlah == 0) View.VISIBLE else View.GONE

            btnEdit.visibility = if (tampilkanAksi && milikSendiri) View.VISIBLE else View.GONE
            btnDelete.visibility = if (tampilkanAksi && (milikSendiri || isAdmin)) View.VISIBLE else View.GONE

            root.setOnClickListener { onItemClick(data) }
            btnEdit.setOnClickListener { onEdit(data) }
            btnDelete.setOnClickListener { onDelete(data) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updatePertanyaan(newList: List<Pertanyaan>, dataForum: DataForum) {
        forum = dataForum
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }

    companion object {
        // Pasangan warna (latar, huruf) untuk avatar. Memakai ulang warna mapel yang sudah ada.
        private val WARNA_AVATAR = listOf(
            R.color.subj_math_bg to R.color.subj_math_fg,
            R.color.subj_physics_bg to R.color.subj_physics_fg,
            R.color.subj_chem_bg to R.color.subj_chem_fg,
            R.color.subj_bio_bg to R.color.subj_bio_fg,
            R.color.subj_indo_bg to R.color.subj_indo_fg,
            R.color.subj_eng_bg to R.color.subj_eng_fg
        )

        // Avatar = huruf pertama username + warna yang selalu sama untuk username yang sama.
        // hashCode() mengubah teks jadi angka, floorMod memastikan hasilnya 0..5 (tidak negatif).
        fun aturAvatar(avatar: TextView, username: String) {
            val context = avatar.context
            val (latar, huruf) = WARNA_AVATAR[Math.floorMod(username.hashCode(), WARNA_AVATAR.size)]
            avatar.text = username.take(1).uppercase()
            avatar.backgroundTintList = ContextCompat.getColorStateList(context, latar)
            avatar.setTextColor(ContextCompat.getColor(context, huruf))
        }

        fun warnaMapel(context: Context, mapel: String): Pair<Int, Int> = when (mapel) {
            context.getString(R.string.subject_math) -> R.color.subj_math_bg to R.color.subj_math_fg
            context.getString(R.string.subject_physics) -> R.color.subj_physics_bg to R.color.subj_physics_fg
            context.getString(R.string.subject_chem) -> R.color.subj_chem_bg to R.color.subj_chem_fg
            context.getString(R.string.subject_bio) -> R.color.subj_bio_bg to R.color.subj_bio_fg
            context.getString(R.string.subject_indo) -> R.color.subj_indo_bg to R.color.subj_indo_fg
            context.getString(R.string.subject_eng) -> R.color.subj_eng_bg to R.color.subj_eng_fg
            context.getString(R.string.subject_history) -> R.color.subj_history_bg to R.color.subj_history_fg
            else -> R.color.subj_other_bg to R.color.subj_other_fg
        }

        fun gayaVote(tombol: MaterialButton, sudahDukung: Boolean) {
            val context = tombol.context
            val warna = if (sudahDukung) R.color.primary else R.color.text_secondary
            val latar = if (sudahDukung) R.color.primary_container else R.color.surface
            val garis = if (sudahDukung) R.color.primary else R.color.dashed
            tombol.setTextColor(ContextCompat.getColor(context, warna))
            tombol.iconTint = ContextCompat.getColorStateList(context, warna)
            tombol.backgroundTintList = ContextCompat.getColorStateList(context, latar)
            tombol.strokeColor = ContextCompat.getColorStateList(context, garis)
        }

        fun waktuRelatif(createdAt: String?): CharSequence {
            if (createdAt == null) return ""
            return try {
                val millis = OffsetDateTime.parse(createdAt).toInstant().toEpochMilli()
                DateUtils.getRelativeTimeSpanString(millis)
            } catch (e: Exception) {
                ""
            }
        }
    }
}
