package com.example.abiyyu_3tia.Cari

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.SimpleAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abiyyu_3tia.DetailActivity
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.data.DataForum
import com.example.abiyyu_3tia.databinding.FragmentCariBinding
import com.google.android.material.chip.Chip
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

class CariFragment : Fragment() {
    private var _binding: FragmentCariBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapterHasil: PertanyaanAdapter
    private var forum: DataForum? = null
    private var mapelDipilih: String? = null
    private var daftarMapel = listOf<String>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCariBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Cari"

        daftarMapel = listOf(
            getString(R.string.subject_math),
            getString(R.string.subject_physics),
            getString(R.string.subject_chem),
            getString(R.string.subject_bio),
            getString(R.string.subject_indo),
            getString(R.string.subject_eng),
            getString(R.string.subject_history),
            getString(R.string.subject_other)
        )

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"
        val isAdmin = sharedPref.getString("role", "user") == "admin"

        adapterHasil = PertanyaanAdapter(
            currentUsername = username,
            isAdmin = isAdmin,
            onItemClick = { pertanyaan -> DetailActivity.buka(requireContext(), pertanyaan) },
            tampilkanAksi = false
        )
        binding.rvHasil.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHasil.adapter = adapterHasil

        binding.listViewMapel.setOnItemClickListener { _, _, position, _ ->
            mapelDipilih = daftarMapel[position]
            tampilkan()
        }
        binding.chipMapelAktif.setOnCloseIconClickListener {
            mapelDipilih = null
            tampilkan()
        }

        binding.chipGroupLevel.setOnCheckedStateChangeListener { _, _ -> tampilkan() }

        binding.tilSearch.endIconMode = TextInputLayout.END_ICON_CLEAR_TEXT
        binding.edtSearch.doAfterTextChanged { tampilkan() }
        binding.edtSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                simpanRiwayat(binding.edtSearch.text.toString().trim())
                val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(binding.edtSearch.windowToken, 0)
                true
            } else {
                false
            }
        }

        for (chip in chipRiwayat()) {
            chip.isCheckable = false
            chip.setOnClickListener {
                binding.edtSearch.setText(chip.text)
                binding.edtSearch.setSelection(chip.text.length)
            }
        }
        tampilkanRiwayat()
    }

    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = DataForum.muat()
                if (_binding == null) return@launch
                forum = hasil
                tampilkan()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun tampilkan() {
        val data = forum ?: return

        val chipJenjang = binding.root.findViewById<Chip>(binding.chipGroupLevel.checkedChipId)
        val jenjang = chipJenjang?.text?.toString() ?: ""
        val semuaJenjang = jenjang == "" || jenjang == getString(R.string.subject_all)
        val kata = binding.edtSearch.text.toString().trim().lowercase()

        val sesuaiJenjang = data.pertanyaan.filter { semuaJenjang || it.jenjang == jenjang }

        if (kata.isEmpty() && mapelDipilih == null) {
            val baris = daftarMapel.map { mapel ->
                val pertanyaanMapel = sesuaiJenjang.filter { it.mapel == mapel }
                val belum = pertanyaanMapel.count { data.jumlahJawaban(it.id) == 0 }
                mapOf("title" to mapel, "desc" to "${pertanyaanMapel.size} Pertanyaan | $belum Belum Terjawab")
            }
            binding.listViewMapel.adapter = SimpleAdapter(
                requireContext(),
                baris,
                android.R.layout.simple_list_item_2,
                arrayOf("title", "desc"),
                intArrayOf(android.R.id.text1, android.R.id.text2)
            )
            binding.tvSectionSubjects.text = getString(R.string.cari_section_subjects)
            binding.chipMapelAktif.visibility = View.GONE
            binding.listViewMapel.visibility = View.VISIBLE
            binding.rvHasil.visibility = View.GONE
        } else {
            val hasil = sesuaiJenjang.filter { p ->
                val cocokMapel = mapelDipilih == null || p.mapel == mapelDipilih
                val cocokKata = kata.isEmpty() ||
                        p.judul.lowercase().contains(kata) ||
                        p.isi.lowercase().contains(kata)
                cocokMapel && cocokKata
            }
            adapterHasil.updatePertanyaan(hasil, data)

            binding.tvSectionSubjects.text =
                if (hasil.isEmpty()) "Tidak ada hasil" else "Hasil (${hasil.size})"
            binding.chipMapelAktif.text = mapelDipilih
            binding.chipMapelAktif.visibility = if (mapelDipilih != null) View.VISIBLE else View.GONE
            binding.listViewMapel.visibility = View.GONE
            binding.rvHasil.visibility = View.VISIBLE
        }
    }

    private fun chipRiwayat(): List<Chip> = listOf(
        binding.chipCariCariRecent1,
        binding.chipCariCariRecent2,
        binding.chipCariCariRecent3
    )

    private fun bacaRiwayat(): List<String> {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val teks = sharedPref.getString("riwayat_cari", "") ?: ""
        return teks.split("\n").filter { it.isNotBlank() }
    }

    private fun simpanRiwayat(kata: String) {
        if (kata.isBlank()) return
        val riwayat = (listOf(kata) + bacaRiwayat().filter { it != kata }).take(3)

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putString("riwayat_cari", riwayat.joinToString("\n"))
        editor.apply()

        tampilkanRiwayat()
    }

    private fun tampilkanRiwayat() {
        val riwayat = bacaRiwayat()
        chipRiwayat().forEachIndexed { i, chip ->
            if (i < riwayat.size) {
                chip.text = riwayat[i]
                chip.visibility = View.VISIBLE
            } else {
                chip.visibility = View.GONE
            }
        }
        val ada = if (riwayat.isEmpty()) View.GONE else View.VISIBLE
        binding.tvRecentLabel.visibility = ada
        binding.chipGroupRecent.visibility = ada
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
