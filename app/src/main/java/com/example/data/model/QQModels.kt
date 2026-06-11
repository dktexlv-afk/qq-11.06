package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile")
data class Profile(
    @PrimaryKey val id: String = "agent_x",
    val username: String = "Agent_X",
    val level: Int = 12,
    val xp: Int = 1250, // 75% to next level (PRO is level 20 or similar, or 75% to next level)
    val qqCoins: Int = 1250,
    val reliabilityRating: Float = 4.9f,
    val smartIdVerified: Boolean = false,
    val currentStreak: Int = 4,
    val activePlacements: Int = 142,
    val activeCleanups: Int = 28,
    val totalScans: Int = 1200
)

@Entity(tableName = "qr_points")
data class QRPoint(
    @PrimaryKey val id: String,
    val qrCodeId: String,
    val ownerName: String,
    val latitude: Double,
    val longitude: Double,
    val photoUri: String?,
    val status: String = "active", // active | removed | flagged
    val totalScans: Int = 0,
    val isHighTraffic: Boolean = false,
    val sectorName: String = "Sector 7G",
    val city: String = "Riga",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coin_transactions")
data class CoinTransaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Int, // positive = credit, negative = debit
    val type: String, // scan | placement | cleaner | purchase | penalty
    val referenceName: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "shop_items")
data class ShopItem(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val cost: Int,
    val type: String, // VOUCHER | BOOST | SUBSCRIPTION
    val requiredLevel: String?, // null = all, "AGENT+", "PRO+"
    val badgeText: String, // VOUCHER, BOOST, SUBSCRIPTION, etc.
    val logoAsset: String = "",
    val isLocked: Boolean = false
)

@Entity(tableName = "cleaner_reports")
data class CleanerReport(
    @PrimaryKey val id: String,
    val nodeId: String,
    val nodeName: String,
    val beforePhotoUri: String?,
    val afterPhotoUri: String?,
    val status: String = "completed", // pending | completed
    val rewardAmount: Int = 50,
    val timestamp: Long = System.currentTimeMillis()
)
