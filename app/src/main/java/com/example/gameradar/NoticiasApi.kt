
package com.example.gameradar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NoticiasApi {

    private val JOGOS = listOf(
        1091500, // Cyberpunk 2077
        1245620, // Elden Ring
        1086940  // Baldur's Gate 3
    )

    suspend fun obterNoticias(): List<Noticia> =
        withContext(Dispatchers.IO) {

            coroutineScope {
                JOGOS.map { appId ->
                    async {
                        try {
                            obterNoticiasDoJogo(appId)
                        } catch (e: Exception) {
                            emptyList()
                        }
                    }
                }.awaitAll()
                    .flatten()
                    .sortedByDescending { it.data }
            }
        }

    private fun obterNoticiasDoJogo(
        appId: Int
    ): List<Noticia> {

        val endereco =
            "https://api.steampowered.com/ISteamNews/" +
                    "GetNewsForApp/v2/?appid=$appId&count=10&maxlength=300&feeds=steam_community_announcements"

        val resposta = URL(endereco).readText()

        val json = JSONObject(resposta)
        val noticiasJson = json
            .getJSONObject("appnews")
            .getJSONArray("newsitems")

        val formato = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale("pt", "PT")
        )

        val lista = mutableListOf<Noticia>()

        for (i in 0 until noticiasJson.length()) {

            val item = noticiasJson.getJSONObject(i)

            val titulo = item.optString("title", "")
            val descricao = item.optString("contents", "")
            val url = item.optString("url", "")
            val timestamp = item.optLong("date", 0)

            if (titulo.isBlank()) continue

            val data = formato.format(Date(timestamp * 1000))

            lista.add(
                Noticia(
                    id = item.optString("gid").hashCode(),
                    titulo = titulo,
                    descricao = descricao
                        .replace(Regex("<[^>]*>"), "")
                        .take(300),
                    categoria = "Steam",
                    data = data,
                    imagem = "",
                    url = url
                )
            )
        }

        return lista
    }
}
