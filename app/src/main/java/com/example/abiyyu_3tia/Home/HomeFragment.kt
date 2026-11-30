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
import com.example.abiyyu_3tia.Tutorial.TutorialActivity
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.Pertanyaan
import com.example.abiyyu_3tia.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PertanyaanAdapter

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

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "TanyaBareng"
        (requireActivity() as AppCompatActivity).supportActionBar?.subtitle = "Halo, $username"

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.main_menu, menu)
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_tutorial -> {
                        startActivity(Intent(requireContext(), TutorialActivity::class.java))
                        true
                    }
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
            onItemClick = { pertanyaan -> bukaDetail(pertanyaan) },
            onEdit = { pertanyaan -> openForm(pertanyaan) },
            onDelete = { pertanyaan -> confirmDelete(pertanyaan) }
        )
        binding.rvPertanyaan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPertanyaan.adapter = adapter
    }

    // GET
    override fun onResume() {
        super.onResume()
        if (_binding != null) loadPertanyaan()
    }

    private fun loadPertanyaan() {
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = RetrofitClient.pertanyaanService.getPertanyaan(RetrofitClient.API_KEY)
                if (_binding == null) return@launch
                adapter.updatePertanyaan(hasil)
                binding.layoutEmpty.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat pertanyaan", Toast.LENGTH_SHORT).show()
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

    private fun bukaDetail(data: Pertanyaan) {
        val (warnaBg, warnaTeks) = PertanyaanAdapter.warnaMapel(requireContext(), data.mapel)
        val intent = Intent(requireContext(), DetailActivity::class.java)
        intent.putExtra("EXTRA_ID", data.id)
        intent.putExtra("EXTRA_USER", data.username)
        intent.putExtra("EXTRA_META", "${data.jenjang} · ${PertanyaanAdapter.waktuRelatif(data.createdAt)}")
        intent.putExtra("EXTRA_SUBJECT", data.mapel)
        intent.putExtra("EXTRA_SUBJECT_BG", warnaBg)
        intent.putExtra("EXTRA_SUBJECT_COLOR", warnaTeks)
        intent.putExtra("EXTRA_TITLE", data.judul)
        intent.putExtra("EXTRA_DESC", data.isi)
        intent.putExtra("EXTRA_VOTES", 0)
        intent.putExtra("EXTRA_ANSWERS", 0)
        intent.putExtra("EXTRA_FOTO", false)
        startActivity(intent)
    }

    override fun onDestroyView() {
        binding.rvPertanyaan.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
