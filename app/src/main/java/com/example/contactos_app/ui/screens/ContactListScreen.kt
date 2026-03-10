package com.example.contactos_app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.contactos_app.data.local.ContactEntity
import com.example.contactos_app.viewmodel.ContactViewModel
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    contactViewModel: ContactViewModel,
    onContactClick: (Int) -> Unit,
    onAddClick: () -> Unit,
    onRefreshClick: () -> Unit = {}
) {
    val contactList by contactViewModel.contacts.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredContacts = remember(contactList, searchQuery) {
        if (searchQuery.isBlank()) {
            contactList.sortedBy { it.name.lowercase() }
        } else {
            val query = searchQuery.trim().lowercase()

            contactList
                .map { contact ->
                    val name = contact.name.lowercase()
                    val email = contact.email.lowercase()
                    val phone = contact.phone.lowercase()

                    val score = calculateSearchScore(
                        query = query,
                        name = name,
                        email = email,
                        phone = phone
                    )

                    contact to score
                }
                .filter { (_, score) -> score > 0 }
                .sortedWith(
                    compareByDescending<Pair<ContactEntity, Int>> { it.second }
                        .thenBy { it.first.name.lowercase() }
                )
                .map { it.first }
        }
    }

    val groupedContacts = filteredContacts
        .groupBy {
            it.name.firstOrNull()?.uppercaseChar()?.toString() ?: "#"
        }
        .toSortedMap()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Contactos",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2D2D2D)
                    )
                },
                actions = {
                    IconButton(onClick = onRefreshClick) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar",
                            tint = Color(0xFF7C86D8)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color(0xFFF5F5F9)
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Color(0xFF6C7BD9),
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar contacto"
                )
            }
        },
        containerColor = Color(0xFFF5F5F9)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = {
                    Text("Buscar contacto")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar"
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6C7BD9),
                    unfocusedBorderColor = Color(0xFFD1D5DB),
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    cursorColor = Color(0xFF6C7BD9)
                )
            )

            if (filteredContacts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isBlank())
                            "No hay contactos guardados"
                        else
                            "No se encontraron coincidencias",
                        color = Color(0xFF6B7280)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    groupedContacts.forEach { (letter, contacts) ->
                        item {
                            AlphabetHeader(letter = letter)
                        }

                        items(contacts, key = { it.id }) { contact ->
                            ContactItemModern(
                                contact = contact,
                                onClick = { onContactClick(contact.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun calculateSearchScore(
    query: String,
    name: String,
    email: String,
    phone: String
): Int {
    var score = 0

    if (name == query) score += 100
    if (name.startsWith(query)) score += 80
    if (name.contains(query)) score += 60

    if (email.contains(query)) score += 40
    if (phone.contains(query)) score += 30

    val nameWords = name.split(" ")
    for (word in nameWords) {
        if (word.startsWith(query)) score += 50
        if (word.contains(query)) score += 35

        val similarity = similarityScore(query, word)
        if (similarity >= 0.6) {
            score += (similarity * 40).toInt()
        }
    }

    // ayuda con coincidencias por terminación, por ejemplo glor -> flor
    if (query.length >= 2) {
        val queryEnding2 = query.takeLast(2)
        val queryEnding3 = if (query.length >= 3) query.takeLast(3) else ""

        for (word in nameWords) {
            if (word.endsWith(queryEnding2)) score += 18
            if (queryEnding3.isNotBlank() && word.endsWith(queryEnding3)) score += 28
        }
    }

    return score
}

private fun similarityScore(a: String, b: String): Double {
    val distance = levenshteinDistance(a, b)
    val maxLength = max(a.length, b.length)
    if (maxLength == 0) return 1.0
    return 1.0 - (distance.toDouble() / maxLength.toDouble())
}

private fun levenshteinDistance(a: String, b: String): Int {
    val dp = Array(a.length + 1) { IntArray(b.length + 1) }

    for (i in 0..a.length) dp[i][0] = i
    for (j in 0..b.length) dp[0][j] = j

    for (i in 1..a.length) {
        for (j in 1..b.length) {
            val cost = if (a[i - 1] == b[j - 1]) 0 else 1
            dp[i][j] = minOf(
                dp[i - 1][j] + 1,
                dp[i][j - 1] + 1,
                dp[i - 1][j - 1] + cost
            )
        }
    }

    return dp[a.length][b.length]
}

@Composable
fun AlphabetHeader(letter: String) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(Color(0xFFE3E7FF)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = Color(0xFF6C7BD9),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ContactItemModern(
    contact: ContactEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(contact = contact)

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = contact.name,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2D2D2D)
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = if (contact.email.isNotBlank()) contact.email else contact.phone,
                    color = Color(0xFF8B8FA3)
                )
            }
        }
    }
}

@Composable
fun ContactAvatar(contact: ContactEntity) {
    if (!contact.imageUri.isNullOrBlank()) {
        AsyncImage(
            model = contact.imageUri,
            contentDescription = "Foto del contacto",
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color(0xFFE3E7FF)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.name.firstOrNull()?.uppercase() ?: "?",
                color = Color(0xFF6C7BD9),
                fontWeight = FontWeight.Bold
            )
        }
    }
}