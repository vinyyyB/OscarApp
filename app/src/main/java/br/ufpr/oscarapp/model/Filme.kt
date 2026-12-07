package br.ufpr.oscarapp.model
import java.io.Serializable
// Filme do filme.json. Mesmos nomes do JSON, então o Gson preenche sozinho.
data class Filme(
    val id: String,
    val nome: String,
    val genero: String,
    val foto: String
) : Serializable