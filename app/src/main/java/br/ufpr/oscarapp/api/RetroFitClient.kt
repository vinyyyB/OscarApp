package br.ufpr.oscarapp.api
import br.ufpr.oscarapp.model.RespostaServidor
import com.google.gson.Gson
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
// Configuração do Retrofit, usada por todas as telas.
object RetrofitClient {
    // Servidor do professor (filme.json e diretor.json)
    // pra testar com outra lista, trocar por "http://10.0.2.2:3000/"
    private const val URL_ACADEMIA = "http://200.236.3.97/"
    // Nosso backend. 10.0.2.2 é o localhost do PC visto pelo emulador
    private const val URL_CENTRAL = "http://10.0.2.2:3000/"
    val academia: AcademiaApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_ACADEMIA)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AcademiaApi::class.java)
    }
    val central: CentralApi by lazy {
        Retrofit.Builder()
            .baseUrl(URL_CENTRAL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CentralApi::class.java)
    }
    // Pega a mensagem de erro que o servidor manda (400/401/409)
    fun mensagemDeErro(resposta: Response<*>, padrao: String): String {
        return try {
            val json = resposta.errorBody()?.string()
            Gson().fromJson(json, RespostaServidor::class.java)?.mensagem ?: padrao
        } catch (e: Exception) {
            padrao
        }
    }
}