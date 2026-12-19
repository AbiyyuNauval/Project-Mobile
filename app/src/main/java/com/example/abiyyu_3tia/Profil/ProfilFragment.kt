package com.example.abiyyu_3tia.Profil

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
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.abiyyu_3tia.DetailActivity
import com.example.abiyyu_3tia.Home.PertanyaanAdapter
import com.example.abiyyu_3tia.LoginActivity
import com.example.abiyyu_3tia.R
import com.example.abiyyu_3tia.Tutorial.TutorialActivity
import com.example.abiyyu_3tia.Laporan.LaporanActivity
import com.example.abiyyu_3tia.data.DataForum
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.AuthRequest
import com.example.abiyyu_3tia.data.model.Pertanyaan
import com.example.abiyyu_3tia.databinding.DialogEditProfilBinding
import com.example.abiyyu_3tia.databinding.DialogGantiSandiBinding
import com.example.abiyyu_3tia.databinding.FragmentProfilBinding
import com.google.android.material.button.MaterialButton
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.launch
import java.time.OffsetDateTime

class ProfilFragment : Fragment() {
    private var _binding: FragmentProfilBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: PertanyaanAdapter
    private var forum: DataForum? = null
    private var idDisimpan: Set<Long> = emptySet()
    private var username = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfilBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).setSupportActionBar(binding.toolbar)
        (requireActivity() as AppCompatActivity).supportActionBar?.title = "Profil Saya"

        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        username = sharedPref.getString("username", "Pengguna") ?: "Pengguna"
        val isAdmin = sharedPref.getString("role", "user") == "admin"
        tampilkanHeader()

        requireActivity().addMenuProvider(object : MenuProvider {
            override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                menuInflater.inflate(R.menu.profil_menu, menu)
                // Menu Daftar Laporan hanya terlihat oleh Admin
                menu.findItem(R.id.action_reports)?.isVisible = isAdmin
            }

            override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                return when (menuItem.itemId) {
                    R.id.action_edit_profile -> {
                        showEditProfil()
                        true
                    }
                    R.id.action_reports -> {
                        startActivity(Intent(requireContext(), LaporanActivity::class.java))
                        true
                    }
                    R.id.action_settings -> {
                        showPengaturan()
                        true
                    }
                    R.id.action_logout -> {
                        showLogoutDialog()
                        true
                    }
                    else -> false
                }
            }
        }, viewLifecycleOwner)

        adapter = PertanyaanAdapter(
            currentUsername = username,
            isAdmin = isAdmin,
            onItemClick = { pertanyaan -> DetailActivity.buka(requireContext(), pertanyaan) },
            tampilkanAksi = false
        )
        binding.rvProfil.layoutManager = LinearLayoutManager(requireContext())
        binding.rvProfil.adapter = adapter

        binding.tabProfil.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) = tampilkanDaftar()
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }

    override fun onResume() {
        super.onResume()
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val data = DataForum.muat()
                // id pertanyaan yang disimpan (bookmark) oleh user ini
                val simpanan = RetrofitClient.simpananService.getSimpanan(
                    RetrofitClient.API_KEY, "eq.$username"
                )
                if (_binding == null) return@launch
                forum = data
                idDisimpan = simpanan.map { it.pertanyaanId }.toSet()
                tampilkanStatistik()
                tampilkanDaftar()
            } catch (e: Exception) {
                if (_binding != null) {
                    Toast.makeText(requireContext(), "Gagal memuat profil", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun tampilkanHeader() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val nama = sharedPref.getString("nama", username) ?: username
        val jenjang = sharedPref.getString("jenjang", "") ?: ""
        val bio = sharedPref.getString("bio", "") ?: ""
        val isAdmin = sharedPref.getString("role", "user") == "admin"

        binding.tvName.text = nama
        binding.tvAvatar.text = nama.take(2).uppercase()
        binding.tvClass.text = listOf("@$username", jenjang, if (isAdmin) "Admin" else "")
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        binding.tvBio.text = bio.ifBlank { "Belum ada bio. Tambahkan lewat menu Edit Profil." }
    }

    private fun tampilkanStatistik() {
        val data = forum ?: return

        val pertanyaanSaya = data.pertanyaan.filter { it.username == username }
        val jawabanSaya = data.jawaban.filter { it.username == username }
        val idJawabanSaya = jawabanSaya.map { it.id }.toSet()
        val jumlahTerbaik = data.pertanyaan.count { it.jawabanTerbaikId in idJawabanSaya }

        binding.tvStatQuestions.text = pertanyaanSaya.size.toString()
        binding.tvStatAnswers.text = jawabanSaya.size.toString()
        binding.tvStatBest.text = jumlahTerbaik.toString()

        val poin = pertanyaanSaya.size * 5 + jawabanSaya.size * 10 + jumlahTerbaik * 25
        val level = poin / 100 + 1
        val sisa = poin % 100
        val namaLevel = listOf("Pemula", "Pelajar Aktif", "Penjelas Andal", "Mentor", "Pakar")
        binding.tvLevel.text = "Level $level · ${namaLevel[minOf(level - 1, namaLevel.lastIndex)]}"
        binding.tvPoints.text = "$poin poin"
        binding.progressLevel.max = 100
        binding.progressLevel.progress = sisa
        binding.tvProgressHint.text = "${100 - sisa} poin lagi menuju Level ${level + 1}"

        val hariAktif = (pertanyaanSaya.map { it.createdAt } + jawabanSaya.map { it.createdAt })
            .mapNotNull { tanggal(it) }
            .toSet()
            .size
        binding.badge1.alpha = if (jawabanSaya.isNotEmpty()) 1f else 0.35f
        binding.badge2.alpha = if (jumlahTerbaik >= 5) 1f else 0.35f
        binding.badge3.alpha = if (hariAktif >= 7) 1f else 0.35f
    }

    private fun tanggal(createdAt: String?): String? {
        if (createdAt == null) return null
        return try {
            OffsetDateTime.parse(createdAt).toLocalDate().toString()
        } catch (e: Exception) {
            null
        }
    }

    private fun tampilkanDaftar() {
        val data = forum ?: return

        val hasil: List<Pertanyaan>
        val pesanKosong: String
        when (binding.tabProfil.selectedTabPosition) {
            0 -> {
                hasil = data.pertanyaan.filter { it.username == username }
                pesanKosong = "Kamu belum membuat pertanyaan."
            }
            1 -> {
                val idDijawab = data.jawaban.filter { it.username == username }.map { it.pertanyaanId }.toSet()
                hasil = data.pertanyaan.filter { it.id in idDijawab }
                pesanKosong = "Kamu belum menjawab pertanyaan."
            }
            else -> {
                // Tab "Disimpan": pertanyaan yang id-nya ada di tabel simpanan milik user ini
                hasil = data.pertanyaan.filter { it.id in idDisimpan }
                pesanKosong = "Belum ada pertanyaan yang kamu simpan."
            }
        }

        adapter.updatePertanyaan(hasil, data)
        binding.tvProfilKosong.text = pesanKosong
        binding.tvProfilKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showEditProfil() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val dialogBinding = DialogEditProfilBinding.inflate(layoutInflater)
        dialogBinding.edtNama.setText(sharedPref.getString("nama", username))
        dialogBinding.edtBio.setText(sharedPref.getString("bio", ""))

        val jenjangSekarang = sharedPref.getString("jenjang", "SMA")
        val tombolJenjang = listOf(
            dialogBinding.btnLevelSd, dialogBinding.btnLevelSmp,
            dialogBinding.btnLevelSma, dialogBinding.btnLevelKuliah
        )
        val tombolAktif = tombolJenjang.firstOrNull { it.text.toString() == jenjangSekarang }
            ?: dialogBinding.btnLevelSma
        dialogBinding.toggleLevel.check(tombolAktif.id)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Edit Profil")
            .setView(dialogBinding.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val nama = dialogBinding.edtNama.text.toString().trim()
            val bio = dialogBinding.edtBio.text.toString().trim()
            val jenjang = dialogBinding.root
                .findViewById<MaterialButton>(dialogBinding.toggleLevel.checkedButtonId).text.toString()

            dialogBinding.tilNama.error = null
            dialogBinding.tilBio.error = null
            if (nama.isEmpty()) {
                dialogBinding.tilNama.error = "Nama wajib diisi"
                return@setOnClickListener
            }
            if (bio.length > 120) {
                dialogBinding.tilBio.error = "Bio maksimal 120 karakter"
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val response = RetrofitClient.penggunaService.updatePengguna(
                        RetrofitClient.API_KEY,
                        "eq.$username",
                        mapOf("nama" to nama, "bio" to bio, "jenjang" to jenjang)
                    )
                    if (response.isSuccessful) {
                        val editor = sharedPref.edit()
                        editor.putString("nama", nama)
                        editor.putString("bio", bio)
                        editor.putString("jenjang", jenjang)
                        editor.apply()
                        if (_binding != null) tampilkanHeader()
                        Toast.makeText(requireContext(), "Profil disimpan", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showPengaturan() {
        val pilihan = arrayOf("Ganti Kata Sandi", "Lihat Tutorial Lagi", "Tentang Aplikasi")
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Pengaturan")
            .setItems(pilihan) { _, which ->
                when (which) {
                    0 -> showGantiSandi()
                    1 -> {
                        val intent = Intent(requireContext(), TutorialActivity::class.java)
                        intent.putExtra("DARI_PENGATURAN", true)
                        startActivity(intent)
                    }
                    2 -> showTentang()
                }
            }
            .show()
    }

    private fun showGantiSandi() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val email = sharedPref.getString("email", "") ?: ""
        if (sharedPref.getString("metode", "email") == "google") {
            MaterialAlertDialogBuilder(requireContext())
                .setTitle("Ganti Kata Sandi")
                .setMessage(
                    "Kamu masuk dengan akun Google, jadi belum punya kata sandi TanyaBareng.\n\n" +
                    "Untuk membuat kata sandi, keluar dulu lalu pilih \"Lupa kata sandi?\" di layar Masuk."
                )
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val dialogBinding = DialogGantiSandiBinding.inflate(layoutInflater)
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Ganti Kata Sandi")
            .setView(dialogBinding.root)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .show()

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val lama = dialogBinding.edtSandiLama.text.toString()
            val baru = dialogBinding.edtSandiBaru.text.toString()
            val konfirmasi = dialogBinding.edtKonfirmasi.text.toString()

            dialogBinding.tilSandiLama.error = null
            dialogBinding.tilSandiBaru.error = null
            dialogBinding.tilKonfirmasi.error = null
            if (lama.isEmpty()) {
                dialogBinding.tilSandiLama.error = "Kata sandi lama wajib diisi"
                return@setOnClickListener
            }
            if (baru.length < 6) {
                dialogBinding.tilSandiBaru.error = "Kata sandi minimal 6 karakter"
                return@setOnClickListener
            }
            if (konfirmasi != baru) {
                dialogBinding.tilKonfirmasi.error = "Kata sandi tidak sama"
                return@setOnClickListener
            }

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    val masuk = RetrofitClient.authService.masuk(
                        RetrofitClient.API_KEY, AuthRequest(email = email, password = lama)
                    )
                    val token = masuk.body()?.accessToken
                    if (!masuk.isSuccessful || token == null) {
                        dialogBinding.tilSandiLama.error = "Kata sandi lama salah"
                        return@launch
                    }
                    val response = RetrofitClient.authService.ubahSandi(
                        RetrofitClient.API_KEY, "Bearer $token", mapOf("password" to baru)
                    )
                    if (response.isSuccessful) {
                        Toast.makeText(requireContext(), "Kata sandi diganti", Toast.LENGTH_SHORT).show()
                        dialog.dismiss()
                    } else {
                        Toast.makeText(requireContext(), "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Koneksi gagal", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showTentang() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Tentang TanyaBareng")
            .setMessage(
                "TanyaBareng versi 1.0\n" +
                "Forum tanya-jawab untuk pelajar.\n\n" +
                "Kelompok 14 · 3 TI A\n" +
                "Abiyyu Nauval Sugiarto (2455301002)\n" +
                "Dinda Zazkia Putri (2455301049)\n\n" +
                "Pemrograman Mobile · Politeknik Caltex Riau"
            )
            .setPositiveButton("OK", null)
            .show()
    }

    private fun showLogoutDialog() {
        val sharedPref = requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { dialog, _ ->
                sharedPref.edit().clear().apply()
                dialog.dismiss()
                val intent = Intent(requireContext(), LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .setCancelable(false)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
