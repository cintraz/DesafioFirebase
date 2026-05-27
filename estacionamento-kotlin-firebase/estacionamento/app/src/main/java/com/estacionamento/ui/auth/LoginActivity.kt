package com.estacionamento.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.estacionamento.databinding.ActivityLoginBinding
import com.estacionamento.ui.home.HomeActivity
import com.estacionamento.util.Resource
import com.estacionamento.util.showSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.btnEntrar.setOnClickListener {
            val email = binding.etEmail.text.toString()
            val senha = binding.etSenha.text.toString()
            viewModel.login(email, senha)
        }

        binding.tvCadastrar.setOnClickListener {
            startActivity(Intent(this, CadastroActivity::class.java))
        }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.authState.collect { state ->
                binding.progressBar.isVisible = state is Resource.Loading && state != Resource.Loading
                when (state) {
                    is Resource.Loading -> Unit
                    is Resource.Success -> {
                        startActivity(Intent(this@LoginActivity, HomeActivity::class.java))
                        finish()
                    }
                    is Resource.Error -> {
                        binding.root.showSnackbar(state.message)
                        viewModel.resetState()
                    }
                }
            }
        }
    }
}
