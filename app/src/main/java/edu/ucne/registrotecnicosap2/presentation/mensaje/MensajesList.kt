package edu.ucne.registrotecnicosap2.presentation.mensaje

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucne.registrotecnicosap2.Data.Local.Entities.MensajeEntity
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.lazy.items

@Composable
fun TicketComentariosScreen(
    ticketId: Int,
    ticketAsunto: String = "",
    viewModel: MensajeViewModel = hiltViewModel(),
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(ticketId) {
        viewModel.onEvent(MensajeEvent.TicketIdChange(ticketId))
    }

    TicketComentariosBodyScreen(
        uiState = uiState,
        ticketAsunto = ticketAsunto,
        onBack = onBack,
        onEvent = viewModel::onEvent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketComentariosBodyScreen(
    uiState: MensajeUiState,
    ticketAsunto: String,
    onBack: () -> Unit,
    onEvent: (MensajeEvent) -> Unit
) {
    var autorNombre by remember { mutableStateOf("") }
    var tipoAutor by remember { mutableStateOf("Owner") }
    var contenido by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    val tiposAutor = listOf("Operator", "Owner")

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            contenido = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Comentarios del Ticket",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = ticketAsunto,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Lista de comentarios
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                reverseLayout = true, // Los más recientes arriba
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(uiState.mensajes) { mensaje ->
                    MensajeCard(mensaje = mensaje)
                }
            }

            // Formulario para nuevo comentario
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Nuevo Comentario",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Nombre del autor
                    OutlinedTextField(
                        value = autorNombre,
                        onValueChange = {
                            autorNombre = it
                            onEvent(MensajeEvent.AutorNombreChange(it))
                        },
                        label = { Text("Nombre") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Tipo de autor
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = tipoAutor,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Tipo") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            tiposAutor.forEach { tipo ->
                                DropdownMenuItem(
                                    text = { Text(tipo) },
                                    onClick = {
                                        tipoAutor = tipo
                                        onEvent(MensajeEvent.TipoAutorChange(tipo))
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Contenido del mensaje
                    OutlinedTextField(
                        value = contenido,
                        onValueChange = {
                            contenido = it
                            onEvent(MensajeEvent.ContenidoChange(it))
                        },
                        label = { Text("Mensaje") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 6
                    )

                    if (uiState.errorMessages.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.errorMessages,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Botón enviar
                    Button(
                        onClick = {
                            onEvent(MensajeEvent.Save)
                        },
                        modifier = Modifier.align(Alignment.End),
                        enabled = autorNombre.isNotBlank() && contenido.isNotBlank()
                    ) {
                        Icon(Icons.Default.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Enviar")
                    }
                }
            }
        }
    }
}

@Composable
fun MensajeCard(mensaje: MensajeEntity) {
    val backgroundColor = when (mensaje.tipoAutor) {
        "Operator" -> MaterialTheme.colorScheme.primaryContainer
        "Owner" -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val labelColor = when (mensaje.tipoAutor) {
        "Operator" -> MaterialTheme.colorScheme.primary
        "Owner" -> MaterialTheme.colorScheme.secondary
        "Tecnico" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val dateFormatted = try {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        formatter.format(mensaje.fecha)
    } catch (e: Exception) {
        "Fecha inválida"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = labelColor
                    ) {
                        Text(
                            text = mensaje.tipoAutor,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = mensaje.autorNombre,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = mensaje.contenido,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}