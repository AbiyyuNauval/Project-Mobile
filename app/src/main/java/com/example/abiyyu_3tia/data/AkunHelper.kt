package com.example.abiyyu_3tia.data

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.example.abiyyu_3tia.BaseActivity
import com.example.abiyyu_3tia.DaftarActivity
import com.example.abiyyu_3tia.data.api.RetrofitClient
import com.example.abiyyu_3tia.data.model.IdTokenRequest
import com.example.abiyyu_3tia.data.model.Pengguna
import com.example.abiyyu_3tia.data.model.SesiAuth
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import java.util.UUID

object AkunHelper {

    const val WEB_CLIENT_ID = "683315368075-h747pr0isrf329c0m1ifg829c2o2a5f5.apps.googleusercontent.com"

    suspend fun masukGoogle(activity: Activity) {
        val rawNonce = UUID.randomUUID().toString()
        val option = GetSignInWithGoogleOption.Builder(WEB_CLIENT_ID)
            .setNonce(PasswordUtil.hash(rawNonce))
            .build()
        val request = GetCredentialRequest.Builder()
            .addCredentialOption(option)
            .build()

        val credential = try {
            CredentialManager.create(activity).getCredential(activity, request).credential
        } catch (e: GetCredentialCancellationException) {
            return
        } catch (e: GetCredentialException) {
            Toast.makeText(activity, "Login Google gagal: ${e.message}", Toast.LENGTH_LONG).show()
            return
        }

        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            Toast.makeText(activity, "Akun Google tidak dikenali", Toast.LENGTH_SHORT).show()
            return
        }
        val google = GoogleIdTokenCredential.createFrom(credential.data)

        try {
            val response = RetrofitClient.authService.masukGoogle(
                RetrofitClient.API_KEY,
                IdTokenRequest(provider = "google", idToken = google.idToken, nonce = rawNonce)
            )
            val sesi = response.body()
            if (!response.isSuccessful || sesi == null) {
                val pesan = pesanError(response.errorBody()?.string()) ?: "Gagal: ${response.code()}"
                Toast.makeText(activity, pesan, Toast.LENGTH_LONG).show()
                return
            }
            lanjutSetelahLogin(activity, sesi, "google", google.displayName ?: "")
        } catch (e: Exception) {
            Toast.makeText(activity, "Koneksi gagal", Toast.LENGTH_SHORT).show()
        }
    }

    suspend fun lanjutSetelahLogin(activity: Activity, sesi: SesiAuth, metode: String, namaAwal: String) {
        val user = sesi.user ?: return
        val profil = RetrofitClient.penggunaService.cariByAuthId(RetrofitClient.API_KEY, "eq.${user.id}")

        if (profil.isEmpty()) {
            val intent = Intent(activity, DaftarActivity::class.java)
            intent.putExtra("AUTH_ID", user.id)
            intent.putExtra("EMAIL", user.email ?: "")
            intent.putExtra("NAMA", namaAwal)
            intent.putExtra("METODE", metode)
            activity.startActivity(intent)
        } else {
            simpanSesi(activity, profil[0], metode)
            bukaBeranda(activity)
        }
    }

    fun simpanSesi(context: Context, pengguna: Pengguna, metode: String) {
        val sharedPref = context.getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val editor = sharedPref.edit()
        editor.putBoolean("isLogin", true)
        editor.putString("username", pengguna.username)
        editor.putString("nama", pengguna.nama)
        editor.putString("jenjang", pengguna.jenjang)
        editor.putString("role", pengguna.role)
        editor.putString("bio", pengguna.bio ?: "")
        editor.putString("email", pengguna.email ?: "")
        editor.putString("metode", metode)
        editor.apply()
    }

    fun bukaBeranda(activity: Activity) {
        val intent = Intent(activity, BaseActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        activity.startActivity(intent)
    }

    fun pesanError(body: String?): String? {
        if (body == null) return null
        return when {
            "invalid_credentials" in body -> "Email/username atau kata sandi salah"
            "user_already_exists" in body || "email_exists" in body -> "Email sudah terdaftar"
            "weak_password" in body -> "Kata sandi terlalu lemah, minimal 6 karakter"
            "over_email_send_rate_limit" in body -> "Batas kirim email tercapai. Coba lagi nanti"
            "email_address_not_authorized" in body -> "Email ini belum diizinkan menerima email dari Supabase"
            "otp_expired" in body -> "Kode salah atau sudah kedaluwarsa"
            "validation_failed" in body -> "Format email tidak valid"
            else -> null
        }
    }
}
