package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Profile
import com.example.data.model.QRPoint
import com.example.ui.theme.*
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    profile: Profile,
    qrPoints: List<QRPoint>,
    isScanBoostActive: Boolean,
    scanBoostTimeLeft: String,
    onSimulateScan: () -> Unit,
    onDeployClick: () -> Unit,
    onEngagementTrigger: (String) -> Unit
) {
    // Interactivity: Drag to pan map coordinates
    var offsetX by remember { mutableStateOf(0f) }
    var offsetY by remember { mutableStateOf(0f) }

    // Pulsing animation for user location
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "pulse"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "pulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg)
            .testTag("map_screen_root")
    ) {
        // --- 1. Cyberpunk Map Canvas Base ---
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        offsetX += dragAmount.x
                        offsetY += dragAmount.y
                    }
                }
        ) {
            val width = size.width
            val height = size.height
            val centerX = width / 2f + offsetX
            val centerY = height / 2f + offsetY

            // Draw subtle space grid lines
            val gridSize = 100f
            val startX = (offsetX % gridSize)
            val startY = (offsetY % gridSize)

            var x = startX
            while (x < width) {
                drawLine(
                    color = CyberBorder.copy(alpha = 0.25f),
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1.dp.toPx()
                )
                x += gridSize
            }

            var y = startY
            while (y < height) {
                drawLine(
                    color = CyberBorder.copy(alpha = 0.25f),
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1.dp.toPx()
                )
                y += gridSize
            }

            // Draw abstract high traffic boundaries (Glowing teal blobs)
            drawCircle(
                color = CyberTertiary.copy(alpha = 0.05f),
                center = Offset(centerX - 150f, centerY + 100f),
                radius = 350f
            )
            drawCircle(
                color = CyberTertiary.copy(alpha = 0.03f),
                center = Offset(centerX + 300f, centerY - 250f),
                radius = 250f
            )

            // Draw abstract streets of Riga
            val streetBrush = Brush.linearGradient(
                colors = listOf(CyberBorder.copy(alpha = 0.4f), CyberBorder.copy(alpha = 0.15f))
            )
            // Principal transit arteries
            drawLine(
                brush = streetBrush,
                start = Offset(0f, centerY),
                end = Offset(width, centerY),
                strokeWidth = 12f
            )
            drawLine(
                brush = streetBrush,
                start = Offset(centerX, 0f),
                end = Offset(centerX, height),
                strokeWidth = 10f
            )
            // Diagonal grid segments
            drawLine(
                brush = streetBrush,
                start = Offset(centerX - 400f, centerY - 400f),
                end = Offset(centerX + 400f, centerY + 400f),
                strokeWidth = 4f
            )
            drawLine(
                brush = streetBrush,
                start = Offset(centerX - 600f, centerY + 400f),
                end = Offset(centerX + 600f, centerY - 400f),
                strokeWidth = 5f
            )

            // Draw concentric radar lines
            drawCircle(
                color = CyberPrimary.copy(alpha = 0.06f),
                center = Offset(centerX, centerY),
                radius = 150f,
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = CyberPrimary.copy(alpha = 0.04f),
                center = Offset(centerX, centerY),
                radius = 350f,
                style = Stroke(width = 2f)
            )

            // --- 2. Live Pulsing User Location ---
            // Outer pulsing ring
            drawCircle(
                color = CyberTertiary,
                center = Offset(centerX, centerY),
                radius = pulseRadius,
                alpha = pulseAlpha,
                style = Stroke(width = 3f)
            )
            // Core solid location dot
            drawCircle(
                color = CyberTertiary,
                center = Offset(centerX, centerY),
                radius = 10f
            )
            drawCircle(
                color = CyberBg,
                center = Offset(centerX, centerY),
                radius = 6f
            )
        }

        // --- 3. Dynamic Node Pins (Drawn as Composables floating above canvas) ---
        qrPoints.forEach { point ->
            // Simple geographic scale mapping
            val mappedX = (offsetX + (point.longitude - 24.1052) * 20000).toFloat() + (this.run {
                val width = BoxWithConstraintsScope::class.java // mock sizing
                800f // offset multiplier
            })
            val mappedY = (offsetY - (point.latitude - 56.9496) * 30000).toFloat() + 1000f

            Box(
                modifier = Modifier
                    .offset(x = mappedX.dp, y = mappedY.dp)
                    .clickable {
                        onEngagementTrigger(point.id)
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("node_marker_${point.id}")
                ) {
                    val pinColor = if (point.status == "flagged") CyberSecondary else CyberPrimary
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Pin ${point.qrCodeId}",
                        tint = pinColor,
                        modifier = Modifier
                            .size(36.dp)
                            .drawBehind {
                                drawCircle(
                                    color = pinColor.copy(alpha = 0.4f),
                                    radius = 18.dp.toPx(),
                                    style = Stroke(width = 3f)
                                )
                            }
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = point.qrCodeId,
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier
                            .background(CyberBg.copy(alpha = 0.85f), RoundedCornerShape(4.dp))
                            .border(1.dp, pinColor.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
            }
        }

        // --- 4. Glowing HUD Top Banners ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
        ) {
            // Active Scan Boost announcement
            if (isScanBoostActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberPrimary.copy(alpha = 0.25f))
                        .drawBehind {
                            drawLine(
                                brush = Brush.horizontalGradient(
                                    listOf(Color.Transparent, CyberPrimary.copy(alpha = 0.8f), Color.Transparent)
                                ),
                                start = Offset(0f, size.height),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        .padding(vertical = 4.dp, horizontal = 16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "2x Scan Boost",
                        tint = CyberSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "АКТИВИРОВАН БУСТ СКАНИРОВАНИЯ 2X - $scanBoostTimeLeft",
                        color = CyberPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Top Status stats dashboard bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CyberSurface.copy(alpha = 0.75f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "АКТИВНЫЕ НОДЫ",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberTextSecondary,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "${qrPoints.count { it.status == "active" }} / ${qrPoints.size}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberTertiary,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Balance display badge on top
                Row(
                    modifier = Modifier
                        .background(CyberSurfaceVariant, RoundedCornerShape(20.dp))
                        .border(1.dp, CyberGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.GeneratingTokens,
                        contentDescription = "Balance icon",
                        tint = CyberGold,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${profile.qqCoins} CR",
                        color = CyberGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // --- 5. Floating Controls & Scan Stimulation Tool --
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 16.dp)
                .offset(y = (-40).dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Target locked trigger
            FloatingActionButton(
                onClick = {
                    offsetX = 0f
                    offsetY = 0f
                },
                containerColor = CyberSurface.copy(alpha = 0.85f),
                contentColor = CyberTertiary,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .border(1.dp, CyberTertiary.copy(alpha = 0.4f), CircleShape),
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = "Recenter Map",
                    modifier = Modifier.size(20.dp)
                )
            }

            // Map Layer toggler
            FloatingActionButton(
                onClick = { onEngagementTrigger("layers") },
                containerColor = CyberSurface.copy(alpha = 0.85f),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .size(44.dp)
                    .border(1.dp, CyberBorder, CircleShape),
                elevation = FloatingActionButtonDefaults.elevation(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Layers,
                    contentDescription = "Map Layers",
                    modifier = Modifier.size(20.dp)
                )
            }

            // SIMULATION PING TRIGGER: Incredibly useful to demo live client scan events in emulator!
            ExtendedFloatingActionButton(
                onClick = onSimulateScan,
                containerColor = CyberSecondary.copy(alpha = 0.15f),
                contentColor = CyberSecondary,
                shape = RoundedCornerShape(12.dp),
                icon = { Icon(Icons.Default.CellTower, "Simulate Scan") },
                text = { Text("СИМУЛИРОВАТЬ СКАНИРОВАНИЕ", fontSize = 10.sp, fontFamily = FontFamily.Monospace) },
                modifier = Modifier
                    .border(1.dp, CyberSecondary.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .testTag("simulate_scan_button")
            )
        }

        // --- 6. Quick Action bottom Card ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .padding(horizontal = 16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        Brush.linearGradient(listOf(CyberPrimary.copy(alpha = 0.6f), Color.Transparent)),
                        RoundedCornerShape(16.dp)
                    )
                    .testTag("map_quick_card"),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.85f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "БЛИЖАЙШЕЕ РАЗВЕРТЫВАНИЕ",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberTertiary,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Сектор 7G Открыт",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = Color.White
                        )
                    }

                    Button(
                        onClick = onDeployClick,
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .testTag("deploy_quick_button")
                            .border(1.dp, CyberSecondary.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = "НАЧАТЬ",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}
