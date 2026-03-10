package com.example.contactos_app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.contactos_app.data.local.ContactEntity
import com.example.contactos_app.repository.ContactRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ContactViewModel(
    private val repository: ContactRepository
) : ViewModel() {

    val contacts: StateFlow<List<ContactEntity>> =
        repository.getAllContacts().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertContact(name: String, phone: String, email: String, imageUri: String?) {
        viewModelScope.launch {
            val contact = ContactEntity(
                name = name,
                phone = phone,
                email = email,
                imageUri = imageUri
            )
            repository.insertContact(contact)
        }
    }

    fun updateContact(id: Int, name: String, phone: String, email: String, imageUri: String?) {
        viewModelScope.launch {
            val contact = ContactEntity(
                id = id,
                name = name,
                phone = phone,
                email = email,
                imageUri = imageUri
            )
            repository.updateContact(contact)
        }
    }

    suspend fun getContactById(id: Int): ContactEntity? {
        return repository.getContactById(id)
    }

    fun deleteContact(contact: ContactEntity) {
        viewModelScope.launch {
            repository.deleteContact(contact)
        }
    }
}

class ContactViewModelFactory(
    private val repository: ContactRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ContactViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ContactViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}