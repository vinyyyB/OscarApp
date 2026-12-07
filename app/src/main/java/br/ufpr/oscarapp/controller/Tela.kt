package br.ufpr.oscarapp.controller
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import br.ufpr.oscarapp.R
// enableEdgeToEdge + setContentView + insets que o Android Studio gera em toda activity,
// juntos numa função só pra não repetir em cada tela.
fun AppCompatActivity.abrirTela(layout: Int) {
    enableEdgeToEdge()
    setContentView(layout)
    val raiz = findViewById<View>(R.id.main)  // raiz de todo layout tem id "main"
    val esquerda = raiz.paddingLeft
    val topo = raiz.paddingTop
    val direita = raiz.paddingRight
    val baixo = raiz.paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, insets ->
        val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(esquerda + barras.left, topo + barras.top, direita + barras.right, baixo +
                barras.bottom)
        insets
    }
}