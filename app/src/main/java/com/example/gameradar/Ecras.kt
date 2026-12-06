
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
    var noticias by remember { mutableStateOf<List<Noticia>?>(null) }
    var erro by remember { mutableStateOf<String?>(null) }
    var categoriaSelecionada by remember { mutableStateOf("Todas") }

    LaunchedEffect(Unit) {
        try {
            noticias = NoticiasApi.obterNoticias()
        } catch (e: Exception) {
            erro = e.message ?: "Erro desconhecido"
        }
    }

    val categorias = listOf("Todas", "Steam")

    val noticiasFiltradas = noticias?.filter {
        categoriaSelecionada == "Todas" ||
                it.categoria.equals(categoriaSelecionada, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
            .padding(top = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "GAME",
                color = TextoBranco,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "RADAR",
                color = VermelhoGameRadar,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            "JOGOS NOVOS & NOVIDADES",
            color = TextoSecundario,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = 20.dp, top = 2.dp)
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            "Notícias",
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Text(
            "As últimas novidades diretamente da Steam.",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
        )

        Spacer(modifier = Modifier.height(18.dp))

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
                    onClick = { categoriaSelecionada = categoria },
                    label = {
                        Text(
                            categoria,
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

        when {
            erro != null -> {
                Text(
                    "Erro ao carregar notícias: $erro",
                    color = VermelhoGameRadar,
                    modifier = Modifier.padding(20.dp)
                )
            }

            noticias == null -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = VermelhoGameRadar)
                }
            }

            noticiasFiltradas.isNullOrEmpty() -> {
                Box(
                    Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Não existem notícias disponíveis.",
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
            if (noticia.imagem.isNotBlank()) {
                AsyncImage(
                    model = noticia.imagem,
                    contentDescription = noticia.jogo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    noticia.jogo.uppercase(),
                    color = VermelhoGameRadar,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelMedium
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    noticia.categoria.uppercase(),
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelSmall
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    noticia.titulo,
                    color = TextoBranco,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    noticia.descricao,
                    color = TextoSecundario,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(16.dp))

                HorizontalDivider(
                    color = Color(0xFF33333B)
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        noticia.data,
                        color = TextoSecundario,
                        style = MaterialTheme.typography.labelSmall
                    )

                    if (noticia.url.isNotBlank()) {
                        Text(
                            "LER NOTÍCIA →",
                            color = VermelhoGameRadar,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.clickable {
                                try {
                                    uriHandler.openUri(noticia.url)
                                } catch (_: Exception) {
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

    var pesquisa by remember { mutableStateOf("") }
    var jogos by remember { mutableStateOf<List<Jogo>>(emptyList()) }
    var carregando by remember { mutableStateOf(false) }
    var erro by remember { mutableStateOf<String?>(null) }

    var jogoSelecionado by remember { mutableStateOf<Jogo?>(null) }
    var detalhesJogo by remember { mutableStateOf<Jogo?>(null) }
    var carregandoDetalhes by remember { mutableStateOf(false) }
    var erroDetalhes by remember { mutableStateOf<String?>(null) }

    // PESQUISA DE JOGOS
    LaunchedEffect(pesquisa) {

        if (pesquisa.isBlank()) {
            jogos = emptyList()
            erro = null
            carregando = false
            return@LaunchedEffect
        }

        kotlinx.coroutines.delay(500)

        carregando = true
        erro = null

        try {
            jogos = JogosApi.pesquisarJogos(pesquisa.trim())
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar os jogos."
            jogos = emptyList()
        }

        carregando = false
    }

    // OBTER DETALHES QUANDO UM JOGO É SELECIONADO
    LaunchedEffect(jogoSelecionado?.id) {

        val jogo = jogoSelecionado ?: return@LaunchedEffect

        detalhesJogo = null
        erroDetalhes = null
        carregandoDetalhes = true

        try {
            detalhesJogo = JogosApi.obterDetalhesJogo(jogo.id)

            if (detalhesJogo == null) {
                erroDetalhes = "Não foi possível obter os detalhes deste jogo."
            }

        } catch (e: Exception) {
            erroDetalhes = e.message ?: "Erro ao carregar os detalhes."
        }

        carregandoDetalhes = false
    }

    // PÁGINA DE DETALHES
    if (jogoSelecionado != null) {

        EcraDetalhesJogo(
            jogo = detalhesJogo ?: jogoSelecionado!!,
            carregando = carregandoDetalhes,
            erro = erroDetalhes,
            onVoltar = {
                jogoSelecionado = null
                detalhesJogo = null
                erroDetalhes = null
            }
        )

        return
    }

    // PÁGINA PRINCIPAL DA BIBLIOTECA
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
            .padding(top = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "GAME",
                color = TextoBranco,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "RADAR",
                color = VermelhoGameRadar,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            "JOGOS",
            color = TextoSecundario,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = 20.dp, top = 2.dp)
        )

        Spacer(Modifier.height(28.dp))

        Text(
            "Biblioteca",
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Text(
            "Descobre e pesquisa jogos na Steam.",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 6.dp
            )
        )

        Spacer(Modifier.height(18.dp))

        OutlinedTextField(
            value = pesquisa,
            onValueChange = { pesquisa = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            placeholder = {
                Text(
                    "Pesquisar jogos...",
                    color = TextoSecundario
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextoBranco,
                unfocusedTextColor = TextoBranco,
                focusedBorderColor = VermelhoGameRadar,
                unfocusedBorderColor = Color(0xFF33333B),
                cursorColor = VermelhoGameRadar,
                focusedContainerColor = PretoCartao,
                unfocusedContainerColor = PretoCartao
            )
        )

        Spacer(Modifier.height(20.dp))

        when {

            carregando -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = VermelhoGameRadar
                    )
                }
            }

            erro != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Erro ao pesquisar jogos:\n$erro",
                        color = VermelhoGameRadar
                    )
                }
            }

            pesquisa.isBlank() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Pesquisa os teus jogos favoritos para começares.",
                        color = TextoSecundario,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            jogos.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Não foram encontrados jogos.",
                        color = TextoSecundario
                    )
                }
            }

            else -> {

                Text(
                    "${jogos.size} resultados encontrados",
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 4.dp
                    )
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = jogos,
                        key = { it.id }
                    ) { jogo ->
                        CartaoJogo(
                            jogo = jogo,
                            onClick = {
                                jogoSelecionado = jogo
                            }
                        )
                    }
                }
            }
        }
    }
}

// CARTÃO DE CADA JOGO
@Composable
fun CartaoJogo(
    jogo: Jogo,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = PretoCartao
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = jogo.imagem,
                contentDescription = jogo.nome,
                modifier = Modifier
                    .width(125.dp)
                    .height(65.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    jogo.nome,
                    color = TextoBranco,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    "VER DETALHES →",
                    color = VermelhoGameRadar,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// ECRÃ COM OS DETALHES DO JOGO
@Composable
fun EcraDetalhesJogo(
    jogo: Jogo,
    carregando: Boolean,
    erro: String?,
    onVoltar: () -> Unit
) {

    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
    ) {

        // BOTÃO VOLTAR
        Text(
            "← VOLTAR À BIBLIOTECA",
            color = VermelhoGameRadar,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier
                .clickable { onVoltar() }
                .padding(
                    horizontal = 20.dp,
                    vertical = 20.dp
                )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {

            item {

                // IMAGEM DO JOGO
                AsyncImage(
                    model = jogo.imagem,
                    contentDescription = jogo.nome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop
                )

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        "STEAM GAME DETAILS",
                        color = VermelhoGameRadar,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        jogo.nome,
                        color = TextoBranco,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Spacer(Modifier.height(20.dp))

                    if (carregando) {

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = VermelhoGameRadar
                            )
                        }

                        Text(
                            "A carregar informações do jogo...",
                            color = TextoSecundario,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    if (erro != null) {
                        Text(
                            erro,
                            color = VermelhoGameRadar,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    if (!carregando && erro == null) {

                        // PREÇO
                        Text(
                            "PREÇO",
                            color = VermelhoGameRadar,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Spacer(Modifier.height(6.dp))

                        Text(
                            jogo.preco.ifBlank { "Preço indisponível." },
                            color = TextoBranco,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(Modifier.height(22.dp))

                        HorizontalDivider(
                            color = Color(0xFF33333B)
                        )

                        Spacer(Modifier.height(18.dp))

                        // DESCRIÇÃO
                        Text(
                            "SOBRE O JOGO",
                            color = VermelhoGameRadar,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            jogo.descricao.ifBlank {
                                "Descrição indisponível."
                            },
                            color = TextoSecundario,
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Spacer(Modifier.height(22.dp))

                        HorizontalDivider(
                            color = Color(0xFF33333B)
                        )

                        Spacer(Modifier.height(18.dp))

                        // GÉNEROS
                        Text(
                            "GÉNEROS",
                            color = VermelhoGameRadar,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        if (jogo.generos.isNotEmpty()) {

                            Row(
                                modifier = Modifier.horizontalScroll(
                                    rememberScrollState()
                                ),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                jogo.generos.forEach { genero ->
                                    Surface(
                                        color = PretoCartao,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            genero,
                                            color = TextoBranco,
                                            modifier = Modifier.padding(
                                                horizontal = 12.dp,
                                                vertical = 8.dp
                                            ),
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    }
                                }
                            }

                        } else {
                            Text(
                                "Géneros indisponíveis.",
                                color = TextoSecundario
                            )
                        }

                        Spacer(Modifier.height(22.dp))

                        HorizontalDivider(
                            color = Color(0xFF33333B)
                        )

                        Spacer(Modifier.height(18.dp))

                        // DATA DE LANÇAMENTO
                        Text(
                            "DATA DE LANÇAMENTO",
                            color = VermelhoGameRadar,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            jogo.dataLancamento.ifBlank {
                                "Data indisponível."
                            },
                            color = TextoBranco,
                            style = MaterialTheme.typography.bodyLarge
                        )

                        Spacer(Modifier.height(28.dp))

                        // ABRIR NA STEAM
                        Button(
                            onClick = {
                                try {
                                    uriHandler.openUri(
                                        "https://store.steampowered.com/app/${jogo.id}/"
                                    )
                                } catch (_: Exception) {
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VermelhoGameRadar
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "VER NA STEAM",
                                color = TextoBranco,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Ecra03() {

    var promocoes by remember { mutableStateOf<List<Promocao>>(emptyList()) }
    var carregando by remember { mutableStateOf(true) }
    var erro by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        try {
            promocoes = PromocoesApi.obterPromocoes()
        } catch (e: Exception) {
            erro = e.message ?: "Não foi possível carregar as promoções."
        }

        carregando = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
            .padding(top = 20.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "GAME",
                color = TextoBranco,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                "RADAR",
                color = VermelhoGameRadar,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )
        }

        Text(
            "STEAM DEALS",
            color = TextoSecundario,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(start = 20.dp, top = 2.dp)
        )

        Spacer(Modifier.height(28.dp))

        Text(
            "Promoções",
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Text(
            "Descobre jogos com descontos na Steam.",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(
                horizontal = 20.dp,
                vertical = 6.dp
            )
        )

        Spacer(Modifier.height(20.dp))

        when {

            carregando -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = VermelhoGameRadar
                    )
                }
            }

            erro != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Erro ao carregar promoções:\n$erro",
                        color = VermelhoGameRadar
                    )
                }
            }

            promocoes.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "Não existem promoções disponíveis neste momento.",
                        color = TextoSecundario
                    )
                }
            }

            else -> {

                Text(
                    "${promocoes.size} promoções encontradas",
                    color = TextoSecundario,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 4.dp
                    )
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(
                        items = promocoes,
                        key = { it.id }
                    ) { promocao ->
                        CartaoPromocao(promocao)
                    }
                }
            }
        }
    }
}

@Composable
fun CartaoPromocao(promocao: Promocao) {

    val uriHandler = LocalUriHandler.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                uriHandler.openUri(
                    "https://store.steampowered.com/app/${promocao.id}/"
                )
            },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = PretoCartao
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {

        Column {

            Box {

                AsyncImage(
                    model = promocao.imagem,
                    contentDescription = promocao.nome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(175.dp),
                    contentScale = ContentScale.Crop
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    color = VermelhoGameRadar,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        "-${promocao.desconto}%",
                        color = TextoBranco,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Column(
                modifier = Modifier.padding(14.dp)
            ) {

                Text(
                    promocao.nome,
                    color = TextoBranco,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        promocao.precoOriginal,
                        color = TextoSecundario,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.width(10.dp))

                    Text(
                        promocao.precoAtual,
                        color = VermelhoGameRadar,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        "VER NA STEAM →",
                        color = VermelhoGameRadar,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
fun Ecra04() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PretoFundo)
            .padding(24.dp)
    ) {
        Text(
            "Definições",
            color = TextoBranco,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(Modifier.height(24.dp))

        Text(
            "APARÊNCIA",
            color = VermelhoGameRadar,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Tema",
            color = TextoBranco,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            "Escuro",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))

        HorizontalDivider(color = TextoSecundario.copy(alpha = 0.3f))

        Spacer(Modifier.height(24.dp))

        Text(
            "IDIOMA",
            color = VermelhoGameRadar,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Idioma da aplicação",
            color = TextoBranco,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            "Português",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(24.dp))

        HorizontalDivider(color = TextoSecundario.copy(alpha = 0.3f))

        Spacer(Modifier.height(24.dp))

        Text(
            "SOBRE",
            color = VermelhoGameRadar,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.titleSmall
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "GameRadar",
            color = TextoBranco,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            "Versão 1.0",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(Modifier.height(12.dp))

        Text(
            "Fonte de dados: Steam",
            color = TextoSecundario,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
