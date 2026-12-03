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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.model.Product
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.ProductImage
import com.vokalab.app.ui.components.StatusPill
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
            TopAppBar(
                title = { Text("Ürün Detayı") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            val current = product
            if (current != null) {
                Surface(
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Toplam Tutar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = Formatters.formatTry(current.priceTry * selectedQty),
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = StudioMonoFont,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Button(
                            onClick = { onAddToCart(current, selectedQty) },
                            enabled = current.isAvailableForPurchase
                        ) {
                            Icon(Icons.Rounded.AddShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (current.isAvailableForPurchase) "Sepete Ekle" else "Stokta Yok")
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
                .padding(bottom = 16.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.3f)
            ) { page ->
                ProductImage(
                    source = gallery[page],
                    contentDescription = current.name,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (gallery.size > 1) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    repeat(gallery.size) { index ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .size(if (active) 9.dp else 7.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill(
                        text = current.category,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    if (current.isAvailableForPurchase) {
                        StatusPill(
                            text = "Stokta: ${current.stock} adet",
                            containerColor = StatusSuccessContainer,
                            contentColor = StatusSuccess
                        )
                    } else {
                        StatusPill(
                            text = "Satış Dışı / Stok Yok",
                            containerColor = StatusErrorContainer,
                            contentColor = StatusError
                        )
                    }
                }

                Text(
                    text = current.name,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = Formatters.formatTry(current.priceTry),
                    style = MaterialTheme.typography.headlineMedium,
                    fontFamily = StudioMonoFont,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                if (current.isAvailableForPurchase) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Sipariş Adedi", style = MaterialTheme.typography.titleSmall)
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

                HorizontalDivider()

                Text(
                    text = "Ürün Açıklaması ve Teknik Bilgiler",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = current.description,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
