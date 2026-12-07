package br.ufpr.oscarapp.model
// Guarda os dados do usuário enquanto o app está aberto.
// object = uma instância só, todas as telas acessam a mesma.
object Sessao {
    var usuario: Usuario? = null
    var token: Int = -1
    var filmeVotado: Filme? = null
    var diretorVotado: Diretor? = null
    var votoConfirmado: Boolean = false  // true depois que o voto foi confirmado
    // chamado depois do login
    fun iniciar(resposta: LoginResponse) {
        usuario = resposta.usuario
        token = resposta.token ?: -1
        votoConfirmado = resposta.votou
        // se já votou, o servidor manda o voto junto
        filmeVotado = resposta.voto?.filme
        diretorVotado = resposta.voto?.diretor
    }
    // chamado no botão Sair
    fun limpar() {
        usuario = null
        token = -1
        filmeVotado = null
        diretorVotado = null
        votoConfirmado = false
    }
}