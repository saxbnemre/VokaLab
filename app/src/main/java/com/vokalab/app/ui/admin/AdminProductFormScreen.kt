package com.vokalab.app.ui.admin

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.model.Product
import com.vokalab.app.model.ProductCategory
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.ProductImage
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioInlineAlert
import com.vokalab.app.ui.components.StudioSectionHeader
import com.vokalab.app.util.ImageCompressionUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminProductFormScreen(
    productId: String?,
    productRepository: ProductRepository,
    viewModel: AdminProductViewModel,
    onBack: () -> Unit
) {
    val isEditMode = !productId.isNullOrBlank()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoadingInitial by remember(productId) { mutableStateOf(isEditMode) }
    var existingCreatedAt by remember(productId) { mutableStateOf(System.currentTimeMillis()) }

    var name by rememberSaveable(productId) { mutableStateOf("") }
    var description by rememberSaveable(productId) { mutableStateOf("") }
    var selectedCategory by rememberSaveable(productId) {
        mutableStateOf(ProductCategory.MICROPHONE.displayName)
    }
    var priceText by rememberSaveable(productId) { mutableStateOf("") }
    var stockText by rememberSaveable(productId) { mutableStateOf("1") }
    var isOnSale by rememberSaveable(productId) { mutableStateOf(true) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val images = remember(productId) { mutableStateListOf<String>() }
    var replaceIndex by remember { mutableIntStateOf(-1) }
    var isCompressingPhoto by remember { mutableStateOf(false) }

    LaunchedEffect(productId) {
        if (!productId.isNullOrBlank()) {
            isLoadingInitial = true
            productRepository.getProductOnce(productId).onSuccess { product ->
                if (product != null) {
                    name = product.name
                    description = product.description
                    selectedCategory = product.category
                    priceText = if (product.priceTry % 1.0 == 0.0) {
                        product.priceTry.toLong().toString()
                    } else {
                        product.priceTry.toString()
                    }
                    stockText = product.stock.toString()
                    isOnSale = product.isOnSale
                    existingCreatedAt = product.createdAt
                    images.clear()
                    images.addAll(product.images)
                }
            }
            isLoadingInitial = false
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            replaceIndex = -1
            return@rememberLauncherForActivityResult
        }

        scope.launch {
            isCompressingPhoto = true
            localValidationError = null
            val compressed = withContext(Dispatchers.IO) {
                ImageCompressionUtil.uriToCompressedDataUri(context, uri)
            }
            compressed.fold(
                onSuccess = { dataUri ->
                    if (replaceIndex in images.indices) {
                        images[replaceIndex] = dataUri
                    } else if (images.size < 4) {
                        images.add(dataUri)
                    } else {
                        localValidationError = "Bir ürüne en fazla 4 fotoğraf eklenebilir."
                    }
                },
                onFailure = { err ->
                    localValidationError = err.localizedMessage ?: "Fotoğraf işlenemedi."
                }
            )
            replaceIndex = -1
            isCompressingPhoto = false
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = { Text(if (isEditMode) "Ürünü Düzenle" else "Yeni Ürün Ekle") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                        }
                    }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            }
        }
    ) { innerPadding ->
        if (isLoadingInitial) {
            LoadingView("Ürün bilgileri getiriliyor...", Modifier.padding(innerPadding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val activeError = localValidationError ?: uiState.errorMessage
            if (!activeError.isNullOrBlank()) {
                StudioInlineAlert(message = activeError, isError = true)
            }

            // Fotoğraf Yönetimi (Ekle / Güncelle / Sil)
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudioSectionHeader(
                        label = "01 · Ürün Fotoğrafları",
                        trailing = "${images.size} / 4"
                    )

                    OutlinedButton(
                        onClick = {
                            replaceIndex = -1
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = images.size < 4 && !isCompressingPhoto,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Galeriden Fotoğraf Ekle")
                    }

                    if (isCompressingPhoto) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Fotoğraf optimize ediliyor...", style = MaterialTheme.typography.bodySmall)
                        }
                    }

                    if (images.isEmpty()) {
                        Text(
                            text = "En fazla 4 fotoğraf ekleyebilir, mevcut fotoğrafları değiştirebilir veya silebilirsiniz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            itemsIndexed(images) { index, imgSrc ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box {
                                        ProductImage(
                                            source = imgSrc,
                                            contentDescription = "Ürün fotoğrafı ${index + 1}",
                                            modifier = Modifier
                                                .size(100.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                replaceIndex = index
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.SwapHoriz,
                                                contentDescription = "Fotoğrafı güncelle",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(
                                            onClick = { images.removeAt(index) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.Delete,
                                                contentDescription = "Fotoğrafı sil",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Temel Ürün Bilgileri
            StudioCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StudioSectionHeader(label = "02 · Ürün Bilgileri")

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            localValidationError = null
                        },
                        label = { Text("Ürün Adı") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "KATEGORİ",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            itemsIndexed(ProductCategory.entries) { _, category ->
                                FilterChip(
                                    selected = selectedCategory == category.displayName,
                                    onClick = { selectedCategory = category.displayName },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    label = { Text(category.displayName) }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = {
                            description = it
                            localValidationError = null
                        },
                        label = { Text("Ürün Açıklaması") },
                        minLines = 3,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { input ->
                                priceText = input.filter { it.isDigit() || it == '.' || it == ',' }
                                localValidationError = null
                            },
                            label = { Text("Fiyat (TL)") },
                            prefix = { Text("₺ ") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = stockText,
                            onValueChange = { input ->
                                stockText = input.filter { it.isDigit() }
                                val parsedStock = stockText.toIntOrNull() ?: 0
                                if (parsedStock <= 0) {
                                    isOnSale = false
                                }
                                localValidationError = null
                            },
                            label = { Text("Stok Adedi") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            StudioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 14.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Satışa Sun", style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = "Stok 0 iken ürün otomatik satış dışı kalır.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isOnSale,
                        onCheckedChange = { wantOnSale ->
                            val currentStock = stockText.toIntOrNull() ?: 0
                            if (wantOnSale && currentStock <= 0) {
                                localValidationError = "Stok 0 iken ürün satışa sunulamaz."
                                isOnSale = false
                            } else {
                                localValidationError = null
                                isOnSale = wantOnSale
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val price = priceText.replace(",", ".").toDoubleOrNull()
                    val stock = stockText.toIntOrNull()
                    when {
                        name.trim().isEmpty() -> localValidationError = "Ürün adı zorunludur."
                        description.trim().isEmpty() -> localValidationError = "Ürün açıklaması zorunludur."
                        price == null || price <= 0.0 -> localValidationError = "Geçerli bir TL fiyatı girin."
                        stock == null || stock < 0 -> localValidationError = "Geçerli bir stok adedi girin."
                        isOnSale && stock == 0 -> localValidationError = "Stok 0 iken satışa sunulamaz."
                        else -> {
                            localValidationError = null
                            val product = Product(
                                id = productId.orEmpty(),
                                name = name.trim(),
                                description = description.trim(),
                                category = selectedCategory,
                                priceTry = price,
                                stock = stock,
                                isOnSale = isOnSale && stock > 0,
                                images = images.toList(),
                                createdAt = existingCreatedAt,
                                updatedAt = System.currentTimeMillis()
                            )
                            viewModel.saveProduct(product, isEditMode, onSaved = onBack)
                        }
                    }
                },
                enabled = !uiState.isBusy && !isCompressingPhoto,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (isEditMode) "Değişiklikleri Kaydet" else "Ürünü Ekle")
                }
            }
        }
    }
}
