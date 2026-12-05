package com.example.gameradar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp

@Composable
fun Ecra01() {
    var noticias by remember {
        mutableStateOf<List<Noticia>?>(null)
    }

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    // Executar o pedido ao GitHub quando o ecrã é aberto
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
                                Text(
                                    text = noticia.titulo,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Spacer(
                                    modifier = Modifier.height(8.dp)
                                )

                                Text(text = noticia.descricao)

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
        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Biblioteca de Jogos",
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            fontSize = 22.sp
        )

        Text(
            text = "Consulta informações sobre os teus jogos favoritos.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}

@Composable
fun Ecra03() {
    Column(
        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Promoções Steam",
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            fontSize = 22.sp
        )

        Text(
            text = "Encontra jogos com descontos e ofertas especiais.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}

@Composable
fun Ecra04() {
    Column(
        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Definições",
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            fontSize = 22.sp
        )

        Text(
            text = "Configura as preferências da aplicação GameRadar.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
    }
}
