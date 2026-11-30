package com.example.abiyyu_3tia

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.data.model.Jawaban
import com.example.abiyyu_3tia.databinding.ItemJawabanBinding

class JawabanAdapter(
    private val currentUsername: String,
    private val onDelete: (Jawaban) -> Unit
) : RecyclerView.Adapter<JawabanAdapter.JawabanViewHolder>() {

    private val items = mutableListOf<Jawaban>()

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
            tvAvatar.text = jawaban.username.take(1).uppercase()
            tvUser.text = jawaban.username
            tvMeta.text = PertanyaanAdapter.waktuRelatif(jawaban.createdAt)
            tvIsi.text = jawaban.isi
            btnDelete.visibility = if (jawaban.username == currentUsername) View.VISIBLE else View.GONE
            btnDelete.setOnClickListener { onDelete(jawaban) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateJawaban(newList: List<Jawaban>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}
