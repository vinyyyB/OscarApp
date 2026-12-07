package br.ufpr.oscarapp.controller
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Filme
import br.ufpr.oscarapp.model.Sessao
import com.squareup.picasso.Picasso
class DetalheFilmeActivity : AppCompatActivity() {
    private lateinit var ivPoster: ImageView
    private lateinit var tvNome: TextView
    private lateinit var tvGenero: TextView
    private lateinit var tvStatus: TextView
    private lateinit var btnVotar: Button
    private var filme: Filme? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirTela(R.layout.activity_detalhe_filme)
        ivPoster = findViewById(R.id.ivPoster)
        tvNome = findViewById(R.id.tvNome)
        tvGenero = findViewById(R.id.tvGenero)
        tvStatus = findViewById(R.id.tvStatus)
        btnVotar = findViewById(R.id.btnVotar)
        // recebe os dados do filme pela Intent
        val id = intent.getStringExtra("id") ?: ""
        val nome = intent.getStringExtra("nome") ?: ""
        val genero = intent.getStringExtra("genero") ?: ""
        val foto = intent.getStringExtra("foto") ?: ""

        if (nome.isEmpty()) {
            finish()
            return
        }
        filme = Filme(id, nome, genero, foto)
        val f = filme!!

        tvNome.text = f.nome
        tvGenero.text = f.genero
        ivPoster.setImageResource(R.drawable.img_filme)

        if (f.foto.isNotBlank()) {
            Picasso.get()
                .load(f.foto)
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(ivPoster)
        }
        atualizarTela()
    }
    // chamado na view por (android:onClick="votar")
    fun votar(view: View) {
        val f = filme ?: return
        if (Sessao.votoConfirmado) {
            Toast.makeText(this, "Seu voto já foi confirmado e não pode ser alterado.",
                Toast.LENGTH_SHORT).show()
            return
        }
        // voto fica só no app até confirmar
        Sessao.filmeVotado = f
        Toast.makeText(this, "Voto em \"${f.nome}\" registrado. Confirme na tela Confirmar Voto.",
            Toast.LENGTH_LONG).show()
        finish()
    }
    private fun atualizarTela() {
        val f = filme ?: return
        when {
            Sessao.votoConfirmado -> {
                btnVotar.isEnabled = false
                tvStatus.text = if (Sessao.filmeVotado?.id == f.id)
                    "Este foi o seu voto (confirmado)." else "Votação encerrada para você."
            }
            Sessao.filmeVotado?.id == f.id -> {
                tvStatus.text = "Este é o seu voto atual. Você ainda pode trocar."
            }
            else -> tvStatus.text = ""
        }
    }
    // chamado na view por (android:onClick="voltar")
    fun voltar(view: View) {
        finish()
    }
}
