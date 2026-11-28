package com.example.gameradar

sealed class Destino(
    val route: String,
    val icon: Int,
    val title: String
) {

    object Noticias : Destino(
        route = "noticias",
        icon = R.drawable.ic_noticias,
        title = "Notícias"
    )

    object Biblioteca : Destino(
        route = "biblioteca",
        icon = R.drawable.ic_biblioteca,
        title = "Biblioteca"
    )

    object Promocoes : Destino(
        route = "promocoes",
        icon = R.drawable.ic_promocoes,
        title = "Promoções"
    )

    object Definicoes : Destino(
        route = "definicoes",
        icon = R.drawable.ic_definicoes,
        title = "Definições"
    )

    companion object {
        val toList = listOf(
            Noticias,
            Biblioteca,
            Promocoes,
            Definicoes
        )
    }
}