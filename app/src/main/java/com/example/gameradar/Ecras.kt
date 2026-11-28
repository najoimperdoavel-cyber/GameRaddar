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

@Composable
fun Ecra01() {
    Column(
        modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "GameRadar - Notícias",
            fontWeight = FontWeight.Bold,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            fontSize = 22.sp
        )

        Text(
            text = "Descobre as últimas novidades do mundo dos videojogos.",
            textAlign = TextAlign.Center,
            fontSize = 14.sp
        )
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
