// TicketListScreen.kt
package edu.ucne.registrotecnicosap2.presentation.ticket

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import edu.ucne.registrotecnicosap2.Data.Local.Entities.PrioridadEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.TecnicoEntity
import edu.ucne.registrotecnicosap2.Data.Local.Entities.TicketEntity
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun TicketListScreen(
    viewModel: TicketViewModel = hiltViewModel(),
    onEdit: (Int?) -> Unit,
    createTicket: () -> Unit,
    onViewComments: (Int, String) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TicketListBodyScreen(
        uiState = uiState,
        createTicket = createTicket,
        onEdit = onEdit,
        onDelete = { id ->
            viewModel.onEvent(TicketEvent.ticketIdChage(id))
            viewModel.onEvent(TicketEvent.Delete)
        },
        onViewComments = onViewComments
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicketListBodyScreen(
    uiState: TicketUiState,
    createTicket: () -> Unit,
    onEdit: (Int?) -> Unit,
    onDelete: (Int) -> Unit,
    onViewComments: (Int, String) -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }
    var ticketId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Lista de tickets",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { createTicket() }) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar Nuevo")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
                .padding(12.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxSize(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(uiState.tickets) { ticket ->
                        TicketRow(
                            ticket = ticket,
                            prioridadList = uiState.prioridades,
                            tecnicoList = uiState.tecnicos,
                            onEdit = onEdit,
                            onDelete = {
                                ticketId = it
                                showDialog = true
                            },
                            onViewComments = onViewComments
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        if (showDialog) {
            val ticket = uiState.tickets.firstOrNull { it?.ticketId == ticketId }

            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text("Confirmar eliminación") },
                text = { Text("¿Estás seguro de que deseas eliminar el ticket \"${ticket?.asunto}\"?") },
                confirmButton = {
                    TextButton(onClick = {
                        ticket?.let { onDelete(it.ticketId!!) }
                        showDialog = false
                    }) {
                        Text("Sí")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

@Composable
fun TicketRow(
    ticket: TicketEntity?,
    prioridadList: List<PrioridadEntity?>,
    tecnicoList: List<TecnicoEntity?>,
    onEdit: (Int?) -> Unit,
    onDelete: (Int?) -> Unit,
    onViewComments: (Int, String) -> Unit
) {
    val tecnicoNombre = tecnicoList.find { it?.tecnicoId == ticket?.tecnicoId }?.nombre ?: "Desconocido"
    val prioridadNombre = prioridadList.find { it?.prioridadId == ticket?.prioridadId }?.descripcion ?: "Desconocida"

    val dateFormatted = try {
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        formatter.format(ticket?.fecha)
    } catch (e: Exception) {
        "Fecha inválida"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.background
        ),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            // Primera fila: Número de ticket y fecha
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Ticket #: ${ticket?.ticketId}",
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = dateFormatted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Información del cliente y asunto
            Text(
                text = "Cliente: ${ticket?.cliente ?: ""}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Asunto: ${ticket?.asunto ?: ""}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Fila de botones de acción
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = {
                        ticket?.ticketId?.let { id ->
                            onViewComments(id, ticket.asunto ?: "")
                        }
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Comentarios",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = { onEdit(ticket?.ticketId) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                IconButton(
                    onClick = { onDelete(ticket?.ticketId) },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}