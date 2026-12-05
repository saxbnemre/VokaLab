package com.vokalab.app.ui.cart

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.CartItem
import com.vokalab.app.model.User
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.ProductImage
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioInlineAlert
import com.vokalab.app.ui.components.StudioSectionHeader
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    user: User,
    viewModel: CartViewModel,
    onNavigateToCatalog: () -> Unit,
    onNavigateToOrders: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var shippingAddress by rememberSaveable { mutableStateOf("") }
    var orderNote by rememberSaveable { mutableStateOf("") }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text("Sepetim", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "${uiState.totalItemCount} ÜRÜN · TL SİPARİŞ",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = StudioMonoFont,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                StudioInlineAlert(
                    message = uiState.errorMessage.orEmpty(),
                    isError = true,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            if (!uiState.message.isNullOrBlank()) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    StudioInlineAlert(message = uiState.message.orEmpty(), isError = false)
                    if (uiState.lastOrderId != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = {
                                viewModel.clearMessages()
                                onNavigateToOrders()
                            }) {
                                Text("Siparişlerime Git →")
                            }
                        }
                    }
                }
            }

            if (uiState.items.isEmpty()) {
                EmptyStateView(
                    icon = Icons.Rounded.ShoppingCart,
                    title = "Sepetin Şu An Boş",
                    description = "Mağazadan mikrofon, ses kartı veya stüdyo aksesuarlarını inceleyip sepete ekleyebilirsin.",
                    actionLabel = "Mağazayı Keşfet",
                    onAction = onNavigateToCatalog
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.items, key = { it.productId }) { item ->
                        CartItemRow(
                            item = item,
                            availableStock = uiState.stockByProductId[item.productId],
                            onIncrement = { viewModel.increment(item) },
                            onDecrement = { viewModel.decrement(item) },
                            onRemove = { viewModel.removeItem(item.productId) }
                        )
                    }

                    item {
                        StudioCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 16.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudioSectionHeader(
                                    label = "Sipariş Özeti",
                                    trailing = "${uiState.totalItemCount} ADET"
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Genel Toplam", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = Formatters.formatTry(uiState.totalTry),
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontFamily = StudioMonoFont,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline)

                                OutlinedTextField(
                                    value = shippingAddress,
                                    onValueChange = {
                                        shippingAddress = it
                                        viewModel.clearMessages()
                                    },
                                    label = { Text("Teslimat Adresi") },
                                    placeholder = { Text("Mahalle, sokak, bina no, ilçe / il") },
                                    minLines = 2,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = orderNote,
                                    onValueChange = { orderNote = it },
                                    label = { Text("Sipariş Notu (İsteğe bağlı)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = { viewModel.placeOrder(user, shippingAddress, orderNote) },
                                    enabled = !uiState.isSubmittingOrder,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                ) {
                                    if (uiState.isSubmittingOrder) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Text("Sipariş Ver (${Formatters.formatTry(uiState.totalTry)})")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    availableStock: Int?,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onRemove: () -> Unit
) {
    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                source = item.productImage,
                contentDescription = item.productName,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.productName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = Formatters.formatTry(item.lineTotalTry),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = StudioMonoFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Birim: ${Formatters.formatTry(item.unitPriceTry)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onDecrement, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Rounded.Remove, contentDescription = "Azalt")
                        }
                        Text(
                            text = item.quantity.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = StudioMonoFont,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        IconButton(
                            onClick = onIncrement,
                            enabled = availableStock == null || item.quantity < availableStock,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Artır")
                        }
                    }

                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Sepetten çıkar",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
