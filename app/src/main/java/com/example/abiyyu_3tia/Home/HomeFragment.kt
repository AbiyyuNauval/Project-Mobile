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
import com.example.abiyyu_3tia.data.AppDatabase
import com.example.abiyyu_3tia.data.entity.PertanyaanEntity
import com.example.abiyyu_3tia.databinding.FragmentHomeBinding
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: AppDatabase
    private lateinit var adapter: PertanyaanAdapter
    private val pertanyaanList = mutableListOf<PertanyaanEntity>()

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
        val username = sharedPref.getString("username", "Pengguna")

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
                        startActivity(Intent(requireContext(), BuatPertanyaanActivity::class.java))
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner, Lifecycle.State.RESUMED)

        binding.btnTanya.setOnClickListener {
            startActivity(Intent(requireContext(), BuatPertanyaanActivity::class.java))
        }

        db = AppDatabase.getInstance(requireContext())
        adapter = PertanyaanAdapter(
            pertanyaanList,
            onItemClick = { selected -> bukaDetail(selected) },
            onDelete = { selected -> deletePertanyaan(selected) }
        )
        binding.rvPertanyaan.layoutManager = LinearLayoutManager(requireContext())
        binding.rvPertanyaan.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (_binding != null) fetchPertanyaan()
    }

    private fun fetchPertanyaan() {
        viewLifecycleOwner.lifecycleScope.launch {
            val result = db.pertanyaanDao().getAll()
            pertanyaanList.clear()
            pertanyaanList.addAll(result)
            adapter.notifyDataSetChanged()
            binding.layoutEmpty.visibility = if (pertanyaanList.isEmpty()) View.VISIBLE else View.GONE
        }
    }

    private fun deletePertanyaan(pertanyaan: PertanyaanEntity) {
        viewLifecycleOwner.lifecycleScope.launch {
            db.pertanyaanDao().delete(pertanyaan)
            fetchPertanyaan()
        }
    }

    private fun pindahTab(menuId: Int) {
        val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_nav_view)
        bottomNav.selectedItemId = menuId
    }

    private fun bukaDetail(data: PertanyaanEntity) {
        val (warnaBg, warnaTeks) = PertanyaanAdapter.warnaMapel(requireContext(), data.mapel)
        val intent = Intent(requireContext(), DetailActivity::class.java)
        intent.putExtra("EXTRA_USER", data.username)
        intent.putExtra("EXTRA_META", data.jenjang)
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
