package com.vibecheck.app.ui.splash

import android.content.Intent
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuth
import com.vibecheck.app.R
import com.vibecheck.app.databinding.ActivitySplashBinding
import com.vibecheck.app.ui.auth.AuthActivity
import com.vibecheck.app.ui.map.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animación de entrada
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        binding.splashCard.startAnimation(fadeIn)

        binding.btnExplore.setOnClickListener {
            navigateNext()
        }

        // Auto-navegar después de 4 segundos si no interactúa
        lifecycleScope.launch {
            delay(4000)
            if (!isFinishing) navigateNext()
        }
    }

    private fun navigateNext() {
        val user = FirebaseAuth.getInstance().currentUser
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }
}
