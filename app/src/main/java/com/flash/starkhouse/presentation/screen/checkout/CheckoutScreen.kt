package com.flash.starkhouse.presentation.screen.checkout

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.flash.starkhouse.data.local.database.CartItemEntity
import com.flash.starkhouse.data.local.datastore.AddressManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    onBack: () -> Unit,
    onOrderPlaced: () -> Unit,
    viewModel: CheckoutViewModel = hiltViewModel(),
    addressManager: AddressManager
) {
    val uiState by viewModel.uiState.collectAsState()
    val addresses by addressManager.getAddresses().collectAsState(initial = emptyList())

    LaunchedEffect(uiState.orderPlaced) {
        if (uiState.orderPlaced) {
            onOrderPlaced()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Checkout") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Back") }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Delivery Address", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                if (addresses.isEmpty()) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text("No addresses. Please add an address first.", modifier = Modifier.padding(16.dp))
                    }
                } else {
                    addresses.forEach { address ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = uiState.selectedAddressId == address.id,
                                onClick = { viewModel.selectAddress(address.id) }
                            )
                            Column {
                                Text(address.street)
                                Text("${address.city}, ${address.state} ${address.zipCode}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                Text("Payment Method", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.selectPaymentMethod("card") }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.selectedPaymentMethod == "card",
                            onClick = { viewModel.selectPaymentMethod("card") }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Credit Card")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { viewModel.selectPaymentMethod("cash") }
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = uiState.selectedPaymentMethod == "cash",
                            onClick = { viewModel.selectPaymentMethod("cash") }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cash on Delivery")
                    }
                }
            }

            item {
                Text("Order Summary", style = MaterialTheme.typography.titleMedium)
            }

            items(uiState.cartItems) { item ->
                CartItemRow(item)
            }

            item {
                Divider()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total", style = MaterialTheme.typography.titleMedium)
                    Text("$${String.format("%.2f", uiState.total)}", style = MaterialTheme.typography.titleMedium)
                }
            }

            item {
                uiState.error?.let { error ->
                    Text(error, color = MaterialTheme.colorScheme.error)
                }
                Button(
                    onClick = { viewModel.placeOrder() },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isProcessing && addresses.isNotEmpty()
                ) {
                    if (uiState.isProcessing) {
                        CircularProgressIndicator()
                    } else {
                        Text("Place Order")
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(item: CartItemEntity) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.height(80.dp)) {
            AsyncImage(
                model = item.image,
                contentDescription = item.name,
                modifier = Modifier.width(80.dp),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f).padding(8.dp)) {
                Text(item.name, style = MaterialTheme.typography.bodyMedium)
                Text("Qty: ${item.quantity}", style = MaterialTheme.typography.bodySmall)
            }
            Text("$${String.format("%.2f", item.price * item.quantity)}", modifier = Modifier.padding(8.dp))
        }
    }
}