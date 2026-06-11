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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Profile
import com.example.ui.theme.*

@Composable
fun RanksScreen(
    profile: Profile,
    leaderboardAllTime: Boolean,
    onFilterChanged: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // --- Toggle Switch Filter Option ---
        Text(
            text = "ГЛОБАЛЬНАЯ СЕТЬ",
            fontSize = 18.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = 2.sp,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurfaceVariant, RoundedCornerShape(24.dp))
                .border(1.dp, CyberBorder, RoundedCornerShape(24.dp))
                .padding(4.dp)
        ) {
            Button(
                onClick = { onFilterChanged(false) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (!leaderboardAllTime) CyberPrimary else Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .testTag("filter_week_button"),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    "ЗА НЕДЕЛЮ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (!leaderboardAllTime) Color.White else CyberTextSecondary,
                    fontFamily = FontFamily.Monospace
                )
            }

            Button(
                onClick = { onFilterChanged(true) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (leaderboardAllTime) CyberPrimary else Color.Transparent
                ),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .testTag("filter_alltime_button"),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    "ВСЕ ВРЕМЯ",
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = if (leaderboardAllTime) Color.White else CyberTextSecondary,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- TOP 3 Podium Grid Layout ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // 2nd Place: Silver
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Avatar representation
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color.LightGray, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🤖", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "@Neo_Runner",
                    fontSize = 10.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "8,420 CR",
                    fontSize = 10.sp,
                    color = CyberGold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .background(
                            Brush.verticalGradient(listOf(Color.LightGray.copy(alpha = 0.25f), Color.Transparent)),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                        .border(
                            1.dp,
                            Color.LightGray.copy(alpha = 0.3f),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "2",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.LightGray
                    )
                }
            }

            // 1st Place: Gold Crown
            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.WorkspacePremium,
                    contentDescription = "Gold Crown Badge",
                    tint = CyberGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .border(3.dp, CyberGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👑", fontSize = 32.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "@Cipher_King",
                    fontSize = 11.sp,
                    color = CyberGold,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "12,050 CR",
                    fontSize = 11.sp,
                    color = CyberGold,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .background(
                            Brush.verticalGradient(listOf(CyberGold.copy(alpha = 0.35f), Color.Transparent)),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                        .border(
                            2.dp,
                            CyberGold.copy(alpha = 0.5f),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "1",
                        fontSize = 42.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberGold
                    )
                }
            }

            // 3rd Place: Purple
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .border(2.dp, CyberPrimary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🙋‍♀️", fontSize = 20.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "@V_Glitch",
                    fontSize = 10.sp,
                    color = CyberPrimary,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    "7,100 CR",
                    fontSize = 10.sp,
                    color = CyberGold,
                    fontFamily = FontFamily.Monospace
                )
                Spacer(modifier = Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(70.dp)
                        .background(
                            Brush.verticalGradient(listOf(CyberPrimary.copy(alpha = 0.2f), Color.Transparent)),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        )
                        .border(
                            1.dp,
                            CyberPrimary.copy(alpha = 0.3f),
                            RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "3",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = CyberPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Leaderboard Members Table List ---
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .border(1.dp, CyberBorder, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = CyberSurface.copy(alpha = 0.8f))
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Table Headers Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CyberSurfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#",
                        modifier = Modifier.width(30.dp),
                        color = CyberTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "Агент",
                        modifier = Modifier.weight(1f),
                        color = CyberTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    Icon(
                        imageVector = Icons.Default.QrCode,
                        contentDescription = "Deploy Count Header",
                        tint = CyberTertiary,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(16.dp)
                    )
                    Icon(
                        imageVector = Icons.Default.CleaningServices,
                        contentDescription = "Clean Count Header",
                        tint = CyberSecondary,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(16.dp)
                    )
                    Text(
                        text = "Коины",
                        modifier = Modifier.width(80.dp),
                        color = CyberTextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.End,
                        fontFamily = FontFamily.Monospace
                    )
                }

                val rowData = listOf(
                    LeaderboardUser(4, "@DataGhost", "💀", 142, 89, 6800),
                    LeaderboardUser(5, "@StreetSamurai", "🥷", 130, 110, 6450)
                )

                LazyColumn(modifier = Modifier.weight(1f)) {
                    // Preceded ranks values
                    items(rowData) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawBehind {
                                    drawLine(
                                        color = CyberBorder,
                                        start = Offset(0f, size.height),
                                        end = Offset(size.width, size.height),
                                        strokeWidth = 1.dp.toPx()
                                    )
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${item.rank}",
                                modifier = Modifier.width(30.dp),
                                fontSize = 13.sp,
                                color = CyberTextSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(CyberSurfaceVariant),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(item.emoji, fontSize = 14.sp)
                                }
                                Text(
                                    text = item.username,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${item.deploys}",
                                modifier = Modifier.padding(horizontal = 10.dp),
                                fontSize = 13.sp,
                                color = CyberTertiary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "${item.cleans}",
                                modifier = Modifier.padding(horizontal = 10.dp),
                                fontSize = 13.sp,
                                color = CyberSecondary,
                                fontFamily = FontFamily.Monospace
                            )
                            Row(
                                modifier = Modifier.width(80.dp),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${item.coins}",
                                    fontSize = 13.sp,
                                    color = CyberGold,
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Default.GeneratingTokens,
                                    contentDescription = "Token marker",
                                    tint = CyberGold,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }

                // --- Highlighted Active current Agent User "YOU" ---
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CyberPrimary, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .testTag("ranks_user_highlight_row"),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = CyberPrimary.copy(alpha = 0.12f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "42",
                            modifier = Modifier.width(30.dp),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = CyberPrimary,
                            fontFamily = FontFamily.Monospace
                        )
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, CyberPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("😎", fontSize = 16.sp) // active agent avatar representation
                            }
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "@${profile.username}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Black,
                                        color = CyberPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(CyberPrimary.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .border(1.dp, CyberPrimary, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 4.dp, vertical = 1.dp)
                                    ) {
                                        Text(
                                            "ВЫ",
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = CyberPrimary,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }
                                Text(
                                    text = "Новобранец IV",
                                    fontSize = 10.sp,
                                    color = CyberTextSecondary
                                )
                            }
                        }
                        Text(
                            text = "${profile.activePlacements}",
                            modifier = Modifier.padding(horizontal = 10.dp),
                            fontSize = 13.sp,
                            color = CyberTertiary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${profile.activeCleanups}",
                            modifier = Modifier.padding(horizontal = 10.dp),
                            fontSize = 13.sp,
                            color = CyberSecondary,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.width(80.dp),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${profile.qqCoins}",
                                fontSize = 14.sp,
                                color = CyberGold,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Default.GeneratingTokens,
                                contentDescription = "Token marker",
                                tint = CyberGold,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

data class LeaderboardUser(
    val rank: Int,
    val username: String,
    val emoji: String,
    val deploys: Int,
    val cleans: Int,
    val coins: Int
)
