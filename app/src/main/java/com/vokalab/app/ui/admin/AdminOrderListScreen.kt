package com.vokalab.app.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.Order
import com.vokalab.app.model.OrderStatus
import com.vokalab.app.ui.components.ConfirmActionDialog
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.StatusPill
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioKpiTile
import com.vokalab.app.ui.theme.StatusError
import com.vokalab.app.ui.theme.StatusErrorContainer
import com.vokalab.app.ui.theme.StatusSuccess
import com.vokalab.app.ui.theme.StatusSuccessContainer
import com.vokalab.app.ui.theme.StatusWarning
import com.vokalab.app.ui.theme.StatusWarningContainer
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrderListScreen(
    viewModel: AdminOrderViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var orderToReject by remember { mutableStateOf<Order?>(null) }

    val approvedCount = uiState.orders.count { it.status == OrderStatus.APPROVED }

    LaunchedEffect(uiState.message, uiState.errorMessage) {
        val text = uiState.errorMessage ?: uiState.message
        if (!text.isNullOrBlank()) {
            snackbarHostState.showSnackbar(text)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text("Sipariş Takibi", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "ONAY · STOK İADESİ · DURUM",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StudioKpiTile(
                    label = "Bekleyen",
                    value = uiState.pendingCount.toString(),
                    accentColor = if (uiState.pendingCount > 0) StatusWarning else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = "Görüntülenen",
                    value = uiState.orders.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = "Onaylı",
                    value = approvedCount.toString(),
                    accentColor = StatusSuccess,
                    modifier = Modifier.weight(1f)
                )
            }

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = uiState.selectedStatus == null,
                        onClick = { viewModel.onStatusFilterSelected(null) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        label = { Text("Tümü") }
                    )
                }
                items(OrderStatus.entries) { status ->
                    FilterChip(
                        selected = uiState.selectedStatus == status,
                        onClick = { viewModel.onStatusFilterSelected(status) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        label = { Text(status.displayName) }
                    )
                }
            }

            when {
                uiState.isLoading -> LoadingView("Siparişler yükleniyor...")
                uiState.orders.isEmpty() -> EmptyStateView(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = "Sipariş Bulunamadı",
                    description = "Seçili filtreye uygun kullanıcı siparişi bulunmuyor."
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.orders, key = { it.id }) { order ->
                            AdminOrderCard(
                                order = order,
                                isBusy = uiState.isBusy,
                                onApprove = { viewModel.approveOrder(order) },
                                onReject = { orderToReject = order }
                            )
                        }
                    }
                }
            }
        }
    }

    orderToReject?.let { order ->
        ConfirmActionDialog(
            title = "Siparişi Reddet",
            message = "#${order.id.take(6).uppercase()} numaralı siparişi reddetmek istediğinize emin misiniz? Siparişteki ürünlerin stokları otomatik olarak geri eklenecektir.",
            confirmText = "Reddet ve Stoğu İade Et",
            isDestructive = true,
            onConfirm = {
                viewModel.rejectOrder(order)
                orderToReject = null
            },
            onDismiss = { orderToReject = null }
        )
    }
}

@Composable
private fun AdminOrderCard(
    order: Order,
    isBusy: Boolean,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    val (pillBg, pillFg) = when (order.status) {
        OrderStatus.PENDING -> StatusWarningContainer to StatusWarning
        OrderStatus.APPROVED -> StatusSuccessContainer to StatusSuccess
        OrderStatus.REJECTED -> StatusErrorContainer to StatusError
    }

    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "#${order.id.take(6).uppercase()}",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = StudioMonoFont,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${order.userFullName} · ${order.userEmail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = Formatters.formatDateTime(order.createdAt),
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = StudioMonoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(
                    text = order.status.displayName.uppercase(),
                    containerColor = pillBg,
                    contentColor = pillFg
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            order.items.forEach { item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${item.quantity}× ${item.productName}",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = Formatters.formatTry(item.lineTotalTry),
                        style = MaterialTheme.typography.bodyMedium,
                        fontFamily = StudioMonoFont
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline)

            if (order.shippingAddress.isNotBlank()) {
                Text(
                    text = "Adres: ${order.shippingAddress}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (order.note.isNotBlank()) {
                Text(
                    text = "Müşteri Notu: ${order.note}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("TOPLAM", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = Formatters.formatTry(order.totalTry),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = StudioMonoFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (order.status == OrderStatus.PENDING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reddet")
                    }
                    Button(
                        onClick = onApprove,
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Onayla")
                    }
                }
            }
        }
    }
}
