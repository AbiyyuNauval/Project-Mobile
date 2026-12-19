package com.example.abiyyu_3tia.Home

import android.content.Context
import android.content.Intent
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abiyyu_3tia.BuatPertanyaanActivity
import com.example.abiyyu_3tia.DetailActivity
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.data.DataForum
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.DukunganRequest
import com.example.abiyyu_3tia.data.model.Pertanyaan
import com.example.abiyyu_3tia.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PertanyaanAdapter
    private var forum: DataForum? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"
        val nama = sharedPref.getString("nama", username) ?: username
        val isAdmin = sharedPref.getString("role", "user") == "admin"

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "TanyaBareng"
        (requireActivity() as AppCompatActivity).supportActionBar?.subtitle =
            if (isAdmin) "Halo, $nama · Admin" else "Halo, $nama"

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_notification -> {
                        pindahTab(R.id.notifikasi)
                        true
                    }
                    R.id.action_profile -> {
                        pindahTab(R.id.profil)
                        true
                    }
                    R.id.action_create -> {
                        openForm()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        binding.btnTanya.setOnClickListener { openForm() }

        adapter = PertanyaanAdapter(
            currentUsername = username,
            isAdmin = isAdmin,
            onItemClick = { pertanyaan -> DetailActivity.buka(requireContext(), pertanyaan) },
            onEdit = { pertanyaan -> openForm(pertanyaan) },
            onDelete = { pertanyaan -> confirmDelete(pertanyaan) },
            onVote = { pertanyaan -> ubahDukungan(pertanyaan, username) }
        )
        binding.rvPertanyaan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPertanyaan.adapter = adapter

        binding.chipGroupSubject.setOnCheckedStateChangeListener { _, _ -> terapkanFilter() }

        binding.tabFeed.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = terapkanFilter()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.edtSearch.isFocusable = false
        binding.edtSearch.setOnClickListener { pindahTab(R.id.cari) }
    }

    // GET
    override fun onResume() {
        super.onResume()
        if (_binding != null) loadPertanyaan()
    }

    private fun loadPertanyaan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = DataForum.muat()
                if (_binding == null) return@launch
                forum = hasil
                terapkanFilter()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat pertanyaan", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun terapkanFilter() {
        val data = forum ?: return

        val chipId = binding.chipGroupSubject.checkedChipId
        val mapel = binding.root.findViewById<Chip>(chipId)?.text?.toString() ?: ""
        val semuaMapel = mapel == "" || mapel == getString(R.string.subject_all)
        val hanyaBelumTerjawab = binding.tabFeed.selectedTabPosition == 1

        val hasil = data.pertanyaan.filter { p ->
            val cocokMapel = semuaMapel || p.mapel == mapel
            val cocokTab = !hanyaBelumTerjawab || data.jumlahJawaban(p.id) == 0
            cocokMapel && cocokTab
        }

        adapter.updatePertanyaan(hasil, data)
        binding.layoutEmpty.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun ubahDukungan(pertanyaan: Pertanyaan, username: String) {
        val data = forum ?: return
        if (pertanyaan.username == username) {
            Toast.makeText(requireContext(), "Tidak bisa vote pertanyaan sendiri", Toast.LENGTH_SHORT).show()
            return
        }

        val sudahDukung = data.sudahDukung(pertanyaan.id, username)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                if (sudahDukung) {
                    RetrofitClient.dukunganService.hapusDukungan(
                        RetrofitClient.API_KEY, "eq.${pertanyaan.id}", "eq.$username"
                    )
                } else {
                    RetrofitClient.dukunganService.tambahDukungan(
                        RetrofitClient.API_KEY, DukunganRequest(pertanyaan.id, username)
                    )
                }
                if (_binding != null) loadPertanyaan()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Tanpa argumen = tambah (POST); dengan pertanyaan = edit (PATCH)
    private fun openForm(pertanyaan: Pertanyaan? = null) {
        val intent = Intent(requireContext(), BuatPertanyaanActivity::class.java)
        if (pertanyaan != null) {
            intent.putExtra("id", pertanyaan.id)
            intent.putExtra("mapel", pertanyaan.mapel)
            intent.putExtra("jenjang", pertanyaan.jenjang)
            intent.putExtra("judul", pertanyaan.judul)
            intent.putExtra("isi", pertanyaan.isi)
            intent.putExtra("foto", pertanyaan.fotoUrl)
        }
        startActivity(intent)
    }

    private fun confirmDelete(pertanyaan: Pertanyaan) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Hapus Pertanyaan")
            .setMessage("Hapus pertanyaan '${pertanyaan.judul}'? Semua jawabannya ikut terhapus.")
            .setNegativeButton("Batal", null)
            .setPositiveButton("Hapus") { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    try {
                        val response = RetrofitClient.pertanyaanService.deletePertanyaan(
                            RetrofitClient.API_KEY, "eq.${pertanyaan.id}"
                        )
                        if (_binding == null) return@launch
                        if (response.isSuccessful) {
                            loadPertanyaan()
                        } else {
                            Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        if (_binding != null) {
                            Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
            .show()
    }

    private fun pindahTab(menuId: Int) {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)
        bottomNav.selectedItemId = menuId
    }

    override fun onDestroyView() {
        binding.rvPertanyaan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
