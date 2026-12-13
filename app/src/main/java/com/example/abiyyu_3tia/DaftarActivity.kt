package com.example.abiyyu_3tia

import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.abiyyu_3tia.data.AkunHelper
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.AuthRequest
import com.example.abiyyu_3tia.data.model.Pengguna
import com.example.abiyyu_3tia.databinding.ActivityDaftarBinding
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class DaftarActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDaftarBinding

    private var authIdGoogle: String? = null
    private var emailGoogle = ""
    private var metode = "email"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDaftarBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, maxOf(systemBars.bottom, ime.bottom))
            insets
        }

        authIdGoogle = intent.getStringExtra("AUTH_ID")
        if (authIdGoogle != null) aturModeLengkapiProfil()

        binding.btnDaftar.setOnClickListener { prosesDaftar() }
        binding.btnDaftarGoogle.setOnClickListener {
            lifecycleScope.launch { AkunHelper.masukGoogle(this@DaftarActivity) }
        }
        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun aturModeLengkapiProfil() {
        emailGoogle = intent.getStringExtra("EMAIL") ?: ""
        metode = intent.getStringExtra("METODE") ?: "google"

        binding.tvDaftarTitle.text = "Lengkapi Profil"
        binding.tvDaftarSubtitle.text = "Satu langkah lagi. Pilih username dan jenjangmu."
        binding.edtNama.setText(intent.getStringExtra("NAMA"))
        binding.btnDaftar.text = "Simpan"

        val disembunyikan = listOf(
            binding.tvLabelEmail, binding.tilEmail,
            binding.tvLabelPassword, binding.tilPassword,
            binding.tvLabelKonfirmasi, binding.tilKonfirmasi,
            binding.btnDaftarGoogle, binding.tvHaveAccount, binding.tvLogin
        )
        for (view in disembunyikan) view.visibility = View.GONE
    }

    private fun prosesDaftar() {
        val lengkapiProfil = authIdGoogle != null
        val nama = binding.edtNama.text.toString().trim()
        val username = binding.edtUsername.text.toString().trim()
        val email = binding.edtEmail.text.toString().trim()
        val password = binding.edtPassword.text.toString()
        val konfirmasi = binding.edtKonfirmasi.text.toString()

        binding.tilNama.error = null
        binding.tilUsername.error = null
        binding.tilEmail.error = null
        binding.tilPassword.error = null
        binding.tilKonfirmasi.error = null

        var valid = true
        if (nama.isEmpty()) {
            binding.tilNama.error = "Nama wajib diisi"
            valid = false
        }
        if (!username.matches(Regex("^[A-Za-z0-9_.]{4,20}$"))) {
            binding.tilUsername.error = "4-20 karakter, hanya huruf, angka, titik, atau garis bawah"
            valid = false
        }
        if (!lengkapiProfil) {
            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                binding.tilEmail.error = "Format email tidak valid"
                valid = false
            }
            if (password.length < 6) {
                binding.tilPassword.error = "Kata sandi minimal 6 karakter"
                valid = false
            }
            if (konfirmasi != password) {
                binding.tilKonfirmasi.error = "Kata sandi tidak sama"
                valid = false
            }
        }
        if (!valid) return

        val jenjang = findViewById<MaterialButton>(binding.toggleLevel.checkedButtonId).text.toString()

        binding.btnDaftar.isEnabled = false
        lifecycleScope.launch {
            try {
                val sudahAda = RetrofitClient.penggunaService.cariPengguna(
                    RetrofitClient.API_KEY, "eq.$username"
                )
                if (sudahAda.isNotEmpty()) {
                    binding.tilUsername.error = "Username sudah dipakai"
                    return@launch
                }

                var authId = authIdGoogle
                var emailAkun = emailGoogle
                if (!lengkapiProfil) {
                    val response = RetrofitClient.authService.daftar(
                        RetrofitClient.API_KEY,
                        AuthRequest(email = email, password = password)
                    )
                    val sesi = response.body()
                    if (!response.isSuccessful || sesi == null) {
                        val pesan = AkunHelper.pesanError(response.errorBody()?.string())
                        binding.tilEmail.error = pesan ?: "Gagal daftar: ${response.code()}"
                        return@launch
                    }
                    authId = sesi.user?.id ?: sesi.id
                    emailAkun = email
                }
                if (authId == null) {
                    Toast.makeText(this@DaftarActivity, "Gagal membuat akun", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                val body = mapOf(
                    "auth_id" to authId,
                    "email" to emailAkun,
                    "username" to username,
                    "nama" to nama,
                    "jenjang" to jenjang
                )
                val response = RetrofitClient.penggunaService.daftar(RetrofitClient.API_KEY, body)

                if (response.isSuccessful) {
                    if (lengkapiProfil) {
                        val pengguna = Pengguna(0, username, nama, jenjang, "user", "", authId, emailAkun)
                        AkunHelper.simpanSesi(this@DaftarActivity, pengguna, metode)
                        AkunHelper.bukaBeranda(this@DaftarActivity)
                    } else {
                        Toast.makeText(this@DaftarActivity, "Akun berhasil dibuat, silakan masuk", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                } else if (response.code() == 409) {
                    binding.tilUsername.error = "Username sudah dipakai"
                } else {
                    Toast.makeText(this@DaftarActivity, "Gagal: ${response.code()}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@DaftarActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnDaftar.isEnabled = true
            }
        }
    }
}
