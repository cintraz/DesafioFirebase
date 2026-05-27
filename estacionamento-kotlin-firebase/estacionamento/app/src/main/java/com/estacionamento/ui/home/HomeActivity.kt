package com.estacionamento.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.estacionamento.R
import com.estacionamento.databinding.ActivityHomeBinding
import com.estacionamento.ui.auth.AuthViewModel
import com.estacionamento.ui.auth.LoginActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val authViewModel: AuthViewModel by viewModels()
    private val homeViewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupNavigation()
        observeState()

        binding.btnLogout.setOnClickListener {
            authViewModel.logout()
            startActivity(Intent(this, LoginActivity::class.java)
                .apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK })
        }
    }

    private fun setupNavigation() {
        val navHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        val navController = navHost.navController
        binding.bottomNav.setupWithNavController(navController)
    }

    private fun observeState() {
        lifecycleScope.launch {
            homeViewModel.uiState.collect { state ->
                binding.progressBar.isVisible = state.isLoading
                binding.tvTotalVagas.text = "Total: ${state.estacionamento.totalVagas}"
                binding.tvVagasLivres.text = "Livres: ${state.vagasDisponiveis}"
                binding.tvVagasOcupadas.text = "Ocupadas: ${state.carrosEstacionados.size}"
            }
        }
    }
}
