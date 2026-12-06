package com.vokalab.app.ui.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.vokalab.app.model.DeezerTrack
import com.vokalab.app.model.DeezerTrackDetail
import com.vokalab.app.ui.components.EmptyStateView
import com.vokalab.app.ui.components.LoadingView
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioInlineAlert
import com.vokalab.app.ui.theme.HardwareDisplayBg
import com.vokalab.app.ui.theme.HardwareDisplayBorder
import com.vokalab.app.ui.theme.HardwareDisplayCellBg
import com.vokalab.app.ui.theme.HardwareDisplayCream
import com.vokalab.app.ui.theme.HardwareDisplayMuted
import com.vokalab.app.ui.theme.HardwareDisplayStone
import com.vokalab.app.ui.theme.InkBlack
import com.vokalab.app.ui.theme.StudioMonoFont
import com.vokalab.app.util.Formatters
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReferenceTrackScreen(
    viewModel: ReferenceTrackViewModel,
    onBack: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        onDispose { viewModel.stopPlayback() }
    }

    val studioSuggestions = remember {
        listOf("The Weeknd", "Daft Punk", "Tarkan", "Billie Eilish", "Travis Scott", "Radiohead")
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
                            Text("Referans Parça & BPM", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "DEEZER API · 30 SN ÖNİZLEME · BPM & GAIN",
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
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = uiState.query,
                    onValueChange = viewModel::onQueryChange,
                    placeholder = { Text("Referans şarkı veya sanatçı ara...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { viewModel.search() }),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = { viewModel.search() },
                    enabled = !uiState.isLoading,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.height(54.dp)
                ) {
                    Text("Ara")
                }
            }

            LazyRow(
                contentPadding = PaddingValues(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(studioSuggestions) { term ->
                    AssistChip(
                        onClick = { viewModel.search(term) },
                        shape = RoundedCornerShape(10.dp),
                        label = { Text(term) }
                    )
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                StudioInlineAlert(
                    message = uiState.errorMessage.orEmpty(),
                    isError = true,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            // Seçili Parça Stüdyo Referans Monitörü (Canlı 30 sn oynatıcı + BPM + Gain)
            uiState.selectedTrack?.let { selected ->
                StudioReferenceMonitorDeck(
                    track = selected,
                    detail = uiState.selectedDetail,
                    isLoadingDetail = uiState.isLoadingDetail,
                    isThisPlaying = uiState.playingTrackId == selected.id && uiState.isPlaying,
                    isThisBuffering = uiState.playingTrackId == selected.id && uiState.isBuffering,
                    progress = if (uiState.playingTrackId == selected.id) uiState.playbackProgress else 0f,
                    onTogglePlay = { viewModel.selectAndTogglePlay(selected) },
                    onStop = viewModel::stopPlayback
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            when {
                uiState.isLoading -> LoadingView("Parçalar aranıyor...")
                !uiState.hasSearched -> EmptyStateView(
                    icon = Icons.Rounded.GraphicEq,
                    title = "Referans Parça Ara ve Dinle",
                    description = "Kayıt veya miks öncesi referans almak istediğin parçayı ara; 30 saniyelik ses kaydını dinle, BPM ve mastering gain (dB) değerlerini gör."
                )
                uiState.tracks.isEmpty() -> EmptyStateView(
                    icon = Icons.Rounded.MusicNote,
                    title = "Parça Bulunamadı",
                    description = "Farklı bir şarkı veya sanatçı adı deneyin."
                )
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(uiState.tracks, key = { it.id }) { track ->
                            val isSelected = uiState.selectedTrack?.id == track.id
                            val isPlaying = uiState.playingTrackId == track.id && uiState.isPlaying
                            val isBuffering = uiState.playingTrackId == track.id && uiState.isBuffering

                            ReferenceTrackRow(
                                track = track,
                                isSelected = isSelected,
                                isPlaying = isPlaying,
                                isBuffering = isBuffering,
                                onRowClick = { viewModel.inspectTrackOnly(track) },
                                onPlayClick = { viewModel.selectAndTogglePlay(track) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudioReferenceMonitorDeck(
    track: DeezerTrack,
    detail: DeezerTrackDetail?,
    isLoadingDetail: Boolean,
    isThisPlaying: Boolean,
    isThisBuffering: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = HardwareDisplayBg,
        border = BorderStroke(1.dp, HardwareDisplayBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AlbumArtThumb(
                    url = track.coverLargeUrl,
                    contentDescription = track.displayTitle,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(10.dp))
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isThisPlaying) "ÖNİZLEME ÇALIYOR · 30 SN" else "SEÇİLİ REFERANS",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = StudioMonoFont,
                        color = HardwareDisplayStone
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = track.displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = HardwareDisplayCream,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artistName,
                        style = MaterialTheme.typography.bodySmall,
                        color = HardwareDisplayMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                FilledIconButton(
                    onClick = onTogglePlay,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = HardwareDisplayCream,
                        contentColor = InkBlack
                    ),
                    modifier = Modifier.size(42.dp)
                ) {
                    if (isThisBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = InkBlack
                        )
                    } else {
                        Icon(
                            imageVector = if (isThisPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = if (isThisPlaying) "Duraklat" else "Dinle"
                        )
                    }
                }

                if (isThisPlaying || progress > 0f) {
                    IconButton(onClick = onStop, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Stop,
                            contentDescription = "Durdur",
                            tint = HardwareDisplayStone
                        )
                    }
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                color = HardwareDisplayCream,
                trackColor = HardwareDisplayBorder,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            // 3 Sütunlu Stüdyo Telemetrisi: BPM · Mastering Gain (dB) · Süre/Yıl
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val bpmText = when {
                    isLoadingDetail -> "..."
                    detail != null && detail.roundedBpm > 0 -> "${detail.roundedBpm} BPM"
                    else -> "—"
                }
                val gainText = when {
                    isLoadingDetail -> "..."
                    detail?.gain != null -> String.format(Locale.US, "%.1f dB", detail.gain)
                    else -> "—"
                }
                val durationAndYear = buildString {
                    append(Formatters.formatDurationMs(track.duration * 1_000L))
                    detail?.releaseYear?.let { append(" · $it") }
                }

                DeckStatCell(label = "TEMPO", value = bpmText, modifier = Modifier.weight(1f))
                DeckStatCell(label = "GAIN", value = gainText, modifier = Modifier.weight(1f))
                DeckStatCell(label = "SÜRE / YIL", value = durationAndYear, modifier = Modifier.weight(1.2f))
            }
        }
    }
}

@Composable
private fun DeckStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = HardwareDisplayCellBg,
        border = BorderStroke(1.dp, HardwareDisplayBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = HardwareDisplayMuted,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = StudioMonoFont,
                fontWeight = FontWeight.Bold,
                color = HardwareDisplayCream,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ReferenceTrackRow(
    track: DeezerTrack,
    isSelected: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        onClick = onRowClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AlbumArtThumb(
                url = track.coverUrl,
                contentDescription = track.displayTitle,
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = track.displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOf(track.artistName, track.albumTitle)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = Formatters.formatDurationMs(track.duration * 1_000L),
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = StudioMonoFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            FilledIconButton(
                onClick = onPlayClick,
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (isPlaying) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.size(38.dp)
            ) {
                if (isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Duraklat" else "30 sn dinle",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AlbumArtThumb(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (url.isNullOrBlank()) {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    } else {
        SubcomposeAsyncImage(
            model = ImageRequest.Builder(context)
                .data(url)
                .crossfade(true)
                .build(),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                }
            },
            error = {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        )
    }
}
