package com.estacionamento.ui.estacionamento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.estacionamento.databinding.FragmentGerenciarVagasBinding
import com.estacionamento.ui.home.HomeViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class GerenciarVagasFragment : Fragment() {

    private var _binding: FragmentGerenciarVagasBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentGerenciarVagasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = VagasAdapter { placa ->
            // Navega para detalhes do carro ao tocar na vaga
            // A navegação precisa do carroId, que pode ser buscado pela placa
        }

        binding.rvVagas.layoutManager = GridLayoutManager(requireContext(), 4)
        binding.rvVagas.adapter = adapter

        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                val est = state.estacionamento
                val itens = (1..est.totalVagas).map { vaga ->
                    val placa = est.vagasOcupadas[vaga.toString()]
                    VagaItem(vaga = vaga, placa = placa, ocupada = placa != null)
                }
                adapter.submitList(itens)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
