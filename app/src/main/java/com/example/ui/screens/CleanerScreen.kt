package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.QRPoint
import com.example.ui.theme.*

@Composable
fun CleanerScreen(
    flaggedNodes: List<QRPoint>,
    onCleanAction: (String, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- Active Hero Directive Card ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(CyberSecondary.copy(alpha = 0.5f), Color.Transparent)),
                    RoundedCornerShape(20.dp)
                )
                .testTag("cleaner_directive_card"),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "ДИРЕКТИВА ОЧИСТКИ",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Выявляйте и нейтрализуйте скомпрометированные ноды.",
                    fontSize = 13.sp,
                    color = CyberTextSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // SCAN TO CLEAN Huge FAB
                Button(
                    onClick = {
                        // Clean first flagged node as demo shortcut if clicked
                        if (flaggedNodes.isNotEmpty()) {
                            val target = flaggedNodes.first()
                            onCleanAction(target.id, target.sectorName)
                        } else {
                            onCleanAction("node_alpha_9", "Central Transit Hub")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(
                            1.dp,
                            Brush.horizontalGradient(listOf(CyberSecondary, CyberPrimary)),
                            RoundedCornerShape(12.dp)
                        )
                        .testTag("scan_to_clean_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scan target node",
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "ОБРАБОТАТЬ НОДУ",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Economics Grid rewards ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Reward side
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, CyberGold.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddCircle,
                        contentDescription = "Reward Icon",
                        tint = CyberGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "НАГРАДА",
                            fontSize = 9.sp,
                            color = CyberTextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "+50 QQ",
                            fontSize = 15.sp,
                            color = CyberGold,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }

            // Violator Penalty side
            Card(
                modifier = Modifier
                    .weight(1f)
                    .border(1.dp, CyberError.copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurfaceVariant.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Penalty Icon",
                        tint = CyberError,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ШТРАФ НАРУШИТЕЛЮ",
                            fontSize = 9.sp,
                            color = CyberTextSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "-200 QQ",
                            fontSize = 15.sp,
                            color = CyberError,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Execution Protocols flow details ---
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(CyberTertiary)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ПРОТОКОЛ ВЫПОЛНЕНИЯ",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CyberTertiary,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Timeline Items
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val stepItems = listOf(
                    "01" to "Сканирование" to "Сканируйте вредный QR.",
                    "02" to "Фото «До»" to "Снимите повреждение.",
                    "03" to "Фото «После»" to "Подтвердите очистку."
                )

                stepItems.forEach { (meta, label) ->
                    val (num, title) = meta
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, CyberBorder, RoundedCornerShape(10.dp)),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = CyberSurfaceVariant.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Box(
                                modifier = Modifier
                                    .background(CyberPrimary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .border(1.dp, CyberPrimary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = num,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberPrimary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = title,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = label,
                                fontSize = 9.sp,
                                color = CyberTextSecondary,
                                lineHeight = 11.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- Nearby Compromised Targets List ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "СКОМПРОМЕТИРОВАННЫЕ НОДЫ РЯДОМ",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = CyberTextSecondary,
                letterSpacing = 0.5.sp,
                fontFamily = FontFamily.Monospace
            )
            Text(
                text = "РАДАР АКТИВЕН",
                fontSize = 10.sp,
                color = CyberTertiary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // List layout for targets
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, CyberBorder, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.7f))
        ) {
            val targetsList = flaggedNodes.ifEmpty {
                listOf(
                    QRPoint("node_alpha_9", "QQ-391-ALPHA9", "@Cipher_King", 56.9496, 24.1052, null, "flagged", sectorName = "Central Transit Hub"),
                    QRPoint("node_zeta_3", "QQ-481-ZETA3", "@Neo_Runner", 56.9535, 24.1201, null, "flagged", sectorName = "Alley Sector 4")
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(0.dp)
            ) {
                items(targetsList) { node ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onCleanAction(node.id, node.sectorName) }
                            .drawBehind {
                                drawLine(
                                    color = CyberBorder,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .background(CyberSurfaceVariant.copy(alpha = 0.15f))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Report,
                                contentDescription = "Compromised Node Flag",
                                tint = CyberSecondary,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = node.sectorName,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = "ID: ${node.qrCodeId}",
                                    fontSize = 11.sp,
                                    color = CyberTextSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            val distance = when (node.id) {
                                "node_alpha_9" -> "120m"
                                "node_zeta_3" -> "340m"
                                else -> "850m"
                            }
                            Text(
                                text = distance,
                                fontSize = 13.sp,
                                color = CyberTertiary,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .background(CyberSecondary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                    .border(1.dp, CyberSecondary.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "НАРУШЕНИЕ",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = CyberSecondary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
