
package com.example.gameradar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object NoticiasApi {

    private data class Jogo(
        val appId: Int,
        val nome: String,
        val imagem: String
    )

    private data class NoticiaComData(
        val noticia: Noticia,
        val timestamp: Long
    )

    suspend fun obterNoticias(): List<Noticia> =
        withContext(Dispatchers.IO) {

            val jogos = obterJogosDaSteam()

            val limitePedidos = Semaphore(5)

            val resultados = coroutineScope {

                jogos.shuffled().map { jogo ->

                    async {
                        limitePedidos.withPermit {
                            try {
                                obterNoticiasDoJogo(jogo)
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }
                    }
                }.awaitAll().flatten()
            }

            resultados
                .distinctBy { it.noticia.id }
                .shuffled()
                .take(30)
                .map { it.noticia }
        }

    private fun obterJogosDaSteam(): List<Jogo> {

        val endereco =
            "https://store.steampowered.com/api/" +
                    "featuredcategories/?cc=pt&l=portuguese"

        val json = obterJson(endereco)

        val categorias = listOf(
            "specials",
            "top_sellers",
            "new_releases",
            "coming_soon"
        )

        val jogos = mutableMapOf<Int, Jogo>()

        for (categoria in categorias) {

            val itens = json
                .optJSONObject(categoria)
                ?.optJSONArray("items")
                ?: continue

            for (i in 0 until itens.length()) {

                val item = itens.getJSONObject(i)

                val appId = item.optInt("id")
                val nome = item.optString("name", "")

                if (appId <= 0 || nome.isBlank()) continue

                val imagem = item.optString(
                    "header_image",
                    ""
                ).ifBlank {
                    "https://cdn.cloudflare.steamstatic.com/" +
                            "steam/apps/$appId/header.jpg"
                }

                jogos[appId] = Jogo(
                    appId = appId,
                    nome = nome,
                    imagem = imagem
                )
            }
        }

        return jogos.values.toList()
    }

    private fun obterNoticiasDoJogo(
        jogo: Jogo
    ): List<NoticiaComData> {

        val endereco =
            "https://api.steampowered.com/ISteamNews/" +
                    "GetNewsForApp/v2/?appid=${jogo.appId}" +
                    "&count=10&maxlength=300"

        val json = obterJson(endereco)

        val noticiasJson = json
            .getJSONObject("appnews")
            .getJSONArray("newsitems")

        val formato = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale("pt", "PT")
        )

        val lista = mutableListOf<NoticiaComData>()

        for (i in 0 until noticiasJson.length()) {

            val item = noticiasJson.getJSONObject(i)

            val titulo = item.optString("title", "")
            val descricao = item.optString("contents", "")
            val url = item.optString("url", "")
            val timestamp = item.optLong("date", 0)

            if (titulo.isBlank()) continue

            val data = formato.format(
                Date(timestamp * 1000)
            )

            val noticia = Noticia(
                id = "${jogo.appId}_${item.optString("gid")}".hashCode(),
                titulo = titulo,
                descricao = descricao
                    .replace(Regex("<[^>]*>"), "")
                    .take(300),
                categoria = "Steam",
                data = data,
                imagem = jogo.imagem,
                url = url,
                jogo = jogo.nome
            )

            lista.add(
                NoticiaComData(
                    noticia = noticia,
                    timestamp = timestamp
                )
            )
        }

        return lista
    }

    private fun obterJson(endereco: String): JSONObject {

        val conexao = URL(endereco)
            .openConnection() as HttpURLConnection

        conexao.connectTimeout = 15000
        conexao.readTimeout = 15000
        conexao.requestMethod = "GET"

        try {

            val resposta = conexao.inputStream
                .bufferedReader()
                .use { it.readText() }

            return JSONObject(resposta)

        } finally {
            conexao.disconnect()
        }
    }


    // VERIFICAR CONTEÚDO SEXUAL DO JOGO
    private fun jogoPodeAparecer(jogo: Jogo): Boolean {

        val endereco =
            "https://store.steampowered.com/api/appdetails/" +
                    "?appids=${jogo.appId}&cc=pt&l=portuguese"

        val json = obterJson(endereco)

        val resultado = json.optJSONObject(
            jogo.appId.toString()
        ) ?: return true

        if (!resultado.optBoolean("success")) {
            return true
        }

        val dados = resultado.optJSONObject("data")
            ?: return true

        val descritores = dados
            .optJSONObject("content_descriptors")
            ?.optJSONArray("ids")
            ?: return true

        // Descritores de nudez ou conteúdo sexual.
        val descritoresBloqueados = setOf(1, 3, 4)

        for (i in 0 until descritores.length()) {

            val id = descritores.optInt(i)

            if (id in descritoresBloqueados) {
                return false
            }
        }

        return true
    }

}
