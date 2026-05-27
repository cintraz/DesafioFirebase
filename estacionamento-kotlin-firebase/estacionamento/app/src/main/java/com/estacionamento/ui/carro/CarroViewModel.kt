package com.estacionamento.ui.carro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.estacionamento.data.model.Carro
import com.estacionamento.data.model.Cliente
import com.estacionamento.data.model.Estacionamento
import com.estacionamento.data.repository.CarroRepository
import com.estacionamento.data.repository.ClienteRepository
import com.estacionamento.data.repository.EstacionamentoRepository
import com.estacionamento.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CarroUiState(
    val carros: List<Carro> = emptyList(),
    val clientes: List<Cliente> = emptyList(),
    val estacionamento: Estacionamento = Estacionamento(),
    val isLoading: Boolean = false,
    val sucesso: String? = null,
    val erro: String? = null,
    val custoCalculado: Double? = null
)

@HiltViewModel
class CarroViewModel @Inject constructor(
    private val carroRepository: CarroRepository,
    private val clienteRepository: ClienteRepository,
    private val estacionamentoRepository: EstacionamentoRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CarroUiState())
    val uiState: StateFlow<CarroUiState> = _uiState

    init {
        observarDados()
    }

    private fun observarDados() {
        viewModelScope.launch {
            carroRepository.observarTodosCarros().collect { res ->
                when (res) {
                    is Resource.Success -> _uiState.value = _uiState.value.copy(carros = res.data)
                    is Resource.Error -> _uiState.value = _uiState.value.copy(erro = res.message)
                    Resource.Loading -> Unit
                }
            }
        }
        viewModelScope.launch {
            clienteRepository.observarClientes().collect { res ->
                if (res is Resource.Success)
                    _uiState.value = _uiState.value.copy(clientes = res.data)
            }
        }
        viewModelScope.launch {
            estacionamentoRepository.observarEstacionamento().collect { res ->
                if (res is Resource.Success)
                    _uiState.value = _uiState.value.copy(estacionamento = res.data)
            }
        }
    }

    // RF05: Cadastrar carro
    fun cadastrarCarro(placa: String, modelo: String, cor: String, clienteId: String) {
        if (placa.isBlank() || modelo.isBlank() || clienteId.isBlank()) {
            _uiState.value = _uiState.value.copy(erro = "Preencha todos os campos obrigatórios")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val carro = Carro(placa = placa.uppercase().trim(), modelo = modelo, cor = cor, clienteId = clienteId)
            when (val result = carroRepository.salvarCarro(carro)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false, sucesso = "Carro cadastrado com sucesso!")
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, erro = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    // RF06: Entrada no estacionamento
    fun registrarEntrada(carro: Carro, vaga: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val result = estacionamentoRepository.adicionarCarro(carro, _uiState.value.estacionamento, vaga)
            when (result) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false, sucesso = "Entrada registrada na vaga $vaga")
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, erro = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    // RF07: Saída do estacionamento
    fun registrarSaida(carro: Carro) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val result = carroRepository.sairDoEstacionamento(carro)) {
                is Resource.Success -> _uiState.value = _uiState.value.copy(
                    isLoading = false, sucesso = "Saída registrada!")
                is Resource.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false, erro = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    // RF08: Calcular custo
    fun calcularCusto(carro: Carro) {
        val tarifa = _uiState.value.estacionamento.tarifaPorHora
        when (val result = carroRepository.calcularCustoEstacionamento(carro, tarifa)) {
            is Resource.Success -> _uiState.value = _uiState.value.copy(custoCalculado = result.data)
            is Resource.Error -> _uiState.value = _uiState.value.copy(erro = result.message)
            Resource.Loading -> Unit
        }
    }

    // RF13: Buscar carro por placa
    fun buscarCarro(placa: String) {
        viewModelScope.launch {
            when (val result = carroRepository.buscarCarroPorPlaca(placa)) {
                is Resource.Success -> {
                    if (result.data == null) _uiState.value = _uiState.value.copy(erro = "Carro não encontrado")
                }
                is Resource.Error -> _uiState.value = _uiState.value.copy(erro = result.message)
                Resource.Loading -> Unit
            }
        }
    }

    fun limparMensagens() {
        _uiState.value = _uiState.value.copy(sucesso = null, erro = null, custoCalculado = null)
    }
}
