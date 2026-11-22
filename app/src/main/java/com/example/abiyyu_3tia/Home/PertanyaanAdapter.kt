package com.example.abiyyu_3tia.Home

import android.content.Context
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.data.entity.PertanyaanEntity
import com.example.abiyyu_3tia.databinding.ItemPertanyaanBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class PertanyaanAdapter(
    private val pertanyaanList: List<PertanyaanEntity>,
    private val onItemClick: (PertanyaanEntity) -> Unit,
    private val onDelete: (PertanyaanEntity) -> Unit
) : RecyclerView.Adapter<PertanyaanAdapter.PertanyaanViewHolder>() {

    class PertanyaanViewHolder(val binding: ItemPertanyaanBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PertanyaanViewHolder {
        val binding = ItemPertanyaanBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return PertanyaanViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PertanyaanViewHolder, position: Int) {
        val data = pertanyaanList[position]
        val context = holder.itemView.context
        val (warnaBg, warnaTeks) = warnaMapel(context, data.mapel)

        with(holder.binding) {
            Glide.with(context).load(AVATAR_URL).into(imgAvatar)
            tvUser.text = data.username
            tvMeta.text = "${data.jenjang} · ${DateUtils.getRelativeTimeSpanString(data.createdAt)}"
            tvSubject.text = data.mapel
            tvSubject.backgroundTintList = ContextCompat.getColorStateList(context, warnaBg)
            tvSubject.setTextColor(ContextCompat.getColor(context, warnaTeks))
            tvTitle.text = data.judul
            tvSnippet.text = data.isi
            btnVote.text = "0"
            tvAnswers.text = "0 jawaban"
            tvBest.visibility = View.GONE
            tvUnanswered.visibility = View.VISIBLE

            root.setOnClickListener { onItemClick(data) }

            btnDelete.setOnClickListener {
                MaterialAlertDialogBuilder(context)
                    .setTitle("Hapus Pertanyaan")
                    .setMessage("Yakin ingin menghapus pertanyaan ini?")
                    .setPositiveButton("Ya") { _, _ -> onDelete(data) }
                    .setNegativeButton("Batal", null)
                    .show()
            }
        }
    }

    override fun getItemCount(): Int = pertanyaanList.size

    companion object {
        const val AVATAR_URL = "https://avatar.iran.liara.run/public/1"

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
    }
}
