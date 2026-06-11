package com.example.data.local

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QQDao {

    // --- Profile Queries ---
    @Query("SELECT * FROM profile WHERE id = 'agent_x' LIMIT 1")
    fun getProfileFlow(): Flow<Profile?>

    @Query("SELECT * FROM profile WHERE id = 'agent_x' LIMIT 1")
    suspend fun getProfileDirect(): Profile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: Profile)

    @Update
    suspend fun updateProfile(profile: Profile)

    // --- QR Point Queries ---
    @Query("SELECT * FROM qr_points ORDER BY createdAt DESC")
    fun getAllQRPointsFlow(): Flow<List<QRPoint>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQRPoint(qrPoint: QRPoint)

    @Query("UPDATE qr_points SET status = :status, totalScans = :scans WHERE id = :id")
    suspend fun updateQRPointStatus(id: String, status: String, scans: Int)

    @Delete
    suspend fun deleteQRPoint(qrPoint: QRPoint)

    // --- Coin Transactions ---
    @Query("SELECT * FROM coin_transactions ORDER BY timestamp DESC")
    fun getAllTransactionsFlow(): Flow<List<CoinTransaction>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: CoinTransaction)

    // --- Shop Vouchers ---
    @Query("SELECT * FROM shop_items")
    fun getAllShopItemsFlow(): Flow<List<ShopItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopItems(items: List<ShopItem>)

    // --- Cleaner Reports ---
    @Query("SELECT * FROM cleaner_reports ORDER BY timestamp DESC")
    fun getAllCleanerReportsFlow(): Flow<List<CleanerReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCleanerReport(report: CleanerReport)
}
