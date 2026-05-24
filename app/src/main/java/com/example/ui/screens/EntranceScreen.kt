package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CyberButton
import com.example.ui.components.NeonCard
import com.example.ui.components.ParticleBackground
import com.example.ui.components.drawDeltaWingPlane
import com.example.ui.theme.*
import com.example.ui.viewmodel.AeroPredictorViewModel
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntranceScreen(
    viewModel: AeroPredictorViewModel,
    onEnterClick: (String, String) -> Unit
) {
    val nameState by viewModel.userNameInput.collectAsState()
    val phoneState by viewModel.userPhoneInput.collectAsState()
    val isNight by viewModel.isNightTime.collectAsState()
    val isMadrugada by viewModel.isEarlyMorningMadrugada.collectAsState()

    val keyboardController = LocalSoftwareKeyboardController.current

    // Set up slow flying background drone jet motion
    val infiniteTransition = rememberInfiniteTransition(label = "entrance_loops")
    
    // Slow left-to-right hovering wing flight path
    val horizOffsetFraction by infiniteTransition.animateFloat(
        initialValue = -0.15f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "plane_horiz"
    )

    // Vertical hover altitude wiggle
    val verticalHoverBias by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = SineWaveEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "plane_height"
    )

    ParticleBackground(isAtmosphericIntense = isNight) {
        // Draw the slow flying background aircraft inside the background box layer
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center)
        ) {
            val width = size.width
            val height = size.height

            val posX = horizOffsetFraction * width
            // Flies horizontally around 20% height of screen with continuous hovering oscillation
            val posY = (height * 0.22f) + verticalHoverBias

            // Backing neon exhaust thruster streak line
            drawLine(
                color = AccentRed.copy(alpha = 0.24f),
                start = Offset(posX - 90.dp.toPx(), posY),
                end = Offset(posX, posY),
                strokeWidth = 3.dp.toPx()
            )

            // Drawing custom neon plane
            drawDeltaWingPlane(
                center = Offset(posX, posY),
                size = 28.dp.toPx(),
                angleDegree = 90f, // Flying forward right side horizontally
                isGlow = true
            )
            drawDeltaWingPlane(
                center = Offset(posX, posY),
                size = 28.dp.toPx(),
                angleDegree = 90f,
                isGlow = false
            )
        }

        // Inner scrolling layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.12f))

            // Premium Tech Badge Label
            Box(
                modifier = Modifier
                    .background(CyberGold.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                    .border(0.8.dp, CyberGold.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "CLOUD PREDICTION AI SYSTEMS V4.9",
                    color = CyberGold,
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Logo Brand Header
            Text(
                text = "AERO PREDICTOR X",
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )

            Text(
                text = "SISTEMA SELETO DE INTELIGÊNCIA AEROESPACIAL",
                color = MutedSmoke,
                fontSize = 9.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.weight(0.08f))

            // Main Credential Entry Card
            NeonCard(borderColor = NeonRed.copy(alpha = 0.45f)) {
                Text(
                    text = "CREDENCIAMENTO INSTANTÂNEO",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.align(Alignment.Start)
                )

                Text(
                    text = "Insira as chaves básicas de operador para calibrar o transmissor de dados.",
                    color = MutedSmoke,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .padding(top = 6.dp, bottom = 18.dp)
                        .align(Alignment.Start)
                )

                // Name Input Field
                OutlinedTextField(
                    value = nameState,
                    onValueChange = { viewModel.userNameInput.value = it },
                    label = { 
                        Text(
                            "NOME DO OPERADOR", 
                            fontFamily = FontFamily.Monospace, 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Medium
                        ) 
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonRed,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = NeonRed,
                        unfocusedLabelColor = MutedSmoke,
                        cursorColor = NeonRed
                    ),
                    shape = RoundedCornerShape(6.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                )

                // Phone Input Field
                OutlinedTextField(
                    value = phoneState,
                    onValueChange = { viewModel.userPhoneInput.value = it },
                    label = { 
                        Text(
                            "CONTATO (TELEFONE)", 
                            fontFamily = FontFamily.Monospace, 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Medium
                        ) 
                    },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = CyberGold,
                        unfocusedBorderColor = BorderGray,
                        focusedLabelColor = CyberGold,
                        unfocusedLabelColor = MutedSmoke,
                        cursorColor = CyberGold
                    ),
                    shape = RoundedCornerShape(6.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )

                // Action Starter Button
                CyberButton(
                    text = "Iniciar Análise",
                    onClick = {
                        keyboardController?.hide()
                        onEnterClick(nameState, phoneState)
                    },
                    isPrimary = true
                )
            }

            Spacer(modifier = Modifier.weight(0.12f))

            // Sub-info alert text
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "AMBIENTE TOTALMENTE OFFLINE & SIMULADO",
                    color = MutedSmoke.copy(alpha = 0.65f),
                    fontSize = 9.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "Geração de resultados sem compromisso real. Apenas entretimento espacial.",
                    color = MutedSmoke.copy(alpha = 0.45f),
                    fontSize = 8.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }
    }
}

private val SineWaveEasing = Easing { fraction ->
    sin(fraction * Math.PI).toFloat()
}
