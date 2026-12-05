package com.vokalab.app.ui.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.model.Product
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.ProductImage
import com.vokalab.app.ui.components.StatusPill
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioSectionHeader
import com.vokalab.app.ui.theme.HardwareDisplayBg
import com.vokalab.app.ui.theme.StatusError
import com.vokalab.app.ui.theme.StatusErrorContainer
import com.vokalab.app.ui.theme.StatusSuccess
import com.vokalab.app.ui.theme.StatusSuccessContainer
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: String,
    productRepository: ProductRepository,
    cartMessage: String?,
    onClearCartMessage: () -> Unit,
    onAddToCart: (Product, Int) -> Unit,
    onBack: () -> Unit
) {
    val product by productRepository.observeProduct(productId)
        .collectAsStateWithLifecycle(initialValue = null)
    var selectedQty by remember(productId) { mutableIntStateOf(1) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(cartMessage) {
        if (!cartMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(cartMessage)
            onClearCartMessage()
        }
    }

    LaunchedEffect(product?.stock) {
        val stock = product?.stock ?: 1
        if (stock > 0 && selectedQty > stock) {
            selectedQty = stock
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = { Text("Ekipman Detayı") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val current = product
            if (current != null) {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Column {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "TOPLAM TUTAR",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = Formatters.formatTry(current.priceTry * selectedQty),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontFamily = StudioMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            Button(
                                onClick = { onAddToCart(current, selectedQty) },
                                enabled = current.isAvailableForPurchase,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (current.isAvailableForPurchase) "Sepete Ekle" else "Stokta Yok")
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        val current = product
        if (current == null) {
            EmptyStateView(
                icon = Icons.Rounded.Inventory2,
                title = "Ürün Yükleniyor veya Bulunamadı",
                description = "Ürün bilgisi getirilemediyse katalog ekranına dönebilirsiniz.",
                actionLabel = "Mağazaya Dön",
                onAction = onBack,
                modifier = Modifier.padding(innerPadding)
            )
            return@Scaffold
        }

        val gallery = current.images.ifEmpty { listOf("") }
        val pagerState = rememberPagerState(pageCount = { gallery.size })

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.25f)
                        .clip(RoundedCornerShape(18.dp))
                ) { page ->
                    ProductImage(
                        source = gallery[page],
                        contentDescription = current.name,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                if (gallery.size > 1) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(HardwareDisplayBg.copy(alpha = 0.82f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${gallery.size}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = StudioMonoFont,
                            color = Color(0xFFF3F1EC)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = current.category.uppercase(),
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        showDot = false
                    )
                    if (current.isAvailableForPurchase) {
                        StatusPill(
                            text = "STOKTA · ${current.stock} ADET",
                            containerColor = StatusSuccessContainer,
                            contentColor = StatusSuccess
                        )
                    } else {
                        StatusPill(
                            text = "SATIŞ DIŞI",
                            containerColor = StatusErrorContainer,
                            contentColor = StatusError
                        )
                    }
                }

                Text(
                    text = current.name,
                    style = MaterialTheme.typography.headlineMedium
                )

                Text(
                    text = Formatters.formatTry(current.priceTry),
                    style = MaterialTheme.typography.headlineSmall,
                    fontFamily = StudioMonoFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (current.isAvailableForPurchase) {
                    StudioCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "SİPARİŞ ADEDİ",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Maksimum ${current.stock} adet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (selectedQty > 1) selectedQty-- },
                                    enabled = selectedQty > 1
                                ) {
                                    Icon(Icons.Rounded.Remove, contentDescription = "Azalt")
                                }
                                Text(
                                    text = selectedQty.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = StudioMonoFont,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                IconButton(
                                    onClick = { if (selectedQty < current.stock) selectedQty++ },
                                    enabled = selectedQty < current.stock
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = "Artır")
                                }
                            }
                        }
                    }
                }

                StudioCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioSectionHeader(label = "Teknik Açıklama", trailing = "TL FİYAT")
                        Text(
                            text = current.description,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
