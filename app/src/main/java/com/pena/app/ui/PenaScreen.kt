package com.pena.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pena.app.data.ItemPena
import com.pena.app.ui.theme.DarkBackground
import com.pena.app.ui.theme.DarkSurface
import com.pena.app.ui.theme.FeatherGold
import com.pena.app.ui.theme.PostponeAmber
import com.pena.app.ui.theme.SubduedGray
import com.pena.app.ui.theme.SubtleBorder
import com.pena.app.ui.theme.SuccessGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AbaVisualizacao {
    BRIEFING,
    HISTORICO
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PenaScreen(
    viewModel: PenaViewModel,
    modifier: Modifier = Modifier
) {
    val itensHoje by viewModel.itensParaHoje.collectAsState()
    val itensConcluidos by viewModel.itensConcluidos.collectAsState()
    var abaAtiva by remember { mutableStateOf(AbaVisualizacao.BRIEFING) }
    var textoInput by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    var itemParaReagendar by remember { mutableStateOf<ItemPena?>(null) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PENA",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 2.sp,
                                color = FeatherGold
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "🪶",
                            fontSize = 16.sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            abaAtiva = if (abaAtiva == AbaVisualizacao.BRIEFING) {
                                AbaVisualizacao.HISTORICO
                            } else {
                                AbaVisualizacao.BRIEFING
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (abaAtiva == AbaVisualizacao.BRIEFING) Icons.Default.History else Icons.Default.Edit,
                            contentDescription = "Alternar Histórico",
                            tint = if (abaAtiva == AbaVisualizacao.HISTORICO) FeatherGold else SubduedGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        bottomBar = {
            // A Captura Relâmpago (Fixa na parte inferior)
            Surface(
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = textoInput,
                        onValueChange = { textoInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(focusRequester),
                        placeholder = {
                            Text(
                                "Escreva e dê Enter...",
                                color = SubduedGray,
                                fontSize = 15.sp
                            )
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(
                            onSend = {
                                if (textoInput.isNotBlank()) {
                                    viewModel.salvarItem(textoInput)
                                    textoInput = ""
                                }
                            }
                        )
                    )

                    IconButton(
                        onClick = {
                            if (textoInput.isNotBlank()) {
                                viewModel.salvarItem(textoInput)
                                textoInput = ""
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Lançar na Mesa",
                            tint = if (textoInput.isNotBlank()) FeatherGold else SubduedGray
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (abaAtiva) {
                AbaVisualizacao.BRIEFING -> {
                    BriefingView(
                        itens = itensHoje,
                        onConcluir = { viewModel.concluir(it) },
                        onAdiar = { viewModel.adiarParaAmanha(it) },
                        onItemClick = { itemParaReagendar = it }
                    )
                }
                AbaVisualizacao.HISTORICO -> {
                    HistoricoView(
                        itens = itensConcluidos,
                        onDeletar = { viewModel.deletar(it) }
                    )
                }
            }
        }
    }

    itemParaReagendar?.let { item ->
        DialogoReagendamento(
            item = item,
            onDismiss = { itemParaReagendar = null },
            onConfirmar = { novaData, recorrente ->
                viewModel.reagendar(item, novaData, recorrente)
                itemParaReagendar = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BriefingView(
    itens: List<ItemPena>,
    onConcluir: (ItemPena) -> Unit,
    onAdiar: (ItemPena) -> Unit,
    onItemClick: (ItemPena) -> Unit,
    modifier: Modifier = Modifier
) {
    if (itens.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "A mesa está limpa.",
                    style = MaterialTheme.typography.titleMedium,
                    color = SubduedGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Digite algo abaixo para registrar em 3 segundos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SubduedGray.copy(alpha = 0.7f)
                )
            }
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(
                items = itens,
                key = { it.id }
            ) { item ->
                val dismissState = rememberSwipeToDismissBoxState(
                    confirmValueChange = { dismissValue ->
                        when (dismissValue) {
                            SwipeToDismissBoxValue.StartToEnd -> {
                                onConcluir(item)
                                true
                            }
                            SwipeToDismissBoxValue.EndToStart -> {
                                onAdiar(item)
                                true
                            }
                            SwipeToDismissBoxValue.Settled -> false
                        }
                    }
                )

                SwipeToDismissBox(
                    state = dismissState,
                    backgroundContent = {
                        val color by animateColorAsState(
                            targetValue = when (dismissState.targetValue) {
                                SwipeToDismissBoxValue.StartToEnd -> SuccessGreen
                                SwipeToDismissBoxValue.EndToStart -> PostponeAmber
                                else -> Color.Transparent
                            },
                            label = "SwipeBackground"
                        )

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color, RoundedCornerShape(12.dp))
                                .padding(horizontal = 20.dp),
                            contentAlignment = when (dismissState.targetValue) {
                                SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                                else -> Alignment.CenterEnd
                            }
                        ) {
                            Icon(
                                imageVector = when (dismissState.targetValue) {
                                    SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Check
                                    else -> Icons.Default.Schedule
                                },
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                ) {
                    CardItemPena(
                        item = item,
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
fun CardItemPena(
    item: ItemPena,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.conteudo,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                if (item.recorrenteDiario) {
                    Text(
                        text = "Diário",
                        style = MaterialTheme.typography.labelSmall,
                        color = FeatherGold
                    )
                }
            }

            // Alerta discreto de Lista Zumbi (adiado 5+ vezes)
            if (item.adiamentosCount >= 5) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Empacado (adiado ${item.adiamentosCount}x)",
                    style = MaterialTheme.typography.labelSmall,
                    color = PostponeAmber
                )
            }
        }
    }
}

@Composable
fun HistoricoView(
    itens: List<ItemPena>,
    onDeletar: (ItemPena) -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("dd/MM - HH:mm", Locale.getDefault()) }

    if (itens.isEmpty()) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Nenhuma pendência concluída ainda.",
                color = SubduedGray
            )
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(itens, key = { it.id }) { item ->
                Card(
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.6f)),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SubtleBorder.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.conteudo,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = SubduedGray
                            )
                            item.concluidoEm?.let {
                                Text(
                                    text = "Feito em ${dateFormat.format(Date(it))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SubduedGray.copy(alpha = 0.7f)
                                )
                            }
                        }

                        IconButton(onClick = { onDeletar(item) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Deletar",
                                tint = SubduedGray
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoReagendamento(
    item: ItemPena,
    onDismiss: () -> Unit,
    onConfirmar: (novaData: Long, recorrente: Boolean) -> Unit
) {
    var recorrente by remember { mutableStateOf(item.recorrenteDiario) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text("Reagendar", color = FeatherGold)
        },
        text = {
            Column {
                Text(
                    text = item.conteudo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { recorrente = !recorrente }
                ) {
                    Checkbox(
                        checked = recorrente,
                        onCheckedChange = { recorrente = it },
                        colors = CheckboxDefaults.colors(checkedColor = FeatherGold)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Repetir todos os dias", color = MaterialTheme.colorScheme.onBackground)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    // Por padrão empurra para a próxima semana (7 dias)
                    val semanaQueVem = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, 7)
                        set(Calendar.HOUR_OF_DAY, 8)
                        set(Calendar.MINUTE, 0)
                    }.timeInMillis
                    onConfirmar(semanaQueVem, recorrente)
                }
            ) {
                Text("Em 7 dias", color = FeatherGold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = SubduedGray)
            }
        }
    )
}
