package br.ufpr.oscarapp.controller
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import br.ufpr.oscarapp.R
import br.ufpr.oscarapp.api.RetrofitClient
import br.ufpr.oscarapp.model.LoginRequest
import br.ufpr.oscarapp.model.Sessao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
class LoginActivity : AppCompatActivity() {
    private lateinit var etLogin: EditText
    private lateinit var etSenha: EditText
    private lateinit var btnEntrar: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvErro: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        abrirTela(R.layout.activity_login)
        etLogin = findViewById(R.id.etLogin)
        etSenha = findViewById(R.id.etSenha)
        btnEntrar = findViewById(R.id.btnEntrar)
        progressBar = findViewById(R.id.progressBar)
        tvErro = findViewById(R.id.tvErro)
    }
    // chamado na view por (android:onClick="entrar")
    fun entrar(view: View) {
        val login = etLogin.text.toString().trim()
        val senha = etSenha.text.toString()
        tvErro.visibility = View.GONE
        // não deixa mandar campo vazio
        if (login.isEmpty()) {
            etLogin.error = "Informe o login"
            etLogin.requestFocus()
            return
        }
        if (senha.isEmpty()) {
            etSenha.error = "Informe a senha"
            etSenha.requestFocus()
            return
        }
        fazerLogin(login, senha)
    }
    private fun fazerLogin(login: String, senha: String) {
        lifecycleScope.launch(Dispatchers.Main) {
            mostrarCarregando(true)
            try {
                // request na thread de IO
                val resposta = withContext(Dispatchers.IO) {
                    RetrofitClient.central.login(LoginRequest(login, senha))
                }
                val corpo = resposta.body()
                if (resposta.isSuccessful && corpo != null && corpo.usuario != null) {
                    // guarda usuário e token
                    Sessao.iniciar(corpo)
                    startActivity(Intent(this@LoginActivity, BoasVindasActivity::class.java))
                    finish()
                } else {
                    // 401 = login ou senha errados
                    mostrarErro(RetrofitClient.mensagemDeErro(resposta, "Login ou senha incorretos."))
                }
            } catch (e: Exception) {
                mostrarErro("Não foi possível conectar ao servidor. Verifique se o Sistema Central está rodando.")
            } finally {
                mostrarCarregando(false)
            }
        }
    }
    private fun mostrarCarregando(carregando: Boolean) {
        progressBar.visibility = if (carregando) View.VISIBLE else View.GONE
        btnEntrar.isEnabled = !carregando
    }
    private fun mostrarErro(mensagem: String) {
        tvErro.text = mensagem
        tvErro.visibility = View.VISIBLE
    }
}
