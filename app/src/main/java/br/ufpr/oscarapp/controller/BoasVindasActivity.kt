package br.ufpr.oscarapp.controller
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Sessao
class BoasVindasActivity : AppCompatActivity() {
    private lateinit var tvBoasVindas: TextView
    private lateinit var etToken: EditText
    private lateinit var tvStatus: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirTela(R.layout.activity_boas_vindas)
        tvBoasVindas = findViewById(R.id.tvBoasVindas)
        etToken = findViewById(R.id.etToken)
        tvStatus = findViewById(R.id.tvStatus)
        // sem usuário logado volta pro login
        val usuario = Sessao.usuario
        if (usuario == null) {
            irParaLogin()
            return
        }
        tvBoasVindas.text = "Bem-vindo(a), ${usuario.nome}!"
        etToken.setText(Sessao.token.toString())
    }
    // onResume roda sempre que a tela volta a aparecer
    override fun onResume() {
        super.onResume()
        val filme = Sessao.filmeVotado?.nome ?: "nenhum"
        val diretor = Sessao.diretorVotado?.nome ?: "nenhum"
        tvStatus.text = if (Sessao.votoConfirmado) {
            "Voto confirmado!\nFilme: $filme\nDiretor: $diretor"
        } else {
            "Filme escolhido: $filme\nDiretor escolhido: $diretor"
        }
    }
    fun votarFilme(view: View) {
        startActivity(Intent(this, FilmesActivity::class.java))
    }
    fun votarDiretor(view: View) {
        startActivity(Intent(this, DiretorActivity::class.java))
    }
    fun confirmarVoto(view: View) {
        startActivity(Intent(this, ConfirmarVotoActivity::class.java))
    }
    fun sair(view: View) {
        Sessao.limpar()
        irParaLogin()
    }
    private fun irParaLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        // limpa a pilha pra não voltar logado
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}