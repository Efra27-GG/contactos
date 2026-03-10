package com.example.contactos.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.contactos.data.local.ContactEntity
import com.example.contactos.data.repository.ContactRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

class ContactViewModel(
    private val repository: ContactRepository
) : ViewModel() {

    val contacts = repository.getAllContacts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _selectedContact = MutableStateFlow<ContactEntity?>(null)
    val selectedContact: StateFlow<ContactEntity?> = _selectedContact.asStateFlow()

    fun loadContactById(contactId: Int) {
        viewModelScope.launch {
            _selectedContact.value = repository.getContactById(contactId)
        }
    }

    fun clearSelectedContact() {
        _selectedContact.value = null
    }

    fun insertContact(
        name: String,
        phone: String,
        email: String,
        imageUri: String?,
        onInserted: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val newContact = ContactEntity(
                name = name,
                phone = phone,
                email = email,
                imageUri = imageUri
            )
            val insertedId = repository.insertContact(newContact).toInt()
            onInserted(insertedId)
        }
    }

    fun updateContact(
        id: Int,
        name: String,
        phone: String,
        email: String,
        imageUri: String?,
        onUpdated: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val updatedContact = ContactEntity(
                id = id,
                name = name,
                phone = phone,
                email = email,
                imageUri = imageUri
            )
            repository.updateContact(updatedContact)
            onUpdated(id)
        }
    }

    fun deleteContact(contact: ContactEntity, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteContact(contact)
            onDeleted()
        }
    }

    fun refreshContacts() {
        // Room + Flow ya actualiza solo la lista.
        // Dejamos este método para el botón de recargar
        // y para mantener clara la intención de la UI.
    }
}