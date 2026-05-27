package com.estacionamento.data.remote

import com.estacionamento.data.model.Carro
import com.estacionamento.data.model.Cliente
import com.estacionamento.data.model.Estacionamento
import com.estacionamento.data.model.StatusCarro
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.toObject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    companion object {
        const val COL_CLIENTES = "clientes"
        const val COL_CARROS = "carros"
        const val DOC_ESTACIONAMENTO = "estacionamento"
        const val COL_CONFIG = "config"
    }

    // ─── CLIENTES ────────────────────────────────────────────────────────────

    suspend fun salvarCliente(cliente: Cliente) {
        val docId = cliente.id.ifEmpty {
            firestore.collection(COL_CLIENTES).document().id
        }
        firestore.collection(COL_CLIENTES).document(docId)
            .set(cliente.copy(id = docId))
            .await()
    }

    fun observarClientes(): Flow<List<Cliente>> = callbackFlow {
        val listener = firestore.collection(COL_CLIENTES)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val lista = snapshot?.documents?.mapNotNull { doc ->
                    doc.toObject<Cliente>()?.copy(id = doc.id)
                } ?: emptyList()
                trySend(lista)
            }
        awaitClose { listener.remove() }
    }

    // ─── CARROS ───────────────────────────────────────────────────────────────

    suspend fun salvarCarro(carro: Carro): String {
        val docId = carro.id.ifEmpty {
            firestore.collection(COL_CARROS).document().id
        }
        firestore.collection(COL_CARROS).document(docId)
            .set(carroToMap(carro.copy(id = docId)))
            .await()
        return docId
    }

    suspend fun buscarCarroPorPlaca(placa: String): Carro? {
        val snapshot = firestore.collection(COL_CARROS)
            .whereEqualTo("placa", placa)
            .get()
            .await()
        return snapshot.documents.firstOrNull()?.let { doc ->
            mapToCarro(doc.data ?: return null, doc.id)
        }
    }

    fun observarCarrosEstacionados(): Flow<List<Carro>> = callbackFlow {
        val listener = firestore.collection(COL_CARROS)
            .whereEqualTo("status", StatusCarro.ESTACIONADO.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val lista = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { mapToCarro(it, doc.id) }
                } ?: emptyList()
                trySend(lista)
            }
        awaitClose { listener.remove() }
    }

    fun observarTodosCarros(): Flow<List<Carro>> = callbackFlow {
        val listener = firestore.collection(COL_CARROS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val lista = snapshot?.documents?.mapNotNull { doc ->
                    doc.data?.let { mapToCarro(it, doc.id) }
                } ?: emptyList()
                trySend(lista)
            }
        awaitClose { listener.remove() }
    }

    suspend fun entrarNoEstacionamento(carroId: String, vaga: Int, placa: String) {
        val batch = firestore.batch()

        // Atualiza o carro
        val carroRef = firestore.collection(COL_CARROS).document(carroId)
        batch.update(carroRef, mapOf(
            "vagaAtual" to vaga,
            "horaEntrada" to Timestamp.now(),
            "horaSaida" to null,
            "status" to StatusCarro.ESTACIONADO.name
        ))

        // Atualiza o mapa de vagas ocupadas
        val estRef = firestore.collection(COL_CONFIG).document(DOC_ESTACIONAMENTO)
        batch.update(estRef, mapOf("vagasOcupadas.$vaga" to placa))

        batch.commit().await()
    }

    suspend fun sairDoEstacionamento(carroId: String, vaga: Int) {
        val batch = firestore.batch()

        val carroRef = firestore.collection(COL_CARROS).document(carroId)
        batch.update(carroRef, mapOf(
            "vagaAtual" to null,
            "horaSaida" to Timestamp.now(),
            "status" to StatusCarro.FORA.name
        ))

        val estRef = firestore.collection(COL_CONFIG).document(DOC_ESTACIONAMENTO)
        batch.update(estRef, mapOf("vagasOcupadas.$vaga" to com.google.firebase.firestore.FieldValue.delete()))

        batch.commit().await()
    }

    // ─── ESTACIONAMENTO ───────────────────────────────────────────────────────

    fun observarEstacionamento(): Flow<Estacionamento> = callbackFlow {
        val listener = firestore.collection(COL_CONFIG)
            .document(DOC_ESTACIONAMENTO)
            .addSnapshotListener { snapshot, error ->
                if (error != null) { close(error); return@addSnapshotListener }
                val est = snapshot?.data?.let { mapToEstacionamento(it) } ?: Estacionamento()
                trySend(est)
            }
        awaitClose { listener.remove() }
    }

    suspend fun inicializarEstacionamento(totalVagas: Int, tarifa: Double) {
        firestore.collection(COL_CONFIG).document(DOC_ESTACIONAMENTO)
            .set(mapOf(
                "totalVagas" to totalVagas,
                "tarifaPorHora" to tarifa,
                "vagasOcupadas" to emptyMap<String, String>()
            )).await()
    }

    // ─── HELPERS ─────────────────────────────────────────────────────────────

    private fun carroToMap(carro: Carro): Map<String, Any?> = mapOf(
        "id" to carro.id,
        "placa" to carro.placa,
        "modelo" to carro.modelo,
        "cor" to carro.cor,
        "clienteId" to carro.clienteId,
        "vagaAtual" to carro.vagaAtual,
        "horaEntrada" to carro.horaEntrada,
        "horaSaida" to carro.horaSaida,
        "status" to carro.status.name
    )

    private fun mapToCarro(data: Map<String, Any?>, id: String): Carro = Carro(
        id = id,
        placa = data["placa"] as? String ?: "",
        modelo = data["modelo"] as? String ?: "",
        cor = data["cor"] as? String ?: "",
        clienteId = data["clienteId"] as? String ?: "",
        vagaAtual = (data["vagaAtual"] as? Long)?.toInt(),
        horaEntrada = data["horaEntrada"] as? Timestamp,
        horaSaida = data["horaSaida"] as? Timestamp,
        status = try { StatusCarro.valueOf(data["status"] as? String ?: "FORA") } catch (e: Exception) { StatusCarro.FORA }
    )

    private fun mapToEstacionamento(data: Map<String, Any?>): Estacionamento = Estacionamento(
        totalVagas = (data["totalVagas"] as? Long)?.toInt() ?: 0,
        tarifaPorHora = (data["tarifaPorHora"] as? Double) ?: 0.0,
        vagasOcupadas = (data["vagasOcupadas"] as? Map<*, *>)
            ?.mapKeys { it.key.toString() }
            ?.mapValues { it.value.toString() }
            ?: emptyMap()
    )
}
