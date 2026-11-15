package com.example.abiyyu_3tia.Home

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.abiyyu_3tia.DetailActivity
import com.example.abiyyu_3tia.databinding.ItemPertanyaanBinding

class PertanyaanAdapter(
    private var pertanyaanList: List<PertanyaanModel>,
    private val onItemClick: (PertanyaanModel) -> Unit
) : RecyclerView.Adapter<PertanyaanAdapter.PertanyaanViewHolder>() {

    inner class PertanyaanViewHolder(val binding: ItemPertanyaanBinding) :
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

        with(holder.binding) {
            Glide.with(context).load(data.avatarUrl).into(imgAvatar)

            tvUser.text = data.userName
            tvMeta.text = data.meta
            tvSubject.text = data.subject
            tvSubject.backgroundTintList = ContextCompat.getColorStateList(context, data.subjectBg)
            tvSubject.setTextColor(ContextCompat.getColor(context, data.subjectColor))
            tvTitle.text = data.title
            tvSnippet.text = data.snippet
            btnVote.text = data.votes.toString()
            tvAnswers.text = "${data.answers} jawaban"

            tvBest.visibility = if (data.status == "terbaik") View.VISIBLE else View.GONE
            tvUnanswered.visibility = if (data.status == "belum") View.VISIBLE else View.GONE

            root.setOnClickListener { onItemClick(data) }
        }
    }

    override fun getItemCount(): Int = pertanyaanList.size

    fun updateList(newList: List<PertanyaanModel>) {
        pertanyaanList = newList
        notifyDataSetChanged()
    }
}
