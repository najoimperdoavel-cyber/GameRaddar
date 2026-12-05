
package com.example.gameradar

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

@Composable
fun Ecra01() {

    var noticias by remember {
        mutableStateOf<List<Noticia>?>(null)
    }

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        try {
            noticias = NoticiasApi.obterNoticias()
        } catch (e: Exception) {
            erro = e.message ?: "Erro desconhecido"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "GameRadar - Notícias",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        when {
            erro != null -> {
                Text(
                    text = "Não foi possível carregar as notícias: $erro",
                    color = MaterialTheme.colorScheme.error
                )
            }

            noticias == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(noticias!!) { noticia ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                if (noticia.imagem.isNotBlank()) {
                                    AsyncImage(
                                        model = noticia.imagem,
                                        contentDescription = noticia.titulo,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp),
                                        contentScale = ContentScale.Crop
                                    )

                                    Spacer(
                                        modifier = Modifier.height(12.dp)
                                    )
                                }

                                Text(
                                    text = noticia.titulo,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = noticia.descricao
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(
                                    text = "${noticia.categoria} • ${noticia.data}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Ecra02() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Biblioteca de Jogos",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Consulta informações sobre os teus jogos favoritos.")
    }
}

@Composable
fun Ecra03() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Promoções Steam",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Encontra jogos com descontos e ofertas especiais.")
    }
}

@Composable
fun Ecra04() {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Definições",
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Configura as preferências da aplicação GameRadar.")
    }
}
