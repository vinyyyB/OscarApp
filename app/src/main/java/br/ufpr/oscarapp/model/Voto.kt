package br.ufpr.oscarapp.model
// Dados enviados no POST /api/votos
data class VotoRequest(
    val usuarioId: Int,
    val token: Int,
    val filme: Filme,
    val diretor: Diretor
)

// Resposta padrão do servidor (sucesso + mensagem)
data class RespostaServidor(
    val sucesso: Boolean,
    val mensagem: String
)