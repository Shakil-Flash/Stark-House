package com.flash.starkhouse.presentation.screen.address

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.flash.starkhouse.data.local.datastore.AddressManager
import com.flash.starkhouse.domain.model.Address
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddressState(
    val addresses: List<Address> = emptyList(),
    val isLoading: Boolean = false,
    val showAddDialog: Boolean = false,
    val editingAddress: Address? = null
)

@HiltViewModel
class AddressViewModel @Inject constructor(
    private val addressManager: AddressManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddressState())
    val uiState: StateFlow<AddressState> = _uiState.asStateFlow()

    init {
        loadAddresses()
    }

    private fun loadAddresses() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            addressManager.getAddresses().collect { addresses ->
                _uiState.value = _uiState.value.copy(addresses = addresses, isLoading = false)
            }
        }
    }

    fun showAddDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = true, editingAddress = null)
    }

    fun showEditDialog(address: Address) {
        _uiState.value = _uiState.value.copy(showAddDialog = true, editingAddress = address)
    }

    fun hideDialog() {
        _uiState.value = _uiState.value.copy(showAddDialog = false, editingAddress = null)
    }

    fun saveAddress(street: String, city: String, state: String, zipCode: String, country: String) {
        viewModelScope.launch {
            val editing = _uiState.value.editingAddress
            if (editing != null) {
                addressManager.updateAddress(editing.copy(
                    street = street, city = city, state = state, zipCode = zipCode, country = country
                ))
            } else {
                val newId = addressManager.getNextId()
                addressManager.addAddress(Address(
                    id = newId, street = street, city = city, state = state, zipCode = zipCode, country = country
                ))
            }
            hideDialog()
        }
    }

    fun deleteAddress(addressId: Int) {
        viewModelScope.launch {
            addressManager.deleteAddress(addressId)
        }
    }
}