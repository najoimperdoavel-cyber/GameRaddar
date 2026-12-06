
package com.example.gameradar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.NumberFormat
import java.util.Locale

object PromocoesApi {

    suspend fun obterPromocoes(): List<Promocao> =
        withContext(Dispatchers.IO) {

            val endereco =
                "https://store.steampowered.com/api/featuredcategories/" +
                        "?cc=pt&l=portuguese"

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

                val especiais = json.optJSONObject("specials")
                    ?: return@withContext emptyList()

                val resultados = especiais.optJSONArray("items")
                    ?: return@withContext emptyList()

                val listaPromocoes = mutableListOf<Promocao>()

                val formatoPreco =
                    NumberFormat.getCurrencyInstance(Locale("pt", "PT"))

                for (i in 0 until resultados.length()) {

                    val item = resultados.getJSONObject(i)

                    val id = item.optInt("id")
                    val nome = item.optString("name", "")
                    val desconto = item.optInt("discount_percent")

                    val precoOriginal = item.optLong("original_price")
                    val precoAtual = item.optLong("final_price")

                    if (
                        id <= 0 ||
                        nome.isBlank() ||
                        desconto <= 0
                    ) {
                        continue
                    }

                    val imagem = item.optString(
                        "header_image",
                        "https://cdn.cloudflare.steamstatic.com/steam/apps/$id/header.jpg"
                    )

                    listaPromocoes.add(
                        Promocao(
                            id = id,
                            nome = nome,
                            imagem = imagem,
                            precoOriginal = formatoPreco.format(
                                precoOriginal / 100.0
                            ),
                            precoAtual = formatoPreco.format(
                                precoAtual / 100.0
                            ),
                            desconto = desconto
                        )
                    )
                }

                listaPromocoes
                    .distinctBy { it.id }
                    .sortedByDescending { it.desconto }
                    .take(30)

            } finally {
                conexao.disconnect()
            }
        }
}
