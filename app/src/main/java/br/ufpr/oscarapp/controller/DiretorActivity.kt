package br.ufpr.oscarapp.controller
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.Diretor
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class DiretorActivity : AppCompatActivity() {
    private lateinit var rgDiretores: RadioGroup
    private lateinit var progressBar: ProgressBar
    private lateinit var tvErro: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnVotarDiretor: Button
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirTela(R.layout.activity_diretor)
        rgDiretores = findViewById(R.id.rgDiretores)
        progressBar = findViewById(R.id.progressBar)
        tvErro = findViewById(R.id.tvErro)
        tvStatus = findViewById(R.id.tvStatus)
        btnVotarDiretor = findViewById(R.id.btnVotarDiretor)
        carregarDiretores()
    }
    private fun carregarDiretores() {
        lifecycleScope.launch(Dispatchers.Main) {
            progressBar.visibility = View.VISIBLE
            try {
                // GET do diretor.json na thread de IO
                val diretores = withContext(Dispatchers.IO) {
                    RetrofitClient.academia.getDiretores()
                }
                montarRadioGroup(diretores)
            } catch (e: Exception) {
                tvErro.text = "Erro ao carregar os diretores. Verifique sua conexão."
                tvErro.visibility = View.VISIBLE
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
    // Um RadioButton pra cada diretor que veio no JSON
    private fun montarRadioGroup(diretores: List<Diretor>) {
        rgDiretores.removeAllViews()
        for (diretor in diretores) {
            val radio = RadioButton(this)
            radio.id = View.generateViewId()  // precisa de id pro RadioGroup marcar só um
            radio.text = diretor.nome
            radio.textSize = 18f
            radio.setPadding(8, 24, 8, 24)
            radio.tag = diretor  // guarda o diretor no botão
            rgDiretores.addView(radio)
            // marca o que já tinha escolhido
            if (Sessao.diretorVotado?.id == diretor.id) {
                rgDiretores.check(radio.id)
            }
        }
        if (diretores.isEmpty()) {
            tvErro.text = "Nenhum diretor indicado no momento."
            tvErro.visibility = View.VISIBLE
        }
        atualizarTela()
    }
    // chamado na view por (android:onClick="votarDiretor")
    fun votarDiretor(view: View) {
        if (Sessao.votoConfirmado) return
        val idSelecionado = rgDiretores.checkedRadioButtonId
        if (idSelecionado == -1) {
            Toast.makeText(this, "Selecione um diretor.", Toast.LENGTH_SHORT).show()
            return
        }
        val radio = findViewById<RadioButton>(idSelecionado)
        val diretor = radio.tag as Diretor
        Sessao.diretorVotado = diretor
        Toast.makeText(this, "Voto em ${diretor.nome} registrado. Confirme na tela Confirmar Voto.", Toast.LENGTH_LONG).show()
                finish()
    }
    private fun atualizarTela() {
        if (Sessao.votoConfirmado) {
            // voto confirmado: desabilita tudo
            for (i in 0 until rgDiretores.childCount) {
                rgDiretores.getChildAt(i).isEnabled = false
            }
            btnVotarDiretor.isEnabled = false
            tvStatus.text = "Voto confirmado: ${Sessao.diretorVotado?.nome ?: "-"}"
        } else {
            btnVotarDiretor.isEnabled = rgDiretores.childCount > 0
            tvStatus.text = Sessao.diretorVotado?.let { "Voto atual: ${it.nome}" } ?: ""
        }
    }
    // chamado na view por (android:onClick="voltar")
    fun voltar(view: View) {
        finish()
    }
}