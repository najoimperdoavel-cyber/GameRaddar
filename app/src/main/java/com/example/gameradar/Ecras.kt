
package com.example.gameradar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage

private val PretoFundo = Color(0xFF0B0B0F)
private val PretoCartao = Color(0xFF19191F)
private val VermelhoGameRadar = Color(0xFFE32636)
private val TextoBranco = Color(0xFFFFFFFF)
private val TextoSecundario = Color(0xFFAAAAAA)

@Composable
fun Ecra01() {

    var noticias by remember {
        mutableStateOf<List<Noticia>?>(null)
    }

    var erro by remember {
        mutableStateOf<String?>(null)
    }

    var categoriaSelecionada by remember {
        mutableStateOf("Todas")
    }

    LaunchedEffect(Unit) {
        try {
            noticias = NoticiasApi.obterNoticias()
        } catch (e: Exception) {
            erro = e.message ?: "Erro desconhecido"
        }
    }

    val categorias = listOf(
        "Todas",
        "Anúncios",
        "Atualizações",
        "Indústria"
    )

    val noticiasFiltradas = noticias?.filter {
        categoriaSelecionada == "Todas" ||
                it.categoria.equals(
                    categoriaSelecionada,
                    ignoreCase = true
                )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
            .padding(top = 20.dp)
    ) {

        // Cabeçalho
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "GAME",
                color = TextoBranco,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "RADAR",
                color = VermelhoGameRadar,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            text = "GAMING NEWS & UPDATES",
            color = TextoSecundario,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(
                start = 20.dp,
                top = 2.dp
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Notícias",
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Text(
            text = "As últimas novidades do mundo gaming.",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 6.dp
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Filtros de categorias
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categorias.forEach { categoria ->

                FilterChip(
                    selected = categoriaSelecionada == categoria,
                    onClick = {
                        categoriaSelecionada = categoria
                    },
                    label = {
                        Text(
                            text = categoria,
                            fontWeight = FontWeight.SemiBold
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = VermelhoGameRadar,
                        selectedLabelColor = TextoBranco,
                        containerColor = PretoCartao,
                        labelColor = TextoSecundario
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = categoriaSelecionada == categoria,
                        borderColor = Color(0xFF33333B),
                        selectedBorderColor = VermelhoGameRadar
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Conteúdo das notícias
        when {

            erro != null -> {
                Text(
                    text = "Erro ao carregar notícias: $erro",
                    color = VermelhoGameRadar,
                    modifier = Modifier.padding(20.dp)
                )
            }

            noticias == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = VermelhoGameRadar
                    )
                }
            }

            noticiasFiltradas.isNullOrEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Não existem notícias nesta categoria.",
                        color = TextoSecundario
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {

                    items(
                        items = noticiasFiltradas,
                        key = { it.id }
                    ) { noticia ->

                        CartaoNoticia(noticia)
                    }
                }
            }
        }
    }
}

@Composable
fun CartaoNoticia(noticia: Noticia) {

    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = PretoCartao
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {

        Column {

            // Imagem da notícia
            if (noticia.imagem.isNotBlank()) {

                AsyncImage(
                    model = noticia.imagem,
                    contentDescription = noticia.titulo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {

                // Categoria
                Text(
                    text = noticia.categoria.uppercase(),
                    color = VermelhoGameRadar,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Título
                Text(
                    text = noticia.titulo,
                    color = TextoBranco,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Descrição
                Text(
                    text = noticia.descricao,
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(
                    color = Color(0xFF33333B)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = noticia.data,
                        color = TextoSecundario,
                        style = MaterialTheme.typography.labelSmall
                    )

                    if (noticia.url.isNotBlank()) {

                        Text(
                            text = "LER NOTÍCIA →",
                            color = VermelhoGameRadar,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clickable {
                                try {
                                    uriHandler.openUri(noticia.url)
                                } catch (_: Exception) {
                                    // Não foi possível abrir o endereço
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun Ecra02() {
    EcraPlaceholder(
        titulo = "Biblioteca de Jogos",
        descricao = "Consulta informações sobre os teus jogos favoritos."
    )
}

@Composable
fun Ecra03() {
    EcraPlaceholder(
        titulo = "Promoções Steam",
        descricao = "Encontra jogos com descontos e ofertas especiais."
    )
}

@Composable
fun Ecra04() {
    EcraPlaceholder(
        titulo = "Definições",
        descricao = "Configura as preferências da aplicação GameRadar."
    )
}

@Composable
fun EcraPlaceholder(
    titulo: String,
    descricao: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "GAME",
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineLarge
        )

        Text(
            text = "RADAR",
            color = VermelhoGameRadar,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = titulo,
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = descricao,
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
