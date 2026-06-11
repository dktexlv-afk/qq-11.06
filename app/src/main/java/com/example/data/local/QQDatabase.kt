package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Profile::class,
        QRPoint::class,
        CoinTransaction::class,
        ShopItem::class,
        CleanerReport::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QQDatabase : RoomDatabase() {

    abstract fun qqDao(): QQDao

    companion object {
        @Volatile
        private var INSTANCE: QQDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): QQDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    QQDatabase::class.java,
                    "qq_database"
                )
                    .addCallback(QQDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class QQDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {

        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.qqDao()

                    // Pre-populate Profile
                    dao.insertProfile(Profile())

                    // Pre-populate styled active QR points across main transit hubs in Riga, Latvia
                    dao.insertQRPoint(
                        QRPoint(
                            id = "node_alpha_9",
                            qrCodeId = "QQ-391-ALPHA9",
                            ownerName = "@Cipher_King",
                            latitude = 56.9496,
                            longitude = 24.1052,
                            photoUri = null,
                            status = "flagged", // compromised/flagged target for clean action
                            totalScans = 178,
                            isHighTraffic = true,
                            sectorName = "Central Transit Hub",
                            city = "Riga"
                        )
                    )
                    dao.insertQRPoint(
                        QRPoint(
                            id = "node_zeta_3",
                            qrCodeId = "QQ-481-ZETA3",
                            ownerName = "@Neo_Runner",
                            latitude = 56.9535,
                            longitude = 24.1201,
                            photoUri = null,
                            status = "flagged", // another flagged node
                            totalScans = 89,
                            isHighTraffic = false,
                            sectorName = "Alley Sector 4",
                            city = "Riga"
                        )
                    )
                    dao.insertQRPoint(
                        QRPoint(
                            id = "node_beta_1",
                            qrCodeId = "QQ-102-BETA1",
                            ownerName = "@V_Glitch",
                            latitude = 56.9452,
                            longitude = 24.0950,
                            photoUri = null,
                            status = "active", // healthy active node
                            totalScans = 345,
                            isHighTraffic = true,
                            sectorName = "Riverside Walk",
                            city = "Riga"
                        )
                    )

                    // Pre-populate default Shop Vouchers, Boots, and Subscriptions
                    val prePopulatedShopItems = listOf(
                        ShopItem(
                            id = "narvesen_5",
                            name = "Ваучер Narvesen €5",
                            description = "Мгновенный цифровой код. Кофе, закуски и свежая пресса всегда под рукой.",
                            cost = 200,
                            type = "VOUCHER",
                            requiredLevel = null,
                            badgeText = "VOUCHER"
                        ),
                        ShopItem(
                            id = "bolt_food_10",
                            name = "Доставка Bolt Food €10",
                            description = "Закажите обед или ужин с доставкой прямо к вашим координатам.",
                            cost = 350,
                            type = "VOUCHER",
                            requiredLevel = null,
                            badgeText = "VOUCHER"
                        ),
                        ShopItem(
                            id = "wolt_10",
                            name = "Кредит Wolt €10",
                            description = "Доставка еды или продуктов из любого заведения Латвии.",
                            cost = 500,
                            type = "VOUCHER",
                            requiredLevel = null,
                            badgeText = "VOUCHER"
                        ),
                        ShopItem(
                            id = "amazon_15",
                            name = "Карта Amazon €15",
                            description = "Глобальный цифровой ваучер. Покупайте гаджеты или физические товары.",
                            cost = 800,
                            type = "VOUCHER",
                            requiredLevel = "AGENT+",
                            badgeText = "VOUCHER",
                            isLocked = true
                        ),
                        ShopItem(
                            id = "scan_boost_24h",
                            name = "Ускоритель сканов 24ч",
                            description = "Двойные награды за все сканирования ваших нод в течение 24 часов.",
                            cost = 150,
                            type = "BOOST",
                            requiredLevel = null,
                            badgeText = "BOOST"
                        ),
                        ShopItem(
                            id = "qq_plus_monthly",
                            name = "QQ+ Подписка на месяц",
                            description = "Премиум-подписка агента с эксклюзивными бонусами и элитным статусом.",
                            cost = 1000,
                            type = "SUBSCRIPTION",
                            requiredLevel = "PRO+",
                            badgeText = "SUBSCRIPTION",
                            isLocked = true
                        )
                    )
                    dao.insertShopItems(prePopulatedShopItems)

                    // Add some boilerplate transactions to simulate experience
                    dao.insertTransaction(
                        CoinTransaction(
                            amount = 25,
                            type = "placement",
                            referenceName = "Deployed QR-102"
                        )
                    )
                    dao.insertTransaction(
                        CoinTransaction(
                            amount = 50,
                            type = "cleaner",
                            referenceName = "Neutralized compromised hub"
                        )
                    )
                }
            }
        }
    }
}
