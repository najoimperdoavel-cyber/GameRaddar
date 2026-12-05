
package com.example.gameradar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL

object NoticiasApi {

    private const val URL_NOTICIAS =
        "https://raw.githubusercontent.com/najoimperdoavel-cyber/GameRaddar/main/noticias.json"

    suspend fun obterNoticias(): List<Noticia> {

        return withContext(Dispatchers.IO) {

            // Descarregar o conteúdo do JSON
            val resposta = URL(URL_NOTICIAS).readText()

            // Converter o texto numa estrutura JSON
            val json = JSONObject(resposta)

            // Obter a lista de notícias
            val noticiasJson = json.getJSONArray("noticias")

            // Criar uma lista de objetos Noticia
            val listaNoticias = mutableListOf<Noticia>()

            for (i in 0 until noticiasJson.length()) {

                val noticiaJson = noticiasJson.getJSONObject(i)

                val noticia = Noticia(
                    id = noticiaJson.getInt("id"),
                    titulo = noticiaJson.getString("titulo"),
                    descricao = noticiaJson.getString("descricao"),
                    categoria = noticiaJson.getString("categoria"),
                    data = noticiaJson.getString("data"),
                    imagem = noticiaJson.getString("imagem"),
                    url = noticiaJson.getString("url")
                )

                listaNoticias.add(noticia)
            }

            listaNoticias
        }
    }
}
