package br.ufpr.oscarapp.controller
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.Sessao
import br.ufpr.oscarapp.model.VotoRequest
import com.squareup.picasso.Picasso
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class ConfirmarVotoActivity : AppCompatActivity() {
    private lateinit var ivFilme: ImageView
    private lateinit var tvFilme: TextView
    private lateinit var tvDiretor: TextView
    private lateinit var btnTrocarFilme: Button
    private lateinit var btnTrocarDiretor: Button
    private lateinit var etToken: EditText
    private lateinit var btnConfirmar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirTela(R.layout.activity_confirmar_voto)
        ivFilme = findViewById(R.id.ivFilme)
        tvFilme = findViewById(R.id.tvFilme)
        tvDiretor = findViewById(R.id.tvDiretor)
        btnTrocarFilme = findViewById(R.id.btnTrocarFilme)
        btnTrocarDiretor = findViewById(R.id.btnTrocarDiretor)
        etToken = findViewById(R.id.etToken)
        btnConfirmar = findViewById(R.id.btnConfirmar)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)
    }
    // atualiza quando volta de Trocar filme/diretor
    override fun onResume() {
        super.onResume()
        atualizarTela()
    }
    fun trocarFilme(view: View) {
        startActivity(Intent(this, FilmesActivity::class.java))
    }
    fun trocarDiretor(view: View) {
        startActivity(Intent(this, DiretorActivity::class.java))
    }
    // chamado na view por (android:onClick="confirmar")
    fun confirmar(view: View) {
        if (Sessao.votoConfirmado) return
        val usuario = Sessao.usuario
        val filme = Sessao.filmeVotado
        val diretor = Sessao.diretorVotado
        val textoToken = etToken.text.toString().trim()
        // validações antes de enviar
        if (usuario == null) {
            mostrarDialogo("Sessão expirada", "Faça login novamente.")
            return
        }
        if (filme == null) {
            mostrarDialogo("Falta o filme", "Escolha um filme em Votar Filme antes de confirmar.")
            return
        }
        if (diretor == null) {
            mostrarDialogo("Falta o diretor", "Escolha um diretor em Votar Diretor antes de confirmar.")
                return
        }
        if (textoToken.isEmpty()) {
            etToken.error = "Informe o token"
            etToken.requestFocus()
            return
        }
        val token = textoToken.toIntOrNull()
        if (token == null || token !in 0..100) {
            etToken.error = "O token é um número de 0 a 100"
            etToken.requestFocus()
            return
        }
        enviarVoto(VotoRequest(usuario.id, token, filme, diretor))
    }
    private fun enviarVoto(dados: VotoRequest) {
        lifecycleScope.launch(Dispatchers.Main) {
            progressBar.visibility = View.VISIBLE
            btnConfirmar.isEnabled = false
            try {
                // POST /api/votos
                val resposta = withContext(Dispatchers.IO) {
                    RetrofitClient.central.votar(dados)
                }
                if (resposta.isSuccessful) {
                    Sessao.votoConfirmado = true  // bloqueia os votos
                    mostrarDialogo("Voto confirmado!", resposta.body()?.mensagem ?: "Seu voto foi registrado.")
                } else {
                    // 401 token inválido, 409 já votou
                    mostrarDialogo("Não foi possível votar",
                        RetrofitClient.mensagemDeErro(resposta, "Erro ao registrar o voto."))
                }
            } catch (e: Exception) {
                mostrarDialogo("Erro de conexão", "Não foi possível falar com o servidor. Tente novamente.")
            } finally {
                progressBar.visibility = View.GONE
                atualizarTela()
            }
        }
    }
    // AlertDialog com o resultado
    private fun mostrarDialogo(titulo: String, mensagem: String) {
        AlertDialog.Builder(this)
            .setTitle(titulo)
            .setMessage(mensagem)
            .setPositiveButton("OK", null)
            .show()
    }
    private fun atualizarTela() {
        val filme = Sessao.filmeVotado
        tvFilme.text = filme?.let { "${it.nome}\n${it.genero}" } ?: "Nenhum filme escolhido"
        if (filme != null) {
            ivFilme.setImageResource(R.drawable.img_filme)

            if (filme.foto.isNotBlank()) {
                Picasso.get().load(filme.foto)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(ivFilme)
            }
        } else {
            ivFilme.setImageDrawable(null)
        }
        tvDiretor.text = Sessao.diretorVotado?.nome ?: "Nenhum diretor escolhido"
        if (Sessao.votoConfirmado) {
            // voto confirmado: só mostra, não deixa alterar
            btnTrocarFilme.visibility = View.GONE
            btnTrocarDiretor.visibility = View.GONE
            etToken.isEnabled = false
            btnConfirmar.isEnabled = false
            btnConfirmar.text = "Voto já confirmado"
            tvStatus.text = "Seus votos foram registrados e não podem mais ser alterados."
        } else {
            btnConfirmar.isEnabled = true
            tvStatus.text = ""
        }
    }
    // chamado na view por (android:onClick="voltar")
    fun voltar(view: View) {
        finish()
    }
}
