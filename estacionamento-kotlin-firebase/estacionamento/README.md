# 🚗 Sistema de Gestão de Estacionamento
**Android · Kotlin · Firebase Auth · Cloud Firestore · MVVM**

---

## 📋 Pré-requisitos

- Android Studio Hedgehog (2023.1) ou superior
- JDK 17
- Conta no [Firebase Console](https://console.firebase.google.com/)

---

## 🔧 Setup do Firebase

1. Acesse o Firebase Console e crie um novo projeto.
2. Adicione um app Android com o package name: `com.estacionamento`
3. Baixe o arquivo `google-services.json` e coloque em:
   ```
   app/google-services.json
   ```
4. No console Firebase, ative:
   - **Authentication** → Método: Email/Senha
   - **Cloud Firestore** → Modo de teste (depois ajuste as regras)

### Regras do Firestore (regras básicas para teste):
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null;
    }
  }
}
```

### Inicializar configuração do estacionamento
Crie manualmente no Firestore o documento `config/estacionamento` com:
```json
{
  "totalVagas": 20,
  "tarifaPorHora": 10.0,
  "vagasOcupadas": {}
}
```
Ou implemente uma tela de configuração inicial no app.

---

## 🏗️ Estrutura do Projeto

```
app/src/main/java/com/estacionamento/
├── EstacionamentoApp.kt              ← @HiltAndroidApp
├── di/
│   └── AppModule.kt                  ← Provê FirebaseAuth, Firestore
├── data/
│   ├── model/
│   │   └── Models.kt                 ← Carro, Cliente, Estacionamento, StatusCarro
│   ├── remote/
│   │   └── FirestoreDataSource.kt    ← Acesso direto ao Firestore
│   └── repository/
│       ├── CarroRepository.kt        ← RF05–RF08, RF13
│       ├── EstacionamentoRepository.kt ← RF10–RF15
│       └── ClienteRepository.kt
├── ui/
│   ├── auth/
│   │   ├── AuthViewModel.kt          ← RF01–RF04
│   │   ├── SplashActivity.kt         ← RF04 (sessão persistente)
│   │   ├── LoginActivity.kt          ← RF01
│   │   └── CadastroActivity.kt       ← RF02
│   ├── home/
│   │   ├── HomeViewModel.kt
│   │   └── HomeActivity.kt           ← Dashboard + BottomNav
│   ├── carro/
│   │   ├── CarroViewModel.kt         ← RF05–RF08, RF13
│   │   ├── CadastrarCarroFragment.kt ← RF05
│   │   └── DetalhesCarroFragment.kt  ← RF06, RF07, RF08
│   └── estacionamento/
│       ├── GerenciarVagasFragment.kt ← RF10, RF14, RF15
│       ├── VagasAdapter.kt
│       ├── ClientesFragment.kt
│       └── ClientesAdapter.kt
└── util/
    ├── Resource.kt                   ← sealed class Success/Error/Loading
    └── Extensions.kt                 ← toBRL(), toFormattedString(), etc.
```

---

## 🗃️ Modelo de Dados Firestore

### `clientes/{uid}`
| Campo | Tipo |
|-------|------|
| nome | String |
| telefone | String |
| createdAt | Timestamp |

### `carros/{id}`
| Campo | Tipo |
|-------|------|
| placa | String (único) |
| modelo | String |
| cor | String |
| clienteId | String (ref) |
| vagaAtual | Int? |
| horaEntrada | Timestamp? |
| horaSaida | Timestamp? |
| status | "ESTACIONADO" \| "FORA" |

### `config/estacionamento`
| Campo | Tipo |
|-------|------|
| totalVagas | Int |
| tarifaPorHora | Double |
| vagasOcupadas | Map<String, String> |

---

## ✅ Requisitos Implementados

| ID | Requisito | Status |
|----|-----------|--------|
| RF01 | Login com Email/Senha | ✅ |
| RF02 | Cadastro cria conta Firebase + doc Firestore | ✅ |
| RF03 | Logout | ✅ |
| RF04 | Auth persistente (SplashActivity) | ✅ |
| RF05 | Cadastrar carro com validação de placa | ✅ |
| RF06 | Entrada no estacionamento (atomic batch) | ✅ |
| RF07 | Saída do estacionamento (atomic batch) | ✅ |
| RF08 | Calcular custo arredondado para cima | ✅ |
| RF10 | Listar carros estacionados (real-time) | ✅ |
| RF11 | Adicionar carro com validação de vaga | ✅ |
| RF12 | Remover carro da lista ativa | ✅ |
| RF13 | Buscar carro por placa | ✅ |
| RF14 | Verificar disponibilidade de vagas | ✅ |
| RF15 | Exibir vagas e carros ocupados | ✅ |

---

## 🚀 Como rodar

1. Clone o repositório
2. Adicione o `google-services.json` em `app/`
3. Abra no Android Studio
4. Sincronize o Gradle
5. Execute em um emulador ou dispositivo físico

---

## 📐 Arquitetura

```
View (Activity/Fragment)
    ↓ observa StateFlow
ViewModel
    ↓ chama
Repository
    ↓ abstrai
FirestoreDataSource
    ↓ persiste
Cloud Firestore
```

Injeção de dependência via **Hilt**. Reatividade com **StateFlow + Coroutines**.
