
package com.example.gameradar

data class Jogo(
    val id: Int,
    val nome: String,
    val imagem: String,
    val descricao: String,
    val generos: List<String>,
    val dataLancamento: String,
    val preco: String
)
