package com.example.contactos_app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.contactos_app.data.local.ContactEntity
import com.example.contactos_app.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    contactId: Int,
    contactViewModel: ContactViewModel,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit
) {

    val context = LocalContext.current

    val contactState = produceState<ContactEntity?>(initialValue = null, key1 = contactId) {
        value = contactViewModel.getContactById(contactId)
    }

    val contact = contactState.value
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (contact == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F9))
    ) {

        // HEADER AZUL
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(Color(0xFF5C6BC0))
        ) {

            // BOTON REGRESAR
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .padding(start = 16.dp, top = 16.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .align(Alignment.TopStart)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color(0xFF4B5563)
                )
            }

            // BOTONES EDITAR Y ELIMINAR
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 16.dp, top = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar")
                }

                IconButton(
                    onClick = { showDeleteDialog = true },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = Color.Red
                    )
                }
            }

            // FOTO Y NOMBRE
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 70.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                if (!contact.imageUri.isNullOrBlank()) {

                    AsyncImage(
                        model = contact.imageUri,
                        contentDescription = "Foto",
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                    )

                } else {

                    Box(
                        modifier = Modifier
                            .size(130.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE3E7FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Avatar",
                            modifier = Modifier.size(70.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = contact.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
        }

        // BOTONES LLAMAR Y CORREO
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 275.dp),
            horizontalArrangement = Arrangement.spacedBy(40.dp)
        ) {

            ActionCircleButton(
                icon = Icons.Default.Phone,
                label = "Llamar"
            ) {

                val intent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:${contact.phone}")
                }

                context.startActivity(intent)
            }

            ActionCircleButton(
                icon = Icons.Default.Email,
                label = "Correo"
            ) {

                val intent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:${contact.email}")
                }

                context.startActivity(intent)
            }
        }

        // TARJETA BLANCA
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 360.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(8.dp)
            ) {

                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    InfoRow(
                        icon = Icons.Default.Email,
                        title = "Correo Electrónico",
                        value = contact.email
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(14.dp))

                    InfoRow(
                        icon = Icons.Default.Phone,
                        title = "Teléfono",
                        value = contact.phone
                    )
                }
            }
        }

        // DIALOGO ELIMINAR
        if (showDeleteDialog) {

            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                confirmButton = {

                    TextButton(
                        onClick = {
                            contactViewModel.deleteContact(contact)
                            showDeleteDialog = false
                            onBackClick()
                        }
                    ) {
                        Text("Eliminar")
                    }
                },
                dismissButton = {

                    TextButton(
                        onClick = { showDeleteDialog = false }
                    ) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Eliminar contacto") },
                text = { Text("¿Seguro que deseas eliminar este contacto?") }
            )
        }
    }
}

@Composable
fun ActionCircleButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(60.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {

            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF5C6BC0),
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = label,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            color = Color(0xFF374151)
        )
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {

    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = Color(0xFF5C6BC0)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Column {

            Text(
                text = title,
                fontSize = 13.sp,
                color = Color.Gray
            )

            Text(
                text = value,
                fontWeight = FontWeight.Medium
            )
        }
    }
}