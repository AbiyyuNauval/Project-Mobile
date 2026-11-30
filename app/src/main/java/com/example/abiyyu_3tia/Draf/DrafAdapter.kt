package com.example.abiyyu_3tia.Draf

import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.abiyyu_3tia.data.entity.DrafEntity
import com.example.abiyyu_3tia.databinding.ItemDrafBinding

class DrafAdapter(
    private val onItemClick: (DrafEntity) -> Unit,
    private val onDelete: (DrafEntity) -> Unit
) : RecyclerView.Adapter<DrafAdapter.DrafViewHolder>() {

    private val items = mutableListOf<DrafEntity>()

    class DrafViewHolder(val binding: ItemDrafBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DrafViewHolder {
        val binding = ItemDrafBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return DrafViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DrafViewHolder, position: Int) {
        val draf = items[position]
        val waktu = DateUtils.getRelativeTimeSpanString(draf.updatedAt)
        val label = listOf(draf.mapel, draf.jenjang).filter { it.isNotBlank() }

        with(holder.binding) {
            tvJudul.text = draf.judul.ifBlank { "(Tanpa judul)" }
            tvMeta.text = (label + waktu.toString()).joinToString(" · ")
            tvIsi.text = draf.isi
            tvIsi.visibility = if (draf.isi.isBlank()) View.GONE else View.VISIBLE

            root.setOnClickListener { onItemClick(draf) }
            btnDelete.setOnClickListener { onDelete(draf) }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateDraf(newList: List<DrafEntity>) {
        items.clear()
        items.addAll(newList)
        notifyDataSetChanged()
    }
}
