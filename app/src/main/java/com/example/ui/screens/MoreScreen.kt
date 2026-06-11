package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Profile
import com.example.data.model.ShopItem
import com.example.ui.theme.*

@Composable
fun MoreScreen(
    profile: Profile,
    shopItems: List<ShopItem>,
    onPurchaseItem: (ShopItem) -> Unit,
    onVerifySmartID: () -> Unit
) {
    var selectedShopFilter by remember { mutableStateOf("ALL") }

    LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg)
            .testTag("more_screen_root"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // --- 1. Top Agent Header Card ---
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, CyberBorder, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(contentAlignment = Alignment.BottomCenter) {
                        // Avatar block
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .border(2.dp, CyberPrimary, CircleShape)
                                .background(CyberSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 42.sp) // Custom futuristic agent
                        }

                        // Level tag overlay
                        Box(
                            modifier = Modifier
                                .offset(y = 10.dp)
                                .background(CyberSurface, RoundedCornerShape(12.dp))
                                .border(1.dp, CyberPrimary, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                "Lvl ${profile.level}",
                                color = CyberPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "Agent [${profile.username}]",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "СТАТУС: АКТИВЕН",
                        fontSize = 10.sp,
                        color = CyberTertiary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // XP Progress bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "ПРОГРЕСС АГЕНТА",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberTextSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            "75% ДО PRO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberSecondary,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(CyberBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.75f) // 75%
                                .background(Brush.horizontalGradient(listOf(CyberPrimary, CyberSecondary)))
                        )
                    }
                }
            }
        }

        // --- 2. High-Tech Performance Core Stats Grid ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Placements Detail
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.QrCode, null, tint = CyberPrimary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${profile.activePlacements}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Размещения", fontSize = 10.sp, color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
                    }
                }

                // Cleanups Detail
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.CleaningServices, null, tint = CyberTertiary, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${profile.activeCleanups}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Очистки", fontSize = 10.sp, color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
                    }
                }

                // Scans Detail
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.DocumentScanner, null, tint = CyberSecondary, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("1.2k", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Сканы", fontSize = 10.sp, color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
                    }
                }

                // Rating Detail
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Star, null, tint = CyberGold, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${profile.reliabilityRating}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("Рейтинг", fontSize = 10.sp, color = CyberTextSecondary, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }

        // --- 3. Verification & Settings Action CTAs ---
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                // Smart ID CTA
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onVerifySmartID() }
                        .border(
                            1.dp,
                            if (profile.smartIdVerified) CyberTertiary.copy(alpha = 0.4f) else CyberBorder,
                            RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CyberTertiary.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.VerifiedUser, "Smart ID verified", tint = CyberTertiary, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("Интеграция Smart-ID", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text(
                                    if (profile.smartIdVerified) "Уровень верификации 2: АКТИВЕН" else "Связать латвийский Smart-ID (+100 XP)",
                                    fontSize = 11.sp,
                                    color = CyberTextSecondary
                                )
                            }
                        }

                        if (profile.smartIdVerified) {
                            Box(
                                modifier = Modifier
                                    .background(CyberTertiary.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                                    .border(1.dp, CyberTertiary, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("ПОДТВЕРЖДЕНО", fontSize = 9.sp, fontWeight = FontWeight.Black, color = CyberTertiary, fontFamily = FontFamily.Monospace)
                            }
                        } else {
                            Icon(Icons.Default.ChevronRight, "Activate", tint = CyberTextSecondary)
                        }
                    }
                }
            }
        }

        // --- 4. THE AGENT VOUCHER & BOOST SHOP VIEW ---
        item {
            Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Text(
                    text = "МАГАЗИН АГЕНТА",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = 1.sp,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "ОБМЕНИВАЙТЕ КРЕДИТЫ НА ФИЗИЧЕСКИЕ ПРИЗЫ.",
                    fontSize = 11.sp,
                    color = CyberTextSecondary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Shop Filter tab buttons (ALL, VOUCHER, BOOST, SUBSCRIPTION)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val filterKeywords = listOf("ALL", "VOUCHER", "BOOST", "SUBSCRIPTION")
                    filterKeywords.forEach { kw ->
                        val isSelected = selectedShopFilter == kw
                        Box(
                            modifier = Modifier
                                .background(
                                    if (isSelected) CyberPrimary else CyberSurfaceVariant.copy(alpha = 0.4f),
                                    RoundedCornerShape(16.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSelected) CyberPrimary else CyberBorder,
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable { selectedShopFilter = kw }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            val displayLabel = when (kw) {
                                "ALL" -> "ВСЕ"
                                "VOUCHER" -> "ВАУЧЕРЫ"
                                "BOOST" -> "БУСТЫ"
                                "SUBSCRIPTION" -> "ПОДПИСКИ"
                                else -> kw
                            }
                            Text(
                                text = displayLabel,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isSelected) Color.White else CyberTextSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // --- 5. Shop vouchers items list layout ---
        val filteredShopItems = if (selectedShopFilter == "ALL") shopItems else shopItems.filter { it.type == selectedShopFilter }
        items(filteredShopItems) { item ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (item.isLocked) CyberBorder else CyberSecondary.copy(alpha = 0.15f),
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth().testTag("shop_item_${item.id}"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.isLocked) CyberSurface.copy(alpha = 0.25f) else CyberSurface.copy(alpha = 0.6f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Mock Brand logo container
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CyberSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val iconAsset = when (item.type) {
                                        "BOOST" -> Icons.Default.ElectricBolt
                                        "SUBSCRIPTION" -> Icons.Default.WorkspacePremium
                                        else -> Icons.Default.ShoppingBag
                                    }
                                    val iconColor = when (item.id) {
                                        "bolt_food_10" -> CyberTertiary
                                        "wolt_10" -> CyberSecondary
                                        else -> CyberPrimary
                                    }
                                    Icon(iconAsset, "brand", tint = iconColor, modifier = Modifier.size(22.dp))
                                }

                                Column {
                                    Text(
                                        text = item.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (item.isLocked) Color.LightGray else Color.White
                                    )
                                    Text(
                                        text = item.description,
                                        fontSize = 11.sp,
                                        color = CyberTextSecondary,
                                        lineHeight = 14.sp
                                    )
                                }
                            }

                            // Token Tag
                            Box(
                                modifier = Modifier
                                    .background(CyberSurfaceVariant.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                    .border(1.dp, CyberBorder, RoundedCornerShape(4.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = item.badgeText,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (item.type == "BOOST") CyberTertiary else CyberPrimary,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Bottom interact part containing price and buy trigger
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.GeneratingTokens, "price token", tint = if (item.isLocked) Color.Gray else CyberGold, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${item.cost} CR",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (item.isLocked) Color.Gray else CyberGold
                                )
                            }

                            if (item.isLocked) {
                                Box(
                                    modifier = Modifier
                                        .background(CyberBorder.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                        .border(1.dp, CyberBorder, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Default.Lock, null, tint = CyberTextSecondary, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "НУЖЕН УРОВЕНЬ ${item.requiredLevel}",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = CyberTextSecondary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                            } else {
                                Button(
                                    onClick = { onPurchaseItem(item) },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPrimary),
                                    shape = RoundedCornerShape(6.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("buy_button_${item.id}")
                                        .border(1.dp, CyberSecondary.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
                                    contentPadding = PaddingValues(horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = "КУПИТЬ",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
