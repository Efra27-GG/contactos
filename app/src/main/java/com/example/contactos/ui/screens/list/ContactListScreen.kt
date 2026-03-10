package com.example.contactos.ui.screens.list

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.example.contactos.data.local.ContactEntity
import com.example.contactos.viewmodel.ContactViewModel

private val FabBlue = Color(0xFF475C93)
private val LightBlueChip = Color(0xFFE0E8FC)
private val ScreenBg = Color(0xFFF7F4F8)
private val ScrollTrack = Color(0xFFD9DEEF)

sealed class ContactListRow {
    data class Header(val letter: String) : ContactListRow()
    data class Item(val contact: ContactEntity) : ContactListRow()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactListScreen(
    viewModel: ContactViewModel,
    onAddContact: () -> Unit,
    onContactClick: (Int) -> Unit
) {
    val contacts by viewModel.contacts.collectAsState()
    val context = LocalContext.current
    val listState = rememberLazyListState()

    var searchQuery by rememberSaveable { mutableStateOf("") }

    val normalizedQuery = searchQuery.trim()

    val filteredContacts = if (normalizedQuery.isEmpty()) {
        contacts
    } else {
        contacts.filter { contact ->
            contact.name.startsWith(normalizedQuery, ignoreCase = true) ||
                    contact.name.contains(normalizedQuery, ignoreCase = true) ||
                    contact.phone.contains(normalizedQuery) ||
                    contact.email.contains(normalizedQuery, ignoreCase = true)
        }
    }

    val groupedRows = buildList {
        val grouped = filteredContacts
            .groupBy {
                it.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "#"
            }
            .toSortedMap()

        grouped.forEach { (letter, contactList) ->
            add(ContactListRow.Header(letter))
            contactList.forEach { contact ->
                add(ContactListRow.Item(contact))
            }
        }
    }

    val currentLetter by remember(groupedRows, listState) {
        derivedStateOf {
            val index = listState.firstVisibleItemIndex
            val row = groupedRows.getOrNull(index)
            when (row) {
                is ContactListRow.Header -> row.letter
                is ContactListRow.Item -> row.contact.name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "#"
                null -> "#"
            }
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        topBar = {
            TopAppBar(
                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Contactos",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    Box(
                        modifier = Modifier
                            .padding(start = 14.dp)
                            .size(34.dp)
                    )
                },
                actions = {
                    Box(
                        modifier = Modifier
                            .padding(end = 14.dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(LightBlueChip),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                viewModel.refreshContacts()
                                Toast.makeText(
                                    context,
                                    "Lista actualizada",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Recargar contactos",
                                tint = FabBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBg,
                    titleContentColor = Color.Black
                ),
                modifier = Modifier.statusBarsPadding()
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddContact,
                containerColor = FabBlue,
                contentColor = Color.White
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Agregar contacto"
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ScreenBg)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 14.dp,
                    end = 14.dp,
                    top = 8.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        placeholder = {
                            Text("Buscar contacto")
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Buscar",
                                tint = FabBlue
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { searchQuery = "" }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Limpiar búsqueda",
                                        tint = FabBlue
                                    )
                                }
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FabBlue,
                            unfocusedBorderColor = LightBlueChip,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            cursorColor = FabBlue,
                            focusedPlaceholderColor = Color.Gray,
                            unfocusedPlaceholderColor = Color.Gray
                        )
                    )
                }

                if (contacts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No hay contactos aún",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.DarkGray
                            )
                        }
                    }
                } else if (filteredContacts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron contactos",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.DarkGray
                            )
                        }
                    }
                } else {
                    items(
                        items = groupedRows,
                        key = { row ->
                            when (row) {
                                is ContactListRow.Header -> "header_${row.letter}"
                                is ContactListRow.Item -> row.contact.id
                            }
                        }
                    ) { row ->
                        when (row) {
                            is ContactListRow.Header -> {
                                AlphabetHeader(letter = row.letter)
                            }

                            is ContactListRow.Item -> {
                                ContactListItem(
                                    contact = row.contact,
                                    onClick = {
                                        onContactClick(row.contact.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }

        }
    }
}

@Composable
private fun AlphabetHeader(letter: String) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(LightBlueChip),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = FabBlue,
            fontWeight = FontWeight.SemiBold
        )
    }
}
