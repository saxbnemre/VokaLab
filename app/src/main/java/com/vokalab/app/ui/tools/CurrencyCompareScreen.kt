package com.vokalab.app.ui.tools

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.Product
import com.vokalab.app.model.SupportedCurrencies
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.ProductImage
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioInlineAlert
import com.vokalab.app.ui.components.StudioSectionHeader
import com.vokalab.app.ui.theme.HardwareDisplayBg
import com.vokalab.app.ui.theme.HardwareDisplayBorder
import com.vokalab.app.ui.theme.HardwareDisplayCream
import com.vokalab.app.ui.theme.HardwareDisplayMuted
import com.vokalab.app.ui.theme.HardwareDisplayStone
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
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text("Kur Karşılaştırma", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = if (uiState.ratesDate.isNotBlank()) {
                                    "FRANKFURTER API · ${uiState.ratesDate}"
                                } else {
                                    "FRANKFURTER WEB API · TRY BAZLI"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = StudioMonoFont,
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
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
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
                    StudioInlineAlert(message = uiState.errorMessage.orEmpty(), isError = true)
                }
            }

            // Para birimi seçici çipler
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudioSectionHeader(label = "Hedef Para Birimi", trailing = "ECB REFERANS")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(SupportedCurrencies.all) { option ->
                            FilterChip(
                                selected = uiState.selectedCurrency.code == option.code,
                                onClick = { viewModel.onCurrencySelected(option) },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                label = { Text("${option.code} · ${option.symbol}", fontFamily = StudioMonoFont) }
                            )
                        }
                    }
                }
            }

            // Donanım tarzı canlı kur + çevirici paneli
            item {
                val converted = uiState.convertFromTry(uiState.parsedCustomTry)
                val inverse = uiState.tryPerOneUnit(uiState.selectedCurrency.code)

                StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = HardwareDisplayBg,
                            border = BorderStroke(1.dp, HardwareDisplayBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "TRY → ${uiState.selectedCurrency.code}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = StudioMonoFont,
                                        color = HardwareDisplayMuted
                                    )
                                    if (inverse != null) {
                                        Text(
                                            text = "1 ${uiState.selectedCurrency.code} = ${Formatters.formatTry(inverse)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = StudioMonoFont,
                                            color = HardwareDisplayStone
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
                                    style = MaterialTheme.typography.displayLarge,
                                    fontFamily = StudioMonoFont,
                                    color = HardwareDisplayCream
                                )
                                Text(
                                    text = "${Formatters.formatTry(uiState.parsedCustomTry)} karşılığı (${uiState.selectedCurrency.displayName})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFD6D3CD)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = uiState.customTryInput,
                            onValueChange = viewModel::onCustomAmountChange,
                            label = { Text("Çevrilecek TL Tutarı") },
                            prefix = { Text("₺ ") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (uiState.ratesFromTry.isNotEmpty()) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SupportedCurrencies.all.forEach { option ->
                                    val unitTry = uiState.tryPerOneUnit(option.code)
                                    val value = uiState.convertFromTry(uiState.parsedCustomTry, option.code)
                                    if (unitTry != null && value != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "${option.code}  (1 ${option.code} = ${Formatters.formatTry(unitTry)})",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = Formatters.formatCurrency(value, option.symbol, option.code),
                                                style = MaterialTheme.typography.bodySmall,
                                                fontFamily = StudioMonoFont,
                                                fontWeight = FontWeight.Bold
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
                StudioSectionHeader(
                    label = "Mağaza Ekipmanları (${uiState.selectedCurrency.code})",
                    trailing = "ESAS TUTAR TL"
                )
            }

            if (uiState.products.isEmpty()) {
                item {
                    StudioCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 12.dp,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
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
    StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 14.dp) {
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
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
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
