package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.QQDatabase
import com.example.data.model.*
import com.example.data.repository.QQRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class QQViewModel(application: Application) : AndroidViewModel(application) {

    private val database = QQDatabase.getDatabase(application, viewModelScope)
    private val repository = QQRepository(database.qqDao())

    // --- Core Database Flows ---
    val profileState: StateFlow<Profile> = repository.profileFlow
        .map { it ?: Profile() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = Profile()
        )

    val qrPointsState: StateFlow<List<QRPoint>> = repository.qrPointsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val transactionsState: StateFlow<List<CoinTransaction>> = repository.transactionsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val shopItemsState: StateFlow<List<ShopItem>> = repository.shopItemsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val cleanerReportsState: StateFlow<List<CleanerReport>> = repository.cleanerReportsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- Interactive Local UI States ---
    private val _isScanBoostActive = MutableStateFlow(true)
    val isScanBoostActive: StateFlow<Boolean> = _isScanBoostActive.asStateFlow()

    private val _scanBoostTimeLeft = MutableStateFlow("14:23 Left")
    val scanBoostTimeLeft: StateFlow<String> = _scanBoostTimeLeft.asStateFlow()

    // Setup selected tab (0 = Map, 1 = Deploy, 2 = Cleaner, 3 = Ranks, 4 = More)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    // Deploy steps (0 = Scan sticker, 1 = Take photo, 2 = GPS coordinate verification)
    private val _deployStep = MutableStateFlow(0)
    val deployStep: StateFlow<Int> = _deployStep.asStateFlow()

    // Simulated camera inputs
    private val _scannedStickerId = MutableStateFlow<String?>(null)
    val scannedStickerId: StateFlow<String?> = _scannedStickerId.asStateFlow()

    private val _takenPhotoUri = MutableStateFlow<String?>(null)
    val takenPhotoUri: StateFlow<String?> = _takenPhotoUri.asStateFlow()

    // Message status overlays
    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = _feedbackMessage.asStateFlow()

    // Toggle for Week/AllTime in Leaderboard (false = Week, true = AllTime)
    private val _leaderboardAllTime = MutableStateFlow(true)
    val leaderboardAllTime: StateFlow<Boolean> = _leaderboardAllTime.asStateFlow()

    // Methods to interact

    fun selectTab(tab: Int) {
        _selectedTab.value = tab
    }

    fun setLeaderboardFilter(allTime: Boolean) {
        _leaderboardAllTime.value = allTime
    }

    fun advanceDeployStep() {
        val current = _deployStep.value
        if (current < 2) {
            _deployStep.value = current + 1
        }
    }

    fun resetDeployFlow() {
        _deployStep.value = 0
        _scannedStickerId.value = null
        _takenPhotoUri.value = null
    }

    // Interactive deploy process
    fun scanStickerCode(code: String) {
        _scannedStickerId.value = code
        _feedbackMessage.value = "Стикер $code успешно привязан!"
        advanceDeployStep()
    }

    fun captureDeployPhoto() {
        _takenPhotoUri.value = "internal_cache_uri_proof.jpg"
        advanceDeployStep()
    }

    fun completeDeployment(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            val code = _scannedStickerId.value ?: "QQ-STK-${(100..999).random()}"
            val success = repository.deployQRPoint(
                qrCodeId = code,
                latitude = latitude,
                longitude = longitude,
                photoUri = _takenPhotoUri.value
            )
            if (success) {
                _feedbackMessage.value = "Голографическая нода развернута! Получено +25 QQ и +10 XP"
                selectTab(0) // Back to map
                resetDeployFlow()
            }
        }
    }

    // Cleaner Actions
    fun completeCleanAction(nodeId: String, nodeName: String) {
        viewModelScope.launch {
            val success = repository.cleanQRPoint(
                nodeId = nodeId,
                nodeName = nodeName,
                beforePhotoUri = "damage_log_before.jpg",
                afterPhotoUri = "neutralized_log_after.jpg"
            )
            if (success) {
                _feedbackMessage.value = "Нода нейтрализована! Получено +50 QQ коинов и +25 XP"
                selectTab(0) // Back to map
            }
        }
    }

    // Shop Actions
    fun purchaseItem(item: ShopItem) {
        viewModelScope.launch {
            val success = repository.purchaseShopItem(item)
            if (success) {
                _feedbackMessage.value = "Купон получен! Код цифрового ваучера записан."
            } else {
                _feedbackMessage.value = "ОШИБКА: Недостаточно коинов QQ! Размещайте ноды для заработка."
            }
        }
    }

    // Smart-ID Verification Action
    fun verifyViaSmartID() {
        viewModelScope.launch {
            val success = repository.verifySmartId()
            if (success) {
                _feedbackMessage.value = "Smart-ID привязан! Уровень верификации 2: АКТИВЕН"
            }
        }
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    // Simulated node scan incoming for local play
    fun simulateRandomScanReceived() {
        viewModelScope.launch {
            val profile = profileState.value
            val qrList = qrPointsState.value
            if (qrList.isEmpty()) {
                _feedbackMessage.value = "Разместите сначала QR-ноду в Риге для симуляции сканирования!"
                return@launch
            }

            val randomPoint = qrList.random()
            val rewardAmount = if (randomPoint.isHighTraffic || _isScanBoostActive.value) 20 else 10

            // Add scans + increment values
            database.qqDao().updateQRPointStatus(
                id = randomPoint.id,
                status = "active",
                scans = randomPoint.totalScans + 1
            )

            val updatedProfile = profile.copy(
                qqCoins = profile.qqCoins + rewardAmount,
                xp = profile.xp + 5,
                totalScans = profile.totalScans + 1
            )
            database.qqDao().insertProfile(updatedProfile)

            // Log transaction
            database.qqDao().insertTransaction(
                CoinTransaction(
                    amount = rewardAmount,
                    type = "scan",
                    referenceName = "Earned scan reward on ${randomPoint.qrCodeId}"
                )
            )

            _feedbackMessage.value = "СИГНАЛ: Клиент отсканировал ${randomPoint.qrCodeId}! Получено +$rewardAmount QQ коинов!"
        }
    }
}
