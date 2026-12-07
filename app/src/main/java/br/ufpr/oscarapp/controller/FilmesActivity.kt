package br.ufpr.oscarapp.controller
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.Filme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class FilmesActivity : AppCompatActivity() {
    private lateinit var filmesRV: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvErro: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirTela(R.layout.activity_filmes)
        filmesRV = findViewById(R.id.filmesRV)
        progressBar = findViewById(R.id.progressBar)
        tvErro = findViewById(R.id.tvErro)
        filmesRV.layoutManager = LinearLayoutManager(this)
        filmesRV.addItemDecoration(DividerItemDecoration(this, DividerItemDecoration.VERTICAL))
        carregarFilmes()
    }
    // redesenha a lista pra atualizar o "Seu voto"
    override fun onResume() {
        super.onResume()
        filmesRV.adapter?.notifyDataSetChanged()
    }
    private fun carregarFilmes() {
        lifecycleScope.launch(Dispatchers.Main) {
            progressBar.visibility = View.VISIBLE
            tvErro.visibility = View.GONE
            try {
                // GET do filme.json na thread de IO
                val filmes = withContext(Dispatchers.IO) {
                    RetrofitClient.academia.getFilmes()
                }
                if (filmes.isEmpty()) {
                    mostrarErro("Nenhum filme indicado no momento.")
                }
                filmesRV.adapter = FilmeAdapter(this@FilmesActivity, filmes) { filme ->
                    abrirDetalhe(filme)
                }
            } catch (e: Exception) {
                mostrarErro("Erro ao carregar os filmes. Verifique sua conexão.")
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }
    // Abre o detalhe passando os dados do filme na Intent
    private fun abrirDetalhe(filme: Filme) {
        val intent = Intent(this, DetalheFilmeActivity::class.java)
        intent.putExtra("id", filme.id)
        intent.putExtra("nome", filme.nome)
        intent.putExtra("genero", filme.genero)
        intent.putExtra("foto", filme.foto)
        startActivity(intent)
    }
    private fun mostrarErro(mensagem: String) {
        tvErro.text = mensagem
        tvErro.visibility = View.VISIBLE
    }
    // chamado na view por (android:onClick="voltar")
    fun voltar(view: View) {
        finish()
    }
}
