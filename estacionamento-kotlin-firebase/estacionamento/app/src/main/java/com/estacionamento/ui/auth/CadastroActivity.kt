package com.estacionamento.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.estacionamento.databinding.ActivityCadastroBinding
import com.estacionamento.ui.home.HomeActivity
import com.estacionamento.util.Resource
import com.estacionamento.util.showSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class CadastroActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCadastroBinding
    private val viewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCadastroBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeState()
    }

    private fun setupListeners() {
        binding.btnCadastrar.setOnClickListener {
            viewModel.cadastrar(
                nome = binding.etNome.text.toString(),
                email = binding.etEmail.text.toString(),
                senha = binding.etSenha.text.toString(),
                telefone = binding.etTelefone.text.toString()
            )
        }

        binding.tvVoltar.setOnClickListener { finish() }
    }

    private fun observeState() {
        lifecycleScope.launch {
            viewModel.authState.collect { state ->
                binding.progressBar.isVisible = state is Resource.Loading
                when (state) {
                    is Resource.Loading -> Unit
                    is Resource.Success -> {
                        startActivity(Intent(this@CadastroActivity, HomeActivity::class.java)
                            .apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK })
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
