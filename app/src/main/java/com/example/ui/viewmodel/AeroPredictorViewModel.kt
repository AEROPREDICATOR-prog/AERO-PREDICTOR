package com.example.ui.viewmodel

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.database.PredictionEntity
import com.example.data.database.PredictionRepository
import com.example.util.SoundSynthesizer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

sealed class ScreenState {
    object Entrance : ScreenState()
    data class Analysis(val userName: String, val phoneNumber: String) : ScreenState()
}

// Representing last results in bubble headers
data class CrashRoundResult(
    val multiplier: Double,
    val isGolden: Boolean = multiplier >= 10.0,
    val isPurple: Boolean = multiplier >= 2.0 && multiplier < 10.0
)

class AeroPredictorViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = PredictionRepository(database.predictionDao())

    // UI screen flow
    private val _screenState = MutableStateFlow<ScreenState>(ScreenState.Entrance)
    val screenState: StateFlow<ScreenState> = _screenState.asStateFlow()

    // History log Flow
    val predictionHistory: StateFlow<List<PredictionEntity>> = repository.allPredictions.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current inputs for entrance screen
    val userNameInput = MutableStateFlow("")
    val userPhoneInput = MutableStateFlow("")

    // Active AI Scan State
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    // The current simulated changing multiplier during live flight
    private val _currentLiveMultiplier = MutableStateFlow("1.00x")
    val currentLiveMultiplier: StateFlow<String> = _currentLiveMultiplier.asStateFlow()

    private val _liveMultiplierFloat = MutableStateFlow(1.0f)
    val liveMultiplierFloat: StateFlow<Float> = _liveMultiplierFloat.asStateFlow()

    // Finalized AI result fields
    private val _lastMultiplierPrediction = MutableStateFlow<String?>(null)
    val lastMultiplierPrediction: StateFlow<String?> = _lastMultiplierPrediction.asStateFlow()

    private val _lastIaStatusMessage = MutableStateFlow<String?>(null)
    val lastIaStatusMessage: StateFlow<String?> = _lastIaStatusMessage.asStateFlow()

    private val _personalizedMessage = MutableStateFlow("")
    val personalizedMessage: StateFlow<String> = _personalizedMessage.asStateFlow()

    // Interactive Demo Simulation properties (to closely mimic the provided premium interface image)
    private val _demoBalance = MutableStateFlow(10000.0)
    val demoBalance: StateFlow<Double> = _demoBalance.asStateFlow()

    private val _betAmount = MutableStateFlow(100.0)
    val betAmount: StateFlow<Double> = _betAmount.asStateFlow()

    private val _autoCashoutValue = MutableStateFlow(2.0)
    val autoCashoutValue: StateFlow<Double> = _autoCashoutValue.asStateFlow()

    private val _isFlightActive = MutableStateFlow(false)
    val isFlightActive: StateFlow<Boolean> = _isFlightActive.asStateFlow()

    private val _hasPlacedSimulatedBet = MutableStateFlow(false)
    val hasPlacedSimulatedBet: StateFlow<Boolean> = _hasPlacedSimulatedBet.asStateFlow()

    private val _hasCashedOut = MutableStateFlow(false)
    val hasCashedOut: StateFlow<Boolean> = _hasCashedOut.asStateFlow()

    private val _wonAmountThisRound = MutableStateFlow(0.0)
    val wonAmountThisRound: StateFlow<Double> = _wonAmountThisRound.asStateFlow()

    // Consecutive Simulated Losses Counter
    private val _consecutiveLosses = MutableStateFlow(0)
    val consecutiveLosses: StateFlow<Int> = _consecutiveLosses.asStateFlow()

    private val _consecutiveWins = MutableStateFlow(0)
    val consecutiveWins: StateFlow<Int> = _consecutiveWins.asStateFlow()

    // Recent flights list in header carousel
    private val _recentRoundResults = MutableStateFlow<List<CrashRoundResult>>(
        listOf(
            CrashRoundResult(1.23),
            CrashRoundResult(2.50),
            CrashRoundResult(7.80),
            CrashRoundResult(1.12),
            CrashRoundResult(3.25),
            CrashRoundResult(9.70),
            CrashRoundResult(1.50),
            CrashRoundResult(2.10),
            CrashRoundResult(4.60),
            CrashRoundResult(1.00)
        )
    )
    val recentRoundResults: StateFlow<List<CrashRoundResult>> = _recentRoundResults.asStateFlow()

    // Environment info (influences graphics intensity and prediction characteristics)
    private val _isNightTime = MutableStateFlow(false)
    val isNightTime: StateFlow<Boolean> = _isNightTime.asStateFlow()

    private val _isEarlyMorningMadrugada = MutableStateFlow(false)
    val isEarlyMorningMadrugada: StateFlow<Boolean> = _isEarlyMorningMadrugada.asStateFlow()

    private var activeFlightJob: Job? = null

    init {
        checkTimeOfDay()
    }

    fun checkTimeOfDay() {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        // Night is between 18:00 (6 PM) and 05:59 AM
        _isNightTime.value = hour >= 18 || hour < 6
        // Madrugada is early morning (midnight to 5:59 AM)
        _isEarlyMorningMadrugada.value = hour in 0..5
    }

    fun enterAnalysis(userName: String, phone: String) {
        val sanitizedName = userName.trim().ifEmpty { "Alex" }
        _screenState.value = ScreenState.Analysis(sanitizedName, phone)
        updatePersonalizedMessage(sanitizedName)
        SoundSynthesizer.playIntro()
        vibratePhone(100)
    }

    fun logout() {
        activeFlightJob?.cancel()
        _screenState.value = ScreenState.Entrance
        _lastMultiplierPrediction.value = null
        _lastIaStatusMessage.value = null
        _scanProgress.value = 0f
        _isScanning.value = false
        _isFlightActive.value = false
        _hasPlacedSimulatedBet.value = false
        _hasCashedOut.value = false
    }

    private fun updatePersonalizedMessage(name: String) {
        val messages = listOf(
            "Boa sorte, $name",
            "Hoje pode ser seu grande voo, $name",
            "A IA escolheu um bom momento para você, $name",
            "Prepare-se para um possível pico, $name"
        )
        _personalizedMessage.value = messages.random()
    }

    // Adjust simulated bet values
    fun selectPresetBet(amount: Double) {
        _betAmount.value = amount
        SoundSynthesizer.playClick()
        vibratePhone(15)
    }

    fun adjustBet(delta: Double) {
        val next = _betAmount.value + delta
        if (next >= 1.0) {
            _betAmount.value = next
            SoundSynthesizer.playClick()
            vibratePhone(15)
        }
    }

    fun adjustAutoCashout(delta: Double) {
        val next = _autoCashoutValue.value + delta
        if (next >= 1.01) {
            _autoCashoutValue.value = String.format(Locale.US, "%.2f", next).toDouble()
            SoundSynthesizer.playClick()
            vibratePhone(15)
        }
    }

    fun setAutoCashout(value: Double) {
        _autoCashoutValue.value = value
        SoundSynthesizer.playClick()
        vibratePhone(15)
    }

    // Place simulated bet
    fun toggleSimulatedBet() {
        if (_isFlightActive.value) {
            // Can't place bet while flight is already underway in this turn
            return
        }
        val isCurrentBetPlaced = _hasPlacedSimulatedBet.value
        if (!isCurrentBetPlaced) {
            val currentBal = _demoBalance.value
            val betVal = _betAmount.value
            if (currentBal >= betVal) {
                _demoBalance.value = currentBal - betVal
                _hasPlacedSimulatedBet.value = true
                _hasCashedOut.value = false
                _wonAmountThisRound.value = 0.0
                SoundSynthesizer.playClick()
                vibratePhone(35)
            }
        } else {
            // Cancel bid before flight starts
            val currentBal = _demoBalance.value
            val betVal = _betAmount.value
            _demoBalance.value = currentBal + betVal
            _hasPlacedSimulatedBet.value = false
            SoundSynthesizer.playClick()
            vibratePhone(35)
        }
    }

    // Manual Cashout trigger ("LEVANTAR")
    fun triggerManualCashout() {
        if (_isFlightActive.value && _hasPlacedSimulatedBet.value && !_hasCashedOut.value) {
            performSuccessCashout(_liveMultiplierFloat.value.toDouble())
        }
    }

    private fun performSuccessCashout(coefficient: Double) {
        _hasCashedOut.value = true
        val winningAmount = _betAmount.value * coefficient
        _demoBalance.value = _demoBalance.value + winningAmount
        _wonAmountThisRound.value = winningAmount
        
        _consecutiveLosses.value = 0
        _consecutiveWins.value = _consecutiveWins.value + 1

        SoundSynthesizer.playSuccess()
        vibratePhone(280)
    }

    // Quick reset demo level
    fun performDemoDeposit() {
        _demoBalance.value = 10000.0
        SoundSynthesizer.playSuccess()
        vibratePhone(150)
    }

    // AI Prediction triggers (TELA 2 - IA PREDICTOR)
    fun runFlightAnalysis(name: String) {
        if (_isScanning.value || _isFlightActive.value) return

        viewModelScope.launch {
            _isScanning.value = true
            _scanProgress.value = 0f
            _lastMultiplierPrediction.value = null
            _lastIaStatusMessage.value = null

            // High aesthetic scan phase
            val durationSteps = 25
            val stepDelay = 120L

            for (step in 1..durationSteps) {
                val progressValue = step.toFloat() / durationSteps
                _scanProgress.value = progressValue

                // Quick realistic rolling decimals on diagnostic display
                val randomRolling = Random.nextDouble(1.0, 9.9)
                _currentLiveMultiplier.value = String.format(Locale.US, "%.2fx", randomRolling)

                if (step % 2 == 0) {
                    SoundSynthesizer.playScanBeep()
                    vibratePhone(10)
                }
                delay(stepDelay)
            }

            // Core Custom Loss Multiplier Selection Algorithm:
            // "nao so deve entregar numero grandes mas numeros pequenos tmbm apartir de 1 ate 1000x de uma foema aleatoria."
            // "se a pessoa perdeu 4 vezes seguidas na proxima vez a analise deve entrgar um numero grande."
            
            val consecutiveLossCount = _consecutiveLosses.value
            val chosenMultiplier: Double = if (consecutiveLossCount >= 4) {
                // Guaranteed massive, highly explosive multiplier because of 4 sequential simulated losses!
                Random.nextDouble(50.0, 1000.0)
            } else {
                // Dynamic random ranges from 1.0 up to 1000.0 based on real weighted crash chance distributions
                val distributionRoll = Random.nextDouble(100.0)
                when {
                    distributionRoll < 60.0 -> {
                        // 60% standard low multiplier rounds (1.0x to 2.2x)
                        Random.nextDouble(1.01, 2.2)
                    }
                    distributionRoll < 85.0 -> {
                        // 25% medium range multiplier rounds (2.21x to 10.0x)
                        Random.nextDouble(2.21, 10.0)
                    }
                    distributionRoll < 97.0 -> {
                        // 12% high-end tech climbs (10.01x to 45.0x)
                        Random.nextDouble(10.01, 45.0)
                    }
                    else -> {
                        // 3% ultra-rare cinematic peak overclocks (45.01x up to 1000.0x)
                        Random.nextDouble(45.01, 1000.0)
                    }
                }
            }

            // Format multiplier string cleanly
            val predictionStr = String.format(Locale.US, "%.2fx", chosenMultiplier)
            _lastMultiplierPrediction.value = predictionStr
            
            // Highlight live indicator
            _currentLiveMultiplier.value = predictionStr

            // Beautiful prompt message lines
            val statusMessages = listOf(
                "A hora do pico é agora",
                "Grande subida detectada",
                "Alta probabilidade de voo longo",
                "Sistema detectou multiplicador elevado",
                "Momento perfeito identificado"
            )
            val selectedStatus = statusMessages.random()
            _lastIaStatusMessage.value = selectedStatus

            // Slogan triggers
            updatePersonalizedMessage(name)

            SoundSynthesizer.playSuccess()
            vibratePhone(250)

            // Auto log database saving
            val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val formattedTime = sdf.format(Calendar.getInstance().time)

            val newRecord = PredictionEntity(
                userName = name,
                multiplier = predictionStr,
                message = selectedStatus,
                hourString = formattedTime
            )
            repository.insert(newRecord)

            _isScanning.value = false

            // Automatically launch flight simulation matching our prediction!
            triggerSimulatedFlight(chosenMultiplier)
        }
    }

    // Real-time flight animation climbing logic
    private fun triggerSimulatedFlight(targetLimitMultiplier: Double) {
        activeFlightJob?.cancel()
        activeFlightJob = viewModelScope.launch {
            _isFlightActive.value = true
            _hasCashedOut.value = false
            _wonAmountThisRound.value = 0.0
            
            _liveMultiplierFloat.value = 1.0f
            _currentLiveMultiplier.value = "1.00x"

            // Log time characteristics
            val isMadrugada = _isEarlyMorningMadrugada.value

            // The speed of climb accelerates or depends on limit multiplier
            var currentFactor = 1.0
            val incrementBase = 0.04
            
            while (currentFactor < targetLimitMultiplier) {
                // Faster climbing curve
                val climbStep = incrementBase * (1.0 + (currentFactor * 0.08))
                currentFactor += climbStep
                
                if (currentFactor >= targetLimitMultiplier) {
                    currentFactor = targetLimitMultiplier
                }

                _liveMultiplierFloat.value = currentFactor.toFloat()
                _currentLiveMultiplier.value = String.format(Locale.US, "%.2fx", currentFactor)

                // Detect Auto Cashout threshold execution
                val userPlacedBet = _hasPlacedSimulatedBet.value
                val userAlreadyCashedOut = _hasCashedOut.value
                val autoTarget = _autoCashoutValue.value
                if (userPlacedBet && !userAlreadyCashedOut && currentFactor >= autoTarget) {
                    performSuccessCashout(autoTarget)
                }

                // Dynamic speed delay loops
                val adaptiveDelay = if (currentFactor > 30.0) 25L else if (currentFactor > 10.0) 45L else 75L
                delay(adaptiveDelay)
            }

            // Flight finished! FLY AWAY CRASH STATE ("VOOU ALTO!")
            SoundSynthesizer.playChirp(400f, 150f, 300)
            vibratePhone(120)

            // Process simulated balance loss outcome
            val userPlacedBet = _hasPlacedSimulatedBet.value
            val userAlreadyCashedOut = _hasCashedOut.value
            if (userPlacedBet && !userAlreadyCashedOut) {
                // Player failed to cashout in time, this is a loss!
                _consecutiveLosses.value = _consecutiveLosses.value + 1
                _consecutiveWins.value = 0
            }

            // Reset round state
            _isFlightActive.value = false
            _hasPlacedSimulatedBet.value = false

            // Add result to top list carousel history
            val isPurple = targetLimitMultiplier >= 2.0 && targetLimitMultiplier < 10.0
            val isGold = targetLimitMultiplier >= 10.0
            val newElement = CrashRoundResult(targetLimitMultiplier, isGold, isPurple)
            
            val updatedList = (listOf(newElement) + _recentRoundResults.value).take(12)
            _recentRoundResults.value = updatedList
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
            vibratePhone(50)
            SoundSynthesizer.playClick()
        }
    }

    private fun vibratePhone(durationMs: Long) {
        val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                try {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            } else {
                try {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}

