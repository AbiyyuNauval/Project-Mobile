package com.example.abiyyu_3tia.Notifikasi

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.databinding.ItemNotifikasiBinding

class NotifikasiAdapter(
    context: Context,
    private val notifikasiList: List<NotifikasiModel>,
    private val onKlik: (NotifikasiModel) -> Unit
) : ArrayAdapter<NotifikasiModel>(context, 0, notifikasiList) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val binding = ItemNotifikasiBinding.inflate(LayoutInflater.from(context), parent, false)
        val view = binding.root
        val data = notifikasiList[position]

        if (data.section.isNotEmpty()) {
            binding.tvSection.text = data.section
            binding.tvSection.visibility = View.VISIBLE
        }

        binding.imgIcon.setImageResource(data.icon)
        binding.imgIcon.backgroundTintList = ContextCompat.getColorStateList(context, data.iconBg)
        binding.imgIcon.imageTintList = ContextCompat.getColorStateList(context, data.iconColor)
        binding.tvTitle.text = data.title
        binding.tvBody.text = data.body
        binding.tvTime.text = data.time

        if (data.unread) {
            binding.layoutRow.setBackgroundColor(ContextCompat.getColor(context, R.color.unread_bg))
            binding.tvTitle.setTypeface(binding.tvTitle.typeface, Typeface.BOLD)
            binding.viewUnread.visibility = View.VISIBLE
        }

        binding.layoutRow.setOnClickListener { onKlik(data) }
        return view
    }
}
