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
import com.example.abiyyu_3tia.databinding.ActivityLupaSandiBinding
import kotlinx.coroutines.launch

class LupaSandiActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLupaSandiBinding
    private var emailTerkirim = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLupaSandiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, maxOf(systemBars.bottom, ime.bottom))
            insets
        }

        binding.btnKirimKode.setOnClickListener { kirimKode() }
        binding.btnSimpanSandi.setOnClickListener { simpanSandiBaru() }
        binding.tvKembali.setOnClickListener { finish() }
    }

    private fun kirimKode() {
        val email = binding.edtEmail.text.toString().trim()
        binding.tilEmail.error = null
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Format email tidak valid"
            return
        }

        binding.btnKirimKode.isEnabled = false
        lifecycleScope.launch {
            try {
                val response = RetrofitClient.authService.kirimKodeReset(
                    RetrofitClient.API_KEY, mapOf("email" to email)
                )
                if (response.isSuccessful) {
                    emailTerkirim = email
                    binding.layoutReset.visibility = View.VISIBLE
                    binding.btnKirimKode.text = "Kirim Ulang Kode"
                    binding.tvPetunjuk.text = "Kode sudah dikirim ke $email. Cek juga folder Spam."
                } else {
                    val pesan = AkunHelper.pesanError(response.errorBody()?.string())
                    binding.tilEmail.error = pesan ?: "Gagal mengirim kode: ${response.code()}"
                }
            } catch (e: Exception) {
                Toast.makeText(this@LupaSandiActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnKirimKode.isEnabled = true
            }
        }
    }

    private fun simpanSandiBaru() {
        val kode = binding.edtKode.text.toString().trim()
        val sandiBaru = binding.edtSandiBaru.text.toString()
        val konfirmasi = binding.edtKonfirmasi.text.toString()

        binding.tilKode.error = null
        binding.tilSandiBaru.error = null
        binding.tilKonfirmasi.error = null

        if (kode.length < 6) {
            binding.tilKode.error = "Masukkan kode dari email"
            return
        }
        if (sandiBaru.length < 6) {
            binding.tilSandiBaru.error = "Kata sandi minimal 6 karakter"
            return
        }
        if (konfirmasi != sandiBaru) {
            binding.tilKonfirmasi.error = "Kata sandi tidak sama"
            return
        }

        binding.btnSimpanSandi.isEnabled = false
        lifecycleScope.launch {
            try {
                val verifikasi = RetrofitClient.authService.verifikasiKode(
                    RetrofitClient.API_KEY,
                    mapOf("type" to "recovery", "email" to emailTerkirim, "token" to kode)
                )
                val token = verifikasi.body()?.accessToken
                if (!verifikasi.isSuccessful || token == null) {
                    binding.tilKode.error = "Kode salah atau sudah kedaluwarsa"
                    return@launch
                }

                val response = RetrofitClient.authService.ubahSandi(
                    RetrofitClient.API_KEY, "Bearer $token", mapOf("password" to sandiBaru)
                )
                if (response.isSuccessful) {
                    Toast.makeText(this@LupaSandiActivity, "Kata sandi diganti, silakan masuk", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    val pesan = AkunHelper.pesanError(response.errorBody()?.string())
                    binding.tilSandiBaru.error = pesan ?: "Gagal: ${response.code()}"
                }
            } catch (e: Exception) {
                Toast.makeText(this@LupaSandiActivity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnSimpanSandi.isEnabled = true
            }
        }
    }
}
