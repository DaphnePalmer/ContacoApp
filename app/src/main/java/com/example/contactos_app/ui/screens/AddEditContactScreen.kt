package com.example.contactos_app.ui.screens

import android.net.Uri
import android.util.Patterns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.contactos_app.viewmodel.ContactViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditContactScreen(
    isEditing: Boolean,
    contactId: Int,
    contactViewModel: ContactViewModel,
    onBackClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
    }

    LaunchedEffect(isEditing, contactId) {
        if (isEditing && contactId != 0) {
            val contact = contactViewModel.getContactById(contactId)
            if (contact != null) {
                name = contact.name
                phone = contact.phone
                email = contact.email
                imageUri = contact.imageUri?.let { Uri.parse(it) }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F9))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(270.dp)
                .background(Color(0xFF5C6BC0))
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.padding(start = 12.dp, top = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Regresar",
                    tint = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (imageUri != null) {
                        AsyncImage(
                            model = imageUri,
                            contentDescription = "Foto del contacto",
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
                                imageVector = Icons.Default.Person,
                                contentDescription = "Imagen por defecto",
                                tint = Color(0xFF3949AB),
                                modifier = Modifier.size(70.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Cambiar foto",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.clickable {
                            imagePickerLauncher.launch("image/*")
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = if (name.isBlank()) {
                        if (isEditing) "Editar Contacto" else "Nuevo Contacto"
                    } else {
                        name
                    },
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(y = 285.dp)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.Top
        ) {
            ContactField(
                value = name,
                onValueChange = { input ->

                    val lettersOnly = input.filter { it.isLetter() || it.isWhitespace() }

                    if (lettersOnly.length <= 15) {
                        name = lettersOnly
                    }

                    nameError = false
                },
                label = "Nombre",
                icon = Icons.Default.Person,
                isError = nameError
            )

            Spacer(modifier = Modifier.height(12.dp))

            ContactField(
                value = email,
                onValueChange = {
                    email = it
                    emailError = false
                },
                label = "Correo",
                icon = Icons.Default.Email,
                isError = emailError,
                keyboardType = KeyboardType.Email
            )

            Spacer(modifier = Modifier.height(12.dp))

            ContactField(
                value = phone,
                onValueChange = { input ->

                    val digitsOnly = input.filter { it.isDigit() }

                    if (digitsOnly.length <= 10) {
                        phone = digitsOnly
                    }

                    phoneError = false
                },
                label = "Móvil",
                icon = Icons.Default.Phone,
                isError = phoneError,
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(28.dp))

            Button(
                onClick = {
                    nameError = name.isBlank() || name.length < 3
                    phoneError = phone.length != 10
                    emailError = email.isBlank() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()

                    if (!nameError && !phoneError && !emailError) {
                        if (isEditing) {
                            contactViewModel.updateContact(
                                id = contactId,
                                name = name,
                                phone = phone,
                                email = email,
                                imageUri = imageUri?.toString()
                            )
                        } else {
                            contactViewModel.insertContact(
                                name = name,
                                phone = phone,
                                email = email,
                                imageUri = imageUri?.toString()
                            )
                        }
                        onSaveClick()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5C6BC0),
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = if (isEditing) "Actualizar" else "Guardar",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (nameError) {
                Text(
                    text = "El nombre debe tener solo letras (máx. 15)",
                    color = Color(0xFFD32F2F)
                )
            }

            if (phoneError) {
                Text(
                    text = "El teléfono es obligatorio y solo debe contener 10 numeros",
                    color = Color(0xFFD32F2F)
                )
            }

            if (emailError) {
                Text(
                    text = "Ingresa un correo válido",
                    color = Color(0xFFD32F2F)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isError: Boolean,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(
                text = label,
                color = Color(0xFF6B7280)
            )
        },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF4B5563)
            )
        },
        singleLine = true,
        isError = isError,
        shape = RoundedCornerShape(12.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            color = Color(0xFF111827)
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF9CA3AF),
            unfocusedBorderColor = Color(0xFF9CA3AF),
            focusedLabelColor = Color(0xFF6B7280),
            unfocusedLabelColor = Color(0xFF6B7280),
            cursorColor = Color(0xFF5C6BC0),
            errorBorderColor = Color(0xFFD32F2F),
            errorLabelColor = Color(0xFFD32F2F)
        )
    )
}