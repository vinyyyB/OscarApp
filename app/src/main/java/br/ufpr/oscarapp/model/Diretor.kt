package br.ufpr.oscarapp.model
import java.io.Serializable
// Diretor do diretor.json.
data class Diretor(
    val id: String,
    val nome: String
) : Serializable