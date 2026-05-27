package com.estacionamento.data.model

import com.google.firebase.Timestamp

data class Cliente(
    val id: String = "",
    val nome: String = "",
    val telefone: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

data class Carro(
    val id: String = "",
    val placa: String = "",
    val modelo: String = "",
    val cor: String = "",
    val clienteId: String = "",
    val vagaAtual: Int? = null,
    val horaEntrada: Timestamp? = null,
    val horaSaida: Timestamp? = null,
    val status: StatusCarro = StatusCarro.FORA
)

enum class StatusCarro {
    ESTACIONADO, FORA
}

data class Estacionamento(
    val totalVagas: Int = 0,
    val tarifaPorHora: Double = 0.0,
    val vagasOcupadas: Map<String, String> = emptyMap() // vaga -> placa
)
