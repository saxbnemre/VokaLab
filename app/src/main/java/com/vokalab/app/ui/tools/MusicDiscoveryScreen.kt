package com.vokalab.app.ui.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.model.MbArtist
import com.vokalab.app.model.MbRecording
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.StatusPill
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MusicDiscoveryScreen(
    viewModel: MusicDiscoveryViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedArtist by remember { mutableStateOf<MbArtist?>(null) }
    var selectedRecording by remember { mutableStateOf<MbRecording?>(null) }

    val quickSuggestions = remember(uiState.searchType) {
        if (uiState.searchType == MusicSearchType.ARTIST) {
            listOf("Daft Punk", "Tarkan", "Radiohead", "Barış Manço")
        } else {
            listOf("Around the World", "Bohemian Rhapsody", "Get Lucky", "Şımarık")
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Müzik Keşfi", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "MusicBrainz Web API (1 istek / sn)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                MusicSearchType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = uiState.searchType == type,
                        onClick = { viewModel.onSearchTypeChange(type) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = MusicSearchType.entries.size
                        )
                    ) {
                        Text(type.label)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = {
                        Text(
                            if (uiState.searchType == MusicSearchType.ARTIST) {
                                "Sanatçı veya grup adı..."
                            } else {
                                "Parça veya kayıt adı..."
                            }
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { viewModel.search() },
                    enabled = !uiState.isLoading
                ) {
                    Text("Ara")
                }
            }

            LazyRow(
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickSuggestions) { term ->
                    AssistChip(
                        onClick = { viewModel.search(term) },
                        label = { Text(term) }
                    )
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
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
                        TextButton(onClick = { viewModel.search() }) {
                            Text("Tekrar Dene")
                        }
                    }
                }
            }

            when {
                uiState.isLoading -> LoadingView("MusicBrainz üzerinde aranıyor...")
                !uiState.hasSearched -> EmptyStateView(
                    icon = if (uiState.searchType == MusicSearchType.ARTIST) {
                        Icons.Rounded.PersonSearch
                    } else {
                        Icons.Rounded.LibraryMusic
                    },
                    title = "Sanatçı veya Kayıt Ara",
                    description = "Yukarıdaki arama çubuğunu kullanarak veya hazır önerilerden birine dokunarak MusicBrainz veritabanını sorgulayabilirsin."
                )
                uiState.searchType == MusicSearchType.ARTIST && uiState.artists.isEmpty() -> EmptyStateView(
                    icon = Icons.Rounded.PersonSearch,
                    title = "Sanatçı Bulunamadı",
                    description = "Farklı bir sanatçı adı deneyin."
                )
                uiState.searchType == MusicSearchType.RECORDING && uiState.recordings.isEmpty() -> EmptyStateView(
                    icon = Icons.Rounded.Album,
                    title = "Kayıt Bulunamadı",
                    description = "Farklı bir parça adı deneyin."
                )
                uiState.searchType == MusicSearchType.ARTIST -> {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.artists, key = { it.id }) { artist ->
                            ArtistResultCard(
                                artist = artist,
                                onClick = { selectedArtist = artist }
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.recordings, key = { it.id }) { recording ->
                            RecordingResultCard(
                                recording = recording,
                                onClick = { selectedRecording = recording }
                            )
                        }
                    }
                }
            }
        }
    }

    selectedArtist?.let { artist ->
        val topTags = artist.tags.sortedByDescending { it.count }.take(6).map { it.name }
        AlertDialog(
            onDismissRequest = { selectedArtist = null },
            title = { Text(artist.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (!artist.disambiguation.isNullOrBlank()) {
                        Text(artist.disambiguation, style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Tür: ${artist.type ?: "Belirtilmemiş"}", style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Ülke / Bölge: ${artist.area?.name ?: artist.country ?: "Bilinmiyor"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    val span = listOfNotNull(artist.lifeSpan?.begin, artist.lifeSpan?.end)
                        .joinToString(" – ")
                        .ifBlank { "Bilinmiyor" }
                    Text("Dönem: $span", style = MaterialTheme.typography.bodySmall)
                    if (topTags.isNotEmpty()) {
                        Text(
                            "Etiketler: ${topTags.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        "MBID: ${artist.id}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = StudioMonoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedArtist = null }) { Text("Kapat") }
            }
        )
    }

    selectedRecording?.let { recording ->
        AlertDialog(
            onDismissRequest = { selectedRecording = null },
            title = { Text(recording.title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Sanatçı: ${recording.primaryArtistName}", style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "Süre: ${Formatters.formatDurationMs(recording.length)}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = StudioMonoFont
                    )
                    if (!recording.firstReleaseDate.isNullOrBlank()) {
                        Text("İlk Yayın Tarihi: ${recording.firstReleaseDate}", style = MaterialTheme.typography.bodySmall)
                    }
                    val releaseNames = recording.releases.map { it.title }.distinct().take(4)
                    if (releaseNames.isNotEmpty()) {
                        Text(
                            "Albümler / Yayınlar: ${releaseNames.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text(
                        "MBID: ${recording.id}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = StudioMonoFont,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedRecording = null }) { Text("Kapat") }
            }
        )
    }
}

@Composable
private fun ArtistResultCard(
    artist: MbArtist,
    onClick: () -> Unit
) {
    val topTags = remember(artist.tags) {
        artist.tags.sortedByDescending { it.count }.take(3).map { it.name }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = artist.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!artist.type.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    StatusPill(
                        text = artist.type,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            if (!artist.disambiguation.isNullOrBlank()) {
                Text(
                    text = artist.disambiguation,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val region = artist.area?.name ?: artist.country
                if (!region.isNullOrBlank()) {
                    Text(
                        text = region,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (topTags.isNotEmpty()) {
                    Text(
                        text = topTags.joinToString(" • "),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun RecordingResultCard(
    recording: MbRecording,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = recording.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = recording.primaryArtistName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val albumInfo = listOfNotNull(
                    recording.primaryReleaseTitle,
                    recording.firstReleaseDate
                ).joinToString(" • ")
                if (albumInfo.isNotBlank()) {
                    Text(
                        text = albumInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Text(
                text = Formatters.formatDurationMs(recording.length),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = StudioMonoFont,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
