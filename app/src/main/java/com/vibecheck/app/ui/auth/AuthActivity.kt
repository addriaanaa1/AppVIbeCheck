package com.vibecheck.app.ui.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.vibecheck.app.R
import com.vibecheck.app.data.repository.VibeRepository
import com.vibecheck.app.databinding.ActivityAuthBinding
import kotlinx.coroutines.launch

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private val repo = VibeRepository()

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                account.idToken?.let { token ->
                    lifecycleScope.launch {
                        try {
                            repo.loginWithGoogle(token)
                            setResult(Activity.RESULT_OK)
                            finish()
                        } catch (e: Exception) {
                            showError("Error Google: ${e.message}")
                        }
                    }
                }
            } catch (e: ApiException) {
                showError("Google sign-in falló: ${e.message}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()
        setupButtons()
    }

    private fun setupTabs() {
        binding.tabLogin.setOnClickListener {
            binding.tabLogin.isSelected    = true
            binding.tabRegister.isSelected = false
            binding.layoutLogin.visibility    = View.VISIBLE
            binding.layoutRegister.visibility = View.GONE
        }
        binding.tabRegister.setOnClickListener {
            binding.tabRegister.isSelected = true
            binding.tabLogin.isSelected    = false
            binding.layoutRegister.visibility = View.VISIBLE
            binding.layoutLogin.visibility    = View.GONE
        }
    }

    private fun setupButtons() {
        // Google
        binding.btnGoogle.setOnClickListener { launchGoogleSignIn() }

        // Email login
        binding.btnLogin.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val pass  = binding.etLoginPass.text.toString()
            if (email.isEmpty() || pass.isEmpty()) { showError("Completa los campos"); return@setOnClickListener }
            setLoading(true)
            lifecycleScope.launch {
                try {
                    repo.loginWithEmail(email, pass)
                    setResult(Activity.RESULT_OK)
                    finish()
                } catch (e: Exception) {
                    showError("Error: ${e.message}")
                } finally { setLoading(false) }
            }
        }

        // Register
        binding.btnRegister.setOnClickListener {
            val name  = binding.etRegName.text.toString().trim()
            val email = binding.etRegEmail.text.toString().trim()
            val pass  = binding.etRegPass.text.toString()
            if (name.isEmpty() || email.isEmpty() || pass.length < 6) {
                showError("Completa todos los campos (mínimo 6 caracteres)")
                return@setOnClickListener
            }
            setLoading(true)
            lifecycleScope.launch {
                try {
                    repo.registerWithEmail(name, email, pass)
                    setResult(Activity.RESULT_OK)
                    finish()
                } catch (e: Exception) {
                    showError("Error: ${e.message}")
                } finally { setLoading(false) }
            }
        }

        binding.btnClose.setOnClickListener { finish() }
    }

    private fun launchGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        val client = GoogleSignIn.getClient(this, gso)
        googleSignInLauncher.launch(client.signInIntent)
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        binding.btnLogin.isEnabled    = !loading
        binding.btnRegister.isEnabled = !loading
    }

    private fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
    }
}
