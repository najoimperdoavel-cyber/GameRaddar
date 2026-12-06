package com.example.gameradar

data class Promocao(
    val id: Int,
    val nome: String,
    val imagem: String,
    val precoOriginal: String,
    val precoAtual: String,
    val desconto: Int
)
