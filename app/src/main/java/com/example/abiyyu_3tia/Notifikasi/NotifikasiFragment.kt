package com.example.abiyyu_3tia.Notifikasi

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.abiyyu_3tia.DetailActivity
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.data.DataForum
import com.example.abiyyu_3tia.databinding.FragmentNotifikasiBinding
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.ZoneId

class NotifikasiFragment : Fragment() {
    private var _binding: FragmentNotifikasiBinding? = null
    private val binding get() = _binding!!

    private var username = ""
    private var notifikasiList = listOf<NotifikasiModel>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotifikasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Notifikasi"

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"

        binding.listNotifikasi.emptyView = binding.tvNotifKosong

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.notif_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_mark_all -> {
                        tandaiDibaca(notifikasiList.map { it.kunci })
                        Toast.makeText(requireContext(), "Semua notifikasi ditandai dibaca", Toast.LENGTH_SHORT).show()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner)
    }

    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = DataForum.muat()
                if (_binding == null) return@launch
                susunNotifikasi(data)
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat notifikasi", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun susunNotifikasi(data: DataForum) {
        val dibaca = bacaDibaca()
        val semuaPertanyaan = data.pertanyaan.associateBy { it.id }
        val hasil = mutableListOf<NotifikasiModel>()
        var sectionTerakhir = ""

        for (jawaban in data.jawaban) {
            val pertanyaan = semuaPertanyaan[jawaban.pertanyaanId] ?: continue

            val kunci: String
            val judul: String
            val icon: Int
            val iconBg: Int
            val iconColor: Int

            if (pertanyaan.username == username && jawaban.username != username) {
                kunci = "j${jawaban.id}"
                judul = "${jawaban.username} menjawab pertanyaanmu"
                icon = R.drawable.ic_chat
                iconBg = R.color.primary_container
                iconColor = R.color.primary
            } else if (jawaban.username == username && pertanyaan.username != username &&
                pertanyaan.jawabanTerbaikId == jawaban.id
            ) {
                kunci = "t${jawaban.id}"
                judul = "Jawabanmu dipilih sebagai Jawaban Terbaik"
                icon = R.drawable.ic_star
                iconBg = R.color.secondary_container
                iconColor = R.color.warning
            } else {
                continue
            }

            val section = namaSection(jawaban.createdAt)
            hasil.add(
                NotifikasiModel(
                    kunci = kunci,
                    section = if (section != sectionTerakhir) section else "",
                    title = judul,
                    body = pertanyaan.judul,
                    time = PertanyaanAdapter.waktuRelatif(jawaban.createdAt).toString(),
                    icon = icon,
                    iconBg = iconBg,
                    iconColor = iconColor,
                    unread = kunci !in dibaca,
                    pertanyaan = pertanyaan
                )
            )
            sectionTerakhir = section
        }

        notifikasiList = hasil
        tampilkanList()
    }

    private fun tampilkanList() {
        binding.listNotifikasi.adapter = NotifikasiAdapter(requireContext(), notifikasiList) { notif ->
            tandaiDibaca(listOf(notif.kunci))
            DetailActivity.buka(requireContext(), notif.pertanyaan)
        }

        val belum = notifikasiList.count { it.unread }
        (requireActivity() as AppCompatActivity).supportActionBar?.subtitle =
            if (belum > 0) "$belum belum dibaca" else "Semua sudah dibaca"
    }

    private fun namaSection(createdAt: String?): String {
        if (createdAt == null) return "SEBELUMNYA"
        return try {
            val tanggal = OffsetDateTime.parse(createdAt)
                .atZoneSameInstant(ZoneId.systemDefault())
                .toLocalDate()
            val hariIni = LocalDate.now()
            when {
                tanggal == hariIni -> "HARI INI"
                tanggal.isAfter(hariIni.minusDays(7)) -> "MINGGU INI"
                else -> "SEBELUMNYA"
            }
        } catch (e: Exception) {
            "SEBELUMNYA"
        }
    }

    private fun bacaDibaca(): Set<String> {
        val appPref = requireContext().getSharedPreferences("app_pref", Context.MODE_PRIVATE)
        return appPref.getStringSet("notif_dibaca_$username", emptySet()) ?: emptySet()
    }

    private fun tandaiDibaca(kunciBaru: List<String>) {
        val semua = bacaDibaca() + kunciBaru

        val appPref = requireContext().getSharedPreferences("app_pref", Context.MODE_PRIVATE)
        val editor = appPref.edit()
        editor.putStringSet("notif_dibaca_$username", semua)
        editor.apply()

        notifikasiList = notifikasiList.map { it.copy(unread = it.kunci !in semua) }
        tampilkanList()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
