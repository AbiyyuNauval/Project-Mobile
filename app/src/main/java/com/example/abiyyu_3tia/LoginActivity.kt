package com.example.abiyyu_3tia

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.abiyyu_3tia.data.AkunHelper
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.AuthRequest
import com.example.abiyyu_3tia.databinding.ActivityLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Ingat saya: isi otomatis email/username yang terakhir dipakai
        val appPref = getSharedPreferences("app_pref", MODE_PRIVATE)
        binding.checkBox.isChecked = appPref.getBoolean("ingat_saya", true)
        binding.edtUsername.setText(appPref.getString("login_terakhir", ""))

        binding.btnLogin.setOnClickListener { prosesLogin() }

        binding.btnLoginGoogle.setOnClickListener {
            simpanPilihanIngat("")
            lifecycleScope.launch { AkunHelper.masukGoogle(this@LoginActivity) }
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, LupaSandiActivity::class.java))
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, DaftarActivity::class.java))
        }
    }

    private fun prosesLogin() {
        val masukan = binding.edtUsername.text.toString().trim()
        val password = binding.edtPassword.text.toString()

        binding.tilUsername.error = null
        binding.tilPassword.error = null

        if (masukan.isEmpty()) {
            binding.tilUsername.error = "Email atau username wajib diisi"
            return
        }
        if (password.isEmpty()) {
            binding.tilPassword.error = "Kata sandi wajib diisi"
            return
        }

        binding.btnLogin.isEnabled = false
        lifecycleScope.launch {
            try {
                val email = if (masukan.contains("@")) {
                    masukan
                } else {
                    val hasil = RetrofitClient.penggunaService.cariPengguna(RetrofitClient.API_KEY, "eq.$masukan")
                    hasil.firstOrNull()?.email
                }

                if (email.isNullOrBlank()) {
                    tampilkanGagal("Email/username atau kata sandi salah")
                    return@launch
                }

                val response = RetrofitClient.authService.masuk(
                    RetrofitClient.API_KEY,
                    AuthRequest(email = email, password = password)
                )
                val sesi = response.body()
                if (!response.isSuccessful || sesi == null) {
                    val pesan = AkunHelper.pesanError(response.errorBody()?.string())
                    tampilkanGagal(pesan ?: "Email/username atau kata sandi salah")
                    return@launch
                }

                simpanPilihanIngat(masukan)
                AkunHelper.lanjutSetelahLogin(this@LoginActivity, sesi, "email", "")
            } catch (e: Exception) {
                tampilkanGagal("Koneksi gagal, periksa internet")
            } finally {
                binding.btnLogin.isEnabled = true
            }
        }
    }

    // Disimpan di "app_pref" (bukan "user_pref") supaya tidak ikut terhapus saat logout.
    // Dicentang   -> tetap login saat aplikasi dibuka lagi + email/username diingat.
    // Tidak dicentang -> saat aplikasi dibuka lagi, SplashScreen mengarahkan ke Login.
    private fun simpanPilihanIngat(masukan: String) {
        val ingat = binding.checkBox.isChecked
        val editor = getSharedPreferences("app_pref", MODE_PRIVATE).edit()
        editor.putBoolean("ingat_saya", ingat)
        if (ingat && masukan.isNotEmpty()) {
            editor.putString("login_terakhir", masukan)
        } else if (!ingat) {
            editor.remove("login_terakhir")
        }
        editor.apply()
    }

    private fun tampilkanGagal(pesan: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Login Gagal")
            .setMessage(pesan)
            .setPositiveButton("OK") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}
