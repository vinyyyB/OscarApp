package br.ufpr.oscarapp.api
import br.ufpr.oscarapp.model.LoginRequest
import br.ufpr.oscarapp.model.LoginResponse
import br.ufpr.oscarapp.model.RespostaServidor
import br.ufpr.oscarapp.model.VotoRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST
// Endpoints do nosso backend (login e voto).
// Response<T> pra conseguir ler o código HTTP (200, 401, 409...)
interface CentralApi {
    @POST("api/login")
    suspend fun login(@Body dados: LoginRequest): Response<LoginResponse>
    @POST("api/votos")
    suspend fun votar(@Body dados: VotoRequest): Response<RespostaServidor>
}