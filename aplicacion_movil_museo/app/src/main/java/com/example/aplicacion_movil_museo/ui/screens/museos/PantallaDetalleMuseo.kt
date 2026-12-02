package com.example.aplicacion_movil_museo.ui.screens.museos

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplicacion_movil_museo.data.models.UserRole
import com.example.aplicacion_movil_museo.data.repository.MuseoRepository
import com.example.aplicacion_movil_museo.viewmodel.PrincipalViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaDetalleMuseo(
    museumId: String,
    principalViewModel: PrincipalViewModel = viewModel(),
    onVolver: () -> Unit
) {
    val context = LocalContext.current
    val currentUser by principalViewModel.currentUser.collectAsState()
    val museums by principalViewModel.museums.collectAsState()
    val museum = museums.find { it.id == museumId } ?: museums.firstOrNull()

    var editDescription by remember(museum) { mutableStateOf(museum?.description ?: "") }
    var isEditing by remember { mutableStateOf(false) }
    var isPublished by remember { mutableStateOf(true) }
    var showSuccessMessage by remember { mutableStateOf(false) }

    val weatherInfo by principalViewModel.weatherState.collectAsState()
    val weatherError by principalViewModel.weatherError.collectAsState()

    LaunchedEffect(museum) {
        if (museum != null) {
            principalViewModel.loadWeather(museum.latitude, museum.longitude)
        }
    }

    if (museum == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Museo no encontrado")
        }
        return
    }

    val isFav = MuseoRepository.isFavorite(museum.id)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(museum.name) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { MuseoRepository.toggleFavorite(museum.id) }) {
                        Icon(
                            imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Header Image Box con Imagen Local del Museo (R.drawable.m3, etc.)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                if (museum.imageResId != 0) {
                    Image(
                        painter = painterResource(id = museum.imageResId),
                        contentDescription = museum.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Museum,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = museum.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SuggestionChip(
                    onClick = { },
                    label = { Text(museum.classification) },
                    icon = { Icon(Icons.Default.Category, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
                SuggestionChip(
                    onClick = { },
                    label = { Text("${museum.city}, ${museum.country}") },
                    icon = { Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(16.dp)) }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta de Clima en Vivo consumiendo API REST Externa (Open-Meteo via PrincipalViewModel)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (weatherError) Icons.Default.CloudOff else Icons.Default.WbSunny,
                        contentDescription = "Clima",
                        tint = if (weatherError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Clima en el Museo (API REST Externa)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        val temp = weatherInfo?.current_weather?.temperature
                        val wind = weatherInfo?.current_weather?.windspeed
                        if (weatherError) {
                            Text(
                                text = "Clima no disponible en este momento",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (temp != null) {
                            Text(
                                text = "Temperatura actual: ${temp}°C • Viento: ${wind} km/h",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Consultando estado del clima en ${museum.city}…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (weatherError) {
                        IconButton(onClick = { principalViewModel.loadWeather(museum.latitude, museum.longitude) }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Reintentar clima", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Seccion 1: ¿Qué es este museo?
            Text(
                text = "¿Qué es este museo?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            if (isEditing && (currentUser.role == UserRole.INVESTIGATOR || currentUser.role == UserRole.ADMIN)) {
                OutlinedTextField(
                    value = editDescription,
                    onValueChange = { editDescription = it },
                    label = { Text("Editar Reseña de Investigación") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        principalViewModel.updateMuseumDescription(museum.id, editDescription)
                        isEditing = false
                        showSuccessMessage = true
                    }
                ) {
                    Text("Guardar Cambios de Ficha")
                }
            } else {
                Text(
                    text = editDescription,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (showSuccessMessage) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Ficha museológica actualizada correctamente.",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Seccion 2: ¿Qué verás aquí?
            Text(
                text = "¿Qué verás aquí?",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Exposiciones patrimoniales, obras de arte de la categoría ${museum.classification}, colecciones históricas y recorridos temáticos representativos de ${museum.city}, ${museum.country}.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Seccion 3: Sitio Web Oficial / Enlace del Museo
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Sitio Web Oficial del Museo",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Accede a la página oficial del museo para consultar exposiciones, horarios e información actualizada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(museum.virtualTourUrl))
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback si la url no abre
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.Language, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Abrir Sitio Web del Museo")
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Role Controls
            when (currentUser.role) {
                UserRole.INVESTIGATOR -> {
                    Text(
                        text = "Acciones de Investigador",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { isEditing = !isEditing },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEditing) "Cancelar Edición" else "Corregir / Modificar Ficha")
                    }
                }

                UserRole.ADMIN -> {
                    Text(
                        text = "Gestión de Publicación (Admin)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Estado de Publicación: ${if (isPublished) "Publicado" else "Borrador"}")
                        Switch(
                            checked = isPublished,
                            onCheckedChange = { isPublished = it }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            principalViewModel.deleteMuseum(museum.id)
                            onVolver()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar Museo del Registro (Admin)")
                    }
                }

                UserRole.CLIENT -> {}
            }
        }
    }
}
