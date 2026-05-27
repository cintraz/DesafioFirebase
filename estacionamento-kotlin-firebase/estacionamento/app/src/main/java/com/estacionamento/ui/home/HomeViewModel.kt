package com.estacionamento.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estacionamento.data.model.Carro
import com.estacionamento.data.model.Estacionamento
import com.estacionamento.data.repository.CarroRepository
import com.estacionamento.data.repository.EstacionamentoRepository
import com.estacionamento.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val estacionamento: Estacionamento = Estacionamento(),
    val carrosEstacionados: List<Carro> = emptyList(),
    val vagasDisponiveis: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val carroRepository: CarroRepository,
    private val estacionamentoRepository: EstacionamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        observarDados()
    }

    private fun observarDados() {
        viewModelScope.launch {
            combine(
                estacionamentoRepository.observarEstacionamento(),
                carroRepository.observarCarrosEstacionados()
            ) { estRes, carrosRes ->
                val est = (estRes as? Resource.Success)?.data ?: Estacionamento()
                val carros = (carrosRes as? Resource.Success)?.data ?: emptyList()
                val erro = (estRes as? Resource.Error)?.message
                    ?: (carrosRes as? Resource.Error)?.message

                HomeUiState(
                    estacionamento = est,
                    carrosEstacionados = carros,
                    vagasDisponiveis = estacionamentoRepository.verificarDisponibilidade(est),
                    isLoading = false,
                    error = erro
                )
            }.collect { _uiState.value = it }
        }
    }
}
