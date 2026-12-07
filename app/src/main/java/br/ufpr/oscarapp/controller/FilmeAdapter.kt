package br.ufpr.oscarapp.controller
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.model.Filme
import br.ufpr.oscarapp.model.Sessao
import com.squareup.picasso.Picasso
// Adapter do RecyclerView: liga cada filme a uma célula (item_filme.xml).
// click é a lambda chamada quando clica num filme.
class FilmeAdapter(
    private val context: Context,
    private val filmes: List<Filme>,
    private val click: (Filme) -> Unit
) : RecyclerView.Adapter<FilmeAdapter.FilmeViewHolder>() {
    // Guarda as views de uma célula pro RecyclerView reaproveitar
    inner class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivPoster: ImageView = itemView.findViewById(R.id.ivPoster)
        private val tvNome: TextView = itemView.findViewById(R.id.tvNome)
        private val tvGenero: TextView = itemView.findViewById(R.id.tvGenero)
        private val tvSeuVoto: TextView = itemView.findViewById(R.id.tvSeuVoto)
        fun bind(filme: Filme) {
            tvNome.text = filme.nome
            tvGenero.text = filme.genero

            // imagem padrão antes de carregar a foto
            ivPoster.setImageResource(R.drawable.img_filme)

            // Picasso baixa a foto pela URL
            if (filme.foto.isNotBlank()) {
                Picasso.get()
                    .load(filme.foto)
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .into(ivPoster)
            }
            // mostra "Seu voto" no filme escolhido
            tvSeuVoto.visibility =
                if (Sessao.filmeVotado?.id == filme.id) View.VISIBLE else View.GONE
            itemView.setOnClickListener { click(filme) }
        }
    }
    // Desenha o layout de uma célula
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }
    // Preenche a célula da posição
    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        holder.bind(filmes[position])
    }
    // Tamanho da lista
    override fun getItemCount(): Int = filmes.size
}
