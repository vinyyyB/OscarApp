package br.ufpr.oscarapp.model
// Usuário que o servidor devolve no login (sem senha).
data class Usuario(
    val id: Int,
    val nome: String,
    val login: String
)