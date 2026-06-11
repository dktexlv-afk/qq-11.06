package com.example.data.repository

import com.example.data.local.QQDao
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class QQRepository(private val qqDao: QQDao) {

    val profileFlow: Flow<Profile?> = qqDao.getProfileFlow()
    val qrPointsFlow: Flow<List<QRPoint>> = qqDao.getAllQRPointsFlow()
    val transactionsFlow: Flow<List<CoinTransaction>> = qqDao.getAllTransactionsFlow()
    val shopItemsFlow: Flow<List<ShopItem>> = qqDao.getAllShopItemsFlow()
    val cleanerReportsFlow: Flow<List<CleanerReport>> = qqDao.getAllCleanerReportsFlow()

    // Deploy physical QR point: +25 QQ Coins, +10 XP
    suspend fun deployQRPoint(
        qrCodeId: String,
        latitude: Double,
        longitude: Double,
        photoUri: String?
    ): Boolean {
        val currentProfile = qqDao.getProfileDirect() ?: Profile()

        // Check level limits: Rookie has 5 placements/day
        // We will mock the daily count safely for simplicity in local demo
        val currentPlacements = currentProfile.activePlacements

        val newQRPoint = QRPoint(
            id = UUID.randomUUID().toString(),
            qrCodeId = qrCodeId,
            ownerName = "@" + currentProfile.username,
            latitude = latitude,
            longitude = longitude,
            photoUri = photoUri,
            status = "active",
            totalScans = 0,
            isHighTraffic = false,
            sectorName = "Sector 7G",
            city = "Riga"
        )

        qqDao.insertQRPoint(newQRPoint)

        // Economy: Gain +25 QQ, +10 XP
        val updatedProfile = currentProfile.copy(
            qqCoins = currentProfile.qqCoins + 25,
            xp = currentProfile.xp + 10,
            activePlacements = currentPlacements + 1
        )
        qqDao.insertProfile(updatedProfile)

        // Log transaction
        qqDao.insertTransaction(
            CoinTransaction(
                amount = 25,
                type = "placement",
                referenceName = "Deployed sticker $qrCodeId"
            )
        )
        return true
    }

    // Neutralize / clean compromised QR point: +50 QQ Coins, +25 XP
    suspend fun cleanQRPoint(
        nodeId: String,
        nodeName: String,
        beforePhotoUri: String?,
        afterPhotoUri: String?
    ): Boolean {
        val currentProfile = qqDao.getProfileDirect() ?: Profile()

        // Insert cleaner log report
        val newReport = CleanerReport(
            id = UUID.randomUUID().toString(),
            nodeId = nodeId,
            nodeName = nodeName,
            beforePhotoUri = beforePhotoUri,
            afterPhotoUri = afterPhotoUri,
            status = "completed",
            rewardAmount = 50
        )
        qqDao.insertCleanerReport(newReport)

        // Update target node status to healthy or delete
        qqDao.updateQRPointStatus(nodeId, "active", 0)

        // Economy update: +50 QQ Coins, +25 XP
        val updatedProfile = currentProfile.copy(
            qqCoins = currentProfile.qqCoins + 50,
            xp = currentProfile.xp + 25,
            activeCleanups = currentProfile.activeCleanups + 1
        )
        qqDao.insertProfile(updatedProfile)

        // Log transaction
        qqDao.insertTransaction(
            CoinTransaction(
                amount = 50,
                type = "cleaner",
                referenceName = "Cleaned Node: $nodeName"
            )
        )
        return true
    }

    // Purchase voucher/boost from shop: deducts coins, logs purchase transaction
    suspend fun purchaseShopItem(item: ShopItem): Boolean {
        val currentProfile = qqDao.getProfileDirect() ?: Profile()

        if (currentProfile.qqCoins < item.cost) {
            return false // insufficient funds
        }

        // Deduct coins
        val updatedProfile = currentProfile.copy(
            qqCoins = currentProfile.qqCoins - item.cost
        )
        qqDao.insertProfile(updatedProfile)

        // Log transaction
        qqDao.insertTransaction(
            CoinTransaction(
                amount = -item.cost,
                type = "purchase",
                referenceName = "Redeemed ${item.name}"
            )
        )
        return true
    }

    // Verify Smart-ID
    suspend fun verifySmartId(): Boolean {
        val currentProfile = qqDao.getProfileDirect() ?: Profile()
        val updatedProfile = currentProfile.copy(
            smartIdVerified = true,
            xp = currentProfile.xp + 100 // smart id onboarding bonus!
        )
        qqDao.insertProfile(updatedProfile)

        qqDao.insertTransaction(
            CoinTransaction(
                amount = 0,
                type = "onboarding",
                referenceName = "Verified Level 2 Smart-ID"
            )
        )
        return true
    }
}
