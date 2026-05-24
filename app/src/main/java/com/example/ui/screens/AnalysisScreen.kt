package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.PredictionEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.CrashRoundResult
import com.example.ui.viewmodel.AeroPredictorViewModel
import java.util.Locale

@Composable
fun AnalysisScreen(
    viewModel: AeroPredictorViewModel,
    userName: String,
    phoneNumber: String,
    onBackClick: () -> Unit
) {
    val isScanning by viewModel.isScanning.collectAsState()
    val scanProgress by viewModel.scanProgress.collectAsState()
    val currentLiveMultiplier by viewModel.currentLiveMultiplier.collectAsState()
    val liveMultiplierFloat by viewModel.liveMultiplierFloat.collectAsState()

    val lastMultiplier by viewModel.lastMultiplierPrediction.collectAsState()
    val lastStatusMsg by viewModel.lastIaStatusMessage.collectAsState()
    val personalizedSlogan by viewModel.personalizedMessage.collectAsState()

    // History inputs
    val predictionHistory by viewModel.predictionHistory.collectAsState()

    // Simulated Bet properties
    val demoBalance by viewModel.demoBalance.collectAsState()
    val betAmount by viewModel.betAmount.collectAsState()
    val autoCashoutValue by viewModel.autoCashoutValue.collectAsState()
    val isFlightActive by viewModel.isFlightActive.collectAsState()
    val hasPlacedSimulatedBet by viewModel.hasPlacedSimulatedBet.collectAsState()
    val hasCashedOut by viewModel.hasCashedOut.collectAsState()
    val wonAmountThisRound by viewModel.wonAmountThisRound.collectAsState()

    val recentRoundResults by viewModel.recentRoundResults.collectAsState()
    val consecutiveLosses by viewModel.consecutiveLosses.collectAsState()

    var isManualTabActive by remember { mutableStateOf(true) }
    var activeBottomTab by remember { mutableStateOf("jogo") } // "jogo" or "apostas" or "ranking"

    ParticleBackground(isAtmosphericIntense = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF030304))
        ) {
            // 1. Sleek Top Aviator Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 40.dp, bottom = 8.dp, start = 12.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier
                        .size(34.dp)
                        .background(Color(0xFF1E1E24), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Voltar",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Wing Logo & AVIATOR PREDICTOR IA text
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Drawing sleek red plane brand indicator icon
                    Box(
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .size(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✈",
                            color = Color(0xFFE50914),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Text(
                        text = "AVIATOR PREDICTOR IA",
                        color = Color(0xFFE50914),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.SansSerif,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // 2. Horizontal Header Carousel of Recent Rounds Capsule Highlights
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .background(Color(0xFF030304))
                    .padding(vertical = 4.dp, horizontal = 12.dp)
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(recentRoundResults) { result ->
                        val capsuleBg = when {
                            result.isGolden -> Color(0x33FFB300)
                            result.isPurple -> Color(0x33A033FF)
                            else -> Color(0x1A8B8A9E)
                        }
                        val capsuleBorder = when {
                            result.isGolden -> Color(0xFFFFB300)
                            result.isPurple -> Color(0xFF9F33FF)
                            else -> Color(0xFF2E2E36)
                        }
                        val capsuleText = when {
                            result.isGolden -> Color(0xFFFFB300)
                            result.isPurple -> Color(0xFFD694FF)
                            else -> Color(0xFF32FF32)
                        }

                        Box(
                            modifier = Modifier
                                .background(capsuleBg, RoundedCornerShape(12.dp))
                                .border(1.dp, capsuleBorder, RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = String.format(Locale.US, "%.2fx", result.multiplier),
                                color = capsuleText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // Main screen lists body
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {

                // 3. Central flight coordinate matrix visualizer
                item {
                    AviatorFlightGraph(
                        isScanningState = isScanning,
                        scanProgress = scanProgress,
                        isFlightActive = isFlightActive,
                        liveMultiplierStr = currentLiveMultiplier,
                        liveMultiplierFloat = liveMultiplierFloat,
                        lastPredictedMultiplier = lastMultiplier
                    )
                }

                // 4. AI Predictor Command Console Dock
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF14151C), RoundedCornerShape(12.dp))
                            .border(1.dp, Color(0xFF1E202B), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "COORDENADAS PREDITIVAS IA",
                                    color = Color(0xFFFFB100),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = if (consecutiveLosses >= 4) "SUPORTE ESPECIAL ATIVADO (SINAL DE ULTRA PICO)" else "ANALISADOR PRONTO PARA ESCANEAMENTO",
                                    color = if (consecutiveLosses >= 4) Color(0xFFFF2E2E) else Color(0xFF8B8A9E),
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }

                            if (consecutiveLosses > 0) {
                                Box(
                                    modifier = Modifier
                                        .background(Color(0x22E50914), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "PERDAS SEGUIDAS: $consecutiveLosses / 4",
                                        color = Color(0xFFFF5252),
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (lastMultiplier != null && !isScanning) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFF030304), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "🤖 PREVISÃO REVELADA:",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace
                                    )
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0x3332FF32), RoundedCornerShape(4.dp))
                                            .border(1.dp, Color(0xFF32FF32), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 8.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = lastMultiplier ?: "",
                                            color = Color(0xFF32FF32),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Black,
                                            fontFamily = FontFamily.Monospace
                                        )
                                    }
                                }

                                Text(
                                    text = lastStatusMsg ?: "",
                                    color = Color(0xFF8B8A9E),
                                    fontSize = 9.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        } else if (isScanning) {
                            LinearProgressIndicator(
                                progress = { scanProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(2.dp)),
                                color = Color(0xFFFF2E2E),
                                trackColor = Color(0xFF1E202B),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "CALIBRANDO ALGORITMO: ${(scanProgress * 100).toInt()}%",
                                color = Color(0xFFFF2E2E),
                                fontSize = 8.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "Clique em ANALISAR VOO COM IA para que o radar faça a varredura e configure o próximo voo seguro.",
                                color = Color(0xFF8B8A9E),
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Trigger button for Analysis
                        Button(
                            onClick = { viewModel.runFlightAnalysis(userName) },
                            enabled = !isScanning && !isFlightActive,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFFFB100),
                                disabledContainerColor = Color(0xFF2E2E36)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Text(
                                text = if (isScanning) "RADAR EM VARREDURA..." else "ANALISAR VOO COM IA 🤖",
                                color = if (isScanning) Color(0xFF8B8A9E) else Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                }

                // 7. Mini Operator slogan display card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF14151C), RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF1E202B), RoundedCornerShape(8.dp))
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "⚡ $personalizedSlogan ⚡",
                            color = Color(0xFFFFB100),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // AI Predictions History Header
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "HISTÓRICO DE ANÁLISES IA",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                // AI Predictions List
                if (predictionHistory.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF14151C).copy(alpha = 0.6f), RoundedCornerShape(8.dp))
                                .padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "NENHUM FLUXO RECENTE ANALISADO",
                                color = Color(0xFF6B6A78),
                                fontSize = 10.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    items(predictionHistory) { record ->
                        PredictionLogItem(record)
                    }

                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = { viewModel.clearAllHistory() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, Color(0xFFFF2E2E).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFF5252), modifier = Modifier.size(14.dp))
                                Text("LIMPAR HISTÓRICO DE ANÁLISES", color = Color(0xFFFF5252), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PredictionLogItem(record: PredictionEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF14151C).copy(alpha = 0.7f), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF1E202B), RoundedCornerShape(8.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "VETOR TELEMETRIA IA",
                color = Color(0xFFFFB100),
                fontSize = 7.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = record.message,
                color = Color.White,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Medium
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = record.hourString,
                color = Color(0xFF8B8A9E),
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(end = 8.dp)
            )

            Box(
                modifier = Modifier
                    .background(Color(0x33FF2E2E), RoundedCornerShape(4.dp))
                    .border(0.8.dp, Color(0xFFFF2E2E), RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = record.multiplier,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
