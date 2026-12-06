package com.vokalab.app.ui.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.vokalab.app.ui.components.StudioCard
import com.vokalab.app.ui.components.StudioSectionHeader
import com.vokalab.app.ui.theme.HardwareDisplayBg
import com.vokalab.app.ui.theme.HardwareDisplayBorder
import com.vokalab.app.ui.theme.HardwareDisplayCyan
import com.vokalab.app.ui.theme.HardwareDisplayMagenta
import com.vokalab.app.ui.theme.HardwareDisplayViolet
import com.vokalab.app.ui.theme.StudioMonoFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ToolsHubScreen(
    onOpenTapBpm: () -> Unit,
    onOpenMusicDiscovery: () -> Unit,
    onOpenCurrencyCompare: () -> Unit
) {
    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text("Stüdyo Araçları", style = MaterialTheme.typography.headlineSmall)
                            Text(
                                text = "TEMPO · KAYIT ARAMA · DÖVİZ KARŞILAŞTIRMA",
                                style = MaterialTheme.typography.labelSmall,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            StudioSectionHeader(label = "Aktif Modüller", trailing = "3 ARAÇ")

            RackToolCard(
                moduleCode = "MOD 01 · YEREL",
                icon = Icons.Rounded.TouchApp,
                iconTint = HardwareDisplayCyan,
                title = "Tap BPM — Tempo Ölçer",
                description = "Ritme dokunarak anlık BPM, vuruş aralığı (ms), 4/4 ölçü süresi ve klasik tempo sınıfını ölç.",
                onClick = onOpenTapBpm
            )

            RackToolCard(
                moduleCode = "MOD 02 · MUSICBRAINZ API",
                icon = Icons.Rounded.LibraryMusic,
                iconTint = HardwareDisplayViolet,
                title = "Müzik Keşfi",
                description = "Sanatçı ve kayıt veritabanında arama yap; süre, albüm, aktif dönem ve tür etiketlerini incele.",
                onClick = onOpenMusicDiscovery
            )

            RackToolCard(
                moduleCode = "MOD 03 · FRANKFURTER API",
                icon = Icons.Rounded.CurrencyExchange,
                iconTint = HardwareDisplayMagenta,
                title = "Kur Karşılaştırma",
                description = "Mağaza ekipmanlarının güncel USD, EUR, GBP, CHF ve JPY karşılıklarını canlı kurlarla gör.",
                onClick = onOpenCurrencyCompare
            )

            Spacer(modifier = Modifier.height(4.dp))

            StudioCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 12.dp,
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "Kur karşılaştırma ekranı bilgilendirme amaçlıdır. Tüm mağaza siparişleri Türk Lirası (TL) üzerinden oluşturulur.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }
    }
}

@Composable
private fun RackToolCard(
    moduleCode: String,
    icon: ImageVector,
    iconTint: Color,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    StudioCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 16.dp,
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = moduleCode,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = StudioMonoFont,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HardwareDisplayBg)
                        .border(1.dp, HardwareDisplayBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = title, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
