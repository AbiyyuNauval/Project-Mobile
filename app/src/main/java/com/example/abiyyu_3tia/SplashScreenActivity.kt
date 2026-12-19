package com.example.abiyyu_3tia

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.abiyyu_3tia.Tutorial.TutorialActivity
import com.example.abiyyu_3tia.databinding.ActivitySplashScreenBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySplashScreenBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySplashScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        lifecycleScope.launch {
            delay(2000)

            val appPref = getSharedPreferences("app_pref", MODE_PRIVATE)
            val sudahLihatTutorial = appPref.getBoolean("sudahLihatTutorial", false)

            val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
            var isLogin = sharedPref.getBoolean("isLogin", false)

            // "Ingat saya" tidak dicentang saat login -> sesi lama dihapus, user harus login lagi
            val ingatSaya = appPref.getBoolean("ingat_saya", true)
            if (isLogin && !ingatSaya) {
                sharedPref.edit().clear().apply()
                isLogin = false
            }

            val target = when {
                !sudahLihatTutorial -> TutorialActivity::class.java
                isLogin -> BaseActivity::class.java
                else -> LoginActivity::class.java
            }
            startActivity(Intent(this@SplashScreenActivity, target))
            finish()
        }

    }
}
