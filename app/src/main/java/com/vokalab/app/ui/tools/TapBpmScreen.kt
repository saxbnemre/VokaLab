package com.vokalab.app.ui.tools

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vokalab.app.ui.components.StudioKpiTile
import com.vokalab.app.ui.theme.HardwareDisplayBg
import com.vokalab.app.ui.theme.HardwareDisplayBorder
import com.vokalab.app.ui.theme.HardwareDisplayCyan
import com.vokalab.app.ui.theme.HardwareDisplayMagenta
import com.vokalab.app.ui.theme.HardwareDisplayMuted
import com.vokalab.app.ui.theme.HardwareDisplayViolet
import com.vokalab.app.ui.theme.NeonCyan
import com.vokalab.app.ui.theme.NeonMagenta
import com.vokalab.app.ui.theme.NeonViolet
import com.vokalab.app.ui.theme.StudioMonoFont
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TapBpmScreen(
    viewModel: TapBpmViewModel,
    onBack: () -> Unit
) {
    val snapshot by viewModel.snapshot.collectAsStateWithLifecycle()
    val haptic = LocalHapticFeedback.current
    var pulseActive by remember { mutableStateOf(false) }

    val padScale by animateFloatAsState(
        targetValue = if (pulseActive) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "tapPadScale"
    )

    val ledColor by animateColorAsState(
        targetValue = if (pulseActive) {
            HardwareDisplayMagenta
        } else {
            HardwareDisplayCyan.copy(alpha = if (snapshot.bpm > 0) 0.95f else 0.25f)
        },
        label = "beatLedColor"
    )

    LaunchedEffect(pulseActive) {
        if (pulseActive) {
            delay(100L)
            pulseActive = false
        }
    }

    val neonPadGradient = Brush.linearGradient(
        colors = listOf(NeonViolet, NeonCyan)
    )
    val neonRingGradient = Brush.linearGradient(
        colors = listOf(NeonMagenta.copy(alpha = 0.7f), NeonViolet.copy(alpha = 0.8f), NeonCyan.copy(alpha = 0.8f))
    )

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    title = {
                        Column {
                            Text("Tap BPM", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "STÜDYO TEMPO ÖLÇER",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Neon OLED BPM Ekranı
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = HardwareDisplayBg,
                border = BorderStroke(1.dp, HardwareDisplayBorder)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(ledColor)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "TEMPO MONİTÖRÜ",
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = StudioMonoFont,
                                color = HardwareDisplayMuted
                            )
                        }
                        Text(
                            text = snapshot.tempoLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = StudioMonoFont,
                            color = HardwareDisplayViolet
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = if (snapshot.bpm > 0) snapshot.bpm.toString() else "---",
                            fontSize = 68.sp,
                            lineHeight = 70.sp,
                            fontFamily = StudioMonoFont,
                            fontWeight = FontWeight.Bold,
                            color = HardwareDisplayCyan
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "BPM",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = StudioMonoFont,
                            color = HardwareDisplayMuted,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 8 segmentli neon spektrum penceresi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val filled = snapshot.tapCount.coerceAtMost(8)
                        repeat(8) { index ->
                            val segColor = when {
                                index >= filled -> HardwareDisplayBorder
                                index < 3 -> HardwareDisplayCyan
                                index < 6 -> HardwareDisplayViolet
                                else -> HardwareDisplayMagenta
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(segColor)
                            )
                        }
                    }
                }
            }

            // Telemetri şeridi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val barDurationSec = if (snapshot.averageIntervalMs > 0L) {
                    String.format(Locale("tr", "TR"), "%.2f sn", (snapshot.averageIntervalMs * 4) / 1000.0)
                } else {
                    "--"
                }

                StudioKpiTile(
                    label = "Vuruş",
                    value = snapshot.tapCount.toString(),
                    accentColor = HardwareDisplayCyan,
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = "Aralık",
                    value = if (snapshot.averageIntervalMs > 0L) "${snapshot.averageIntervalMs}ms" else "--",
                    accentColor = HardwareDisplayViolet,
                    modifier = Modifier.weight(1f)
                )
                StudioKpiTile(
                    label = "4/4 Ölçü",
                    value = barDurationSec,
                    accentColor = HardwareDisplayMagenta,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Kadranlı Neon Dokunma Pedi
            val tickIdleColor = MaterialTheme.colorScheme.outline

            Box(
                modifier = Modifier
                    .size(248.dp)
                    .scale(padScale),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outerRadius = size.minDimension / 2f - 4.dp.toPx()
                    val innerRadius = outerRadius - 10.dp.toPx()
                    val tickCount = 24
                    for (i in 0 until tickCount) {
                        val angleRad = (i * (360.0 / tickCount) - 90.0) * (PI / 180.0)
                        val isMajor = i % 6 == 0
                        val startR = if (isMajor) innerRadius - 4.dp.toPx() else innerRadius
                        val start = Offset(
                            x = center.x + (startR * cos(angleRad)).toFloat(),
                            y = center.y + (startR * sin(angleRad)).toFloat()
                        )
                        val end = Offset(
                            x = center.x + (outerRadius * cos(angleRad)).toFloat(),
                            y = center.y + (outerRadius * sin(angleRad)).toFloat()
                        )
                        val tickColor = when {
                            pulseActive && isMajor -> HardwareDisplayCyan
                            pulseActive -> HardwareDisplayViolet
                            isMajor -> HardwareDisplayViolet.copy(alpha = 0.65f)
                            else -> tickIdleColor
                        }
                        drawLine(
                            color = tickColor,
                            start = start,
                            end = end,
                            strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.5.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(192.dp)
                        .clip(CircleShape)
                        .background(neonPadGradient)
                        .border(3.dp, neonRingGradient, CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            pulseActive = true
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.onTap()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "TAP",
                            fontSize = 32.sp,
                            fontFamily = StudioMonoFont,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "RİTME DOKUN",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            OutlinedButton(
                onClick = viewModel::onReset,
                enabled = snapshot.tapCount > 0,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(0.58f)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sıfırla")
            }

            Text(
                text = "Son 8 vuruşun aykırı değer temizlemeli ortalaması hesaplanır. 2,5 saniyeden uzun beklemede ölçüm otomatik yenilenir.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
