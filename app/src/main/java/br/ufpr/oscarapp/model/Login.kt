package br.ufpr.oscarapp.model
// Dados enviados no POST /api/login
data class LoginRequest(
    val login: String,
    val senha: String
)
// Voto já salvo no servidor (vem no login de quem já votou)
data class VotoSalvo(
    val filme: Filme,
    val diretor: Diretor
)
// Resposta do login
data class LoginResponse(
    val sucesso: Boolean,
    val mensagem: String,
    val usuario: Usuario?,
    val token: Int?,
    val votou: Boolean,
    val voto: VotoSalvo?
)