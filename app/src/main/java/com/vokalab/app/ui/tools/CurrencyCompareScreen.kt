package com.vokalab.app.ui.tools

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.Product
import com.vokalab.app.model.SupportedCurrencies
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.ProductImage
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyCompareScreen(
    viewModel: CurrencyCompareViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Kur Karşılaştırma", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = if (uiState.ratesDate.isNotBlank()) {
                                "Frankfurter API • Kur Tarihi: ${uiState.ratesDate}"
                            } else {
                                "Frankfurter Web API (TRY Bazlı)"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { viewModel.loadRates(forceRefresh = true) },
                        enabled = !uiState.isLoading
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Kurları yenile")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.ratesFromTry.isEmpty()) {
            LoadingView("Güncel döviz kurları alınıyor...", Modifier.padding(innerPadding))
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!uiState.errorMessage.isNullOrBlank()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = uiState.errorMessage.orEmpty(),
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { viewModel.loadRates(forceRefresh = true) }) {
                                Text("Tekrar Dene")
                            }
                        }
                    }
                }
            }

            // Para birimi seçici çipler
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Karşılaştırma Para Birimi", style = MaterialTheme.typography.titleSmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SupportedCurrencies.all) { option ->
                            FilterChip(
                                selected = uiState.selectedCurrency.code == option.code,
                                onClick = { viewModel.onCurrencySelected(option) },
                                label = { Text("${option.code} (${option.symbol})") }
                            )
                        }
                    }
                }
            }

            // Canlı Kur Özeti + Serbest TL Çevirici
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Serbest Tutar Çevirici (TL → ${uiState.selectedCurrency.code})",
                            style = MaterialTheme.typography.titleMedium
                        )

                        OutlinedTextField(
                            value = uiState.customTryInput,
                            onValueChange = viewModel::onCustomAmountChange,
                            label = { Text("TL Tutarı") },
                            prefix = { Text("₺ ") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        val converted = uiState.convertFromTry(uiState.parsedCustomTry)
                        val inverse = uiState.tryPerOneUnit(uiState.selectedCurrency.code)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${uiState.selectedCurrency.displayName} Karşılığı",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (inverse != null) {
                                    Text(
                                        text = "1 ${uiState.selectedCurrency.code} ≈ ${Formatters.formatTry(inverse)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = StudioMonoFont,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }

                            Text(
                                text = if (converted != null) {
                                    Formatters.formatCurrency(
                                        converted,
                                        uiState.selectedCurrency.symbol,
                                        uiState.selectedCurrency.code
                                    )
                                } else {
                                    "--"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = StudioMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        if (uiState.ratesFromTry.isNotEmpty()) {
                            HorizontalDivider()
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                SupportedCurrencies.all.forEach { option ->
                                    val unitTry = uiState.tryPerOneUnit(option.code)
                                    val value = uiState.convertFromTry(uiState.parsedCustomTry, option.code)
                                    if (unitTry != null && value != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${option.code} (1 ${option.code} = ${Formatters.formatTry(unitTry)})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = Formatters.formatCurrency(value, option.symbol, option.code),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = StudioMonoFont,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Mağaza Ürünleri Karşılaştırma Başlığı
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Mağaza Ekipmanları (${uiState.selectedCurrency.code} Karşılıkları)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Sipariş tutarının esası her zaman TL'dir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (uiState.products.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "Mağazada satışta ürün eklendikçe burada TL ve ${uiState.selectedCurrency.code} fiyat karşılaştırmaları otomatik listelenecektir.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            } else {
                items(uiState.products, key = { it.id }) { product ->
                    ProductCurrencyRow(
                        product = product,
                        convertedFormatted = uiState.convertFromTry(product.priceTry)?.let {
                            Formatters.formatCurrency(
                                it,
                                uiState.selectedCurrency.symbol,
                                uiState.selectedCurrency.code
                            )
                        } ?: "--"
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductCurrencyRow(
    product: Product,
    convertedFormatted: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProductImage(
                source = product.coverImage,
                contentDescription = product.name,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = Formatters.formatTry(product.priceTry),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = StudioMonoFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = convertedFormatted,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = StudioMonoFont,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
