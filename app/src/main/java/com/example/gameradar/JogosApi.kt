
package com.example.gameradar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object JogosApi {

    // PESQUISAR JOGOS NA STEAM
    suspend fun pesquisarJogos(termo: String): List<Jogo> =
        withContext(Dispatchers.IO) {

            if (termo.isBlank()) {
                return@withContext emptyList()
            }

            val pesquisa = URLEncoder.encode(termo, "UTF-8")

            val endereco =
                "https://store.steampowered.com/api/storesearch/" +
                        "?term=$pesquisa&l=portuguese&cc=pt"

            val conexao = URL(endereco)
                .openConnection() as HttpURLConnection

            conexao.connectTimeout = 15000
            conexao.readTimeout = 15000
            conexao.requestMethod = "GET"

            try {

                val resposta = conexao.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(resposta)
                val resultados = json.optJSONArray("items")
                    ?: return@withContext emptyList()

                val listaJogos = mutableListOf<Jogo>()

                for (i in 0 until resultados.length()) {

                    val item = resultados.getJSONObject(i)

                    val id = item.optInt("id")
                    val nome = item.optString("name", "")

                    if (id <= 0 || nome.isBlank()) continue

                    val imagem =
                        "https://cdn.cloudflare.steamstatic.com/" +
                                "steam/apps/$id/header.jpg"

                    listaJogos.add(
                        Jogo(
                            id = id,
                            nome = nome,
                            imagem = imagem,
                            descricao = "",
                            generos = emptyList(),
                            dataLancamento = "",
                            preco = ""
                        )
                    )
                }

                listaJogos

            } finally {
                conexao.disconnect()
            }
        }


    // OBTER DETALHES DE UM JOGO
    suspend fun obterDetalhesJogo(id: Int): Jogo? =
        withContext(Dispatchers.IO) {

            val endereco =
                "https://store.steampowered.com/api/appdetails/" +
                        "?appids=$id&l=portuguese&cc=pt"

            val conexao = URL(endereco)
                .openConnection() as HttpURLConnection

            conexao.connectTimeout = 15000
            conexao.readTimeout = 15000
            conexao.requestMethod = "GET"

            try {

                val resposta = conexao.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val json = JSONObject(resposta)
                val resultado = json.optJSONObject(id.toString())
                    ?: return@withContext null

                if (!resultado.optBoolean("success")) {
                    return@withContext null
                }

                val dados = resultado.optJSONObject("data")
                    ?: return@withContext null

                val nome = dados.optString("name", "")

                val descricao = dados.optString(
                    "short_description",
                    "Descrição indisponível."
                )

                val generosJson = dados.optJSONArray("genres")
                val generos = mutableListOf<String>()

                if (generosJson != null) {
                    for (i in 0 until generosJson.length()) {
                        val genero = generosJson
                            .getJSONObject(i)
                            .optString("description")

                        if (genero.isNotBlank()) {
                            generos.add(genero)
                        }
                    }
                }

                val dataLancamento = dados
                    .optJSONObject("release_date")
                    ?.optString("date", "Data indisponível.")
                    ?: "Data indisponível."

                val precoJson = dados.optJSONObject("price_overview")

                val preco = if (dados.optBoolean("is_free")) {
                    "Gratuito"
                } else if (precoJson != null) {
                    precoJson.optString(
                        "final_formatted",
                        "Preço indisponível."
                    )
                } else {
                    "Preço indisponível."
                }

                val imagem = dados.optString(
                    "header_image",
                    "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/header.jpg"
                )

                Jogo(
                    id = id,
                    nome = nome,
                    imagem = imagem,
                    descricao = descricao,
                    generos = generos,
                    dataLancamento = dataLancamento,
                    preco = preco
                )

            } finally {
                conexao.disconnect()
            }
        }
}
