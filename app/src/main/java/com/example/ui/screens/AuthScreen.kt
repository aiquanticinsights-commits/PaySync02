package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.PaySyncViewModel

@Composable
fun AuthScreen(viewModel: PaySyncViewModel, modifier: Modifier = Modifier) {
    val pinBuffer by viewModel.pinBuffer.collectAsState()
    val pinError by viewModel.pinError.collectAsState()
    val currentTheme by viewModel.currentTheme.collectAsState()
    val showBiometricPrompt by viewModel.showBiometricPrompt.collectAsState()
    val biometricLockEnabled by viewModel.biometricLockEnabled.collectAsState()

    // Dynamic split-complementary theme mapping
    data class AuthThemeColors(
        val primaryColor: Color,
        val accentColor: Color,
        val backgroundSlate: Color,
        val cardSlate: Color,
        val whiteText: Color,
        val grayText: Color
    )

    val themeConfig = when (currentTheme) {
        com.example.ui.viewmodel.AppThemePalette.ONEPLUS_CRIMSON -> AuthThemeColors(
            primaryColor = Color(0xFFEB0029), // Crimson primary
            accentColor = Color(0xFF00E5FF),  // Cyan/Teal accent
            backgroundSlate = Color(0xFF0F1012), // Background slate
            cardSlate = Color(0xFF1E2024), // Card slate
            whiteText = Color(0xFFE3E4E8), // White text
            grayText = Color(0xFF8E9094)  // Gray text
        )
        com.example.ui.viewmodel.AppThemePalette.AURORA_MINT -> AuthThemeColors(
            primaryColor = Color(0xFF00E676), // Mint primary
            accentColor = Color(0xFFE040FB), // Magenta accent
            backgroundSlate = Color(0xFF0A0F0D), // Dark cosmic green-black
            cardSlate = Color(0xFF121B18), // Deep emerald-gray card
            whiteText = Color(0xFFE2EBE6), // Cool light gray text
            grayText = Color(0xFF8C9691)  // Darker minty gray text
        )
        com.example.ui.viewmodel.AppThemePalette.AMBER_INDIGO -> AuthThemeColors(
            primaryColor = Color(0xFFFF9100), // Amber Gold primary
            accentColor = Color(0xFF2979FF), // Indigo Blue accent
            backgroundSlate = Color(0xFF090C15), // Twilight blue-black background
            cardSlate = Color(0xFF131828), // Dark indigo card
            whiteText = Color(0xFFE5E7EB), // Silver light gray text
            grayText = Color(0xFF94A3B8)  // Blue-gray subtext
        )
    }

    val primaryColor = themeConfig.primaryColor
    val accentColor = themeConfig.accentColor
    val backgroundSlate = themeConfig.backgroundSlate
    val cardSlate = themeConfig.cardSlate
    val whiteText = themeConfig.whiteText
    val grayText = themeConfig.grayText

    val oxygenRed = primaryColor

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundSlate)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp)
        ) {
            // OnePlus Red Accent Bracket Banner
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(oxygenRed.copy(alpha = 0.15f))
                    .border(1.dp, oxygenRed, RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Secure Lock",
                    tint = oxygenRed,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI-Quantic Android Sandbox",
                    color = whiteText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(36.dp))

            // OnePlus Brand Logo Mimic Box: Red Badge
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(oxygenRed),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "AQI+",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "NEVER SETTLE",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = oxygenRed,
                letterSpacing = 4.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "PaySync Locker",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = whiteText
            )

            Text(
                text = "Authorized Financial Portal • OP-9R-Optimized",
                fontSize = 12.sp,
                color = grayText,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(28.dp))

            // PIN Indicator Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (i in 1..4) {
                    val isActive = pinBuffer.length >= i
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(if (isActive) oxygenRed else cardSlate)
                            .border(1.5.dp, if (isActive) oxygenRed else grayText.copy(alpha = 0.4f), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // PIN Error Panel
            Box(modifier = Modifier.height(24.dp)) {
                if (pinError != null) {
                    Text(
                        text = pinError ?: "",
                        fontSize = 12.sp,
                        color = oxygenRed,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = "Enter default secure PIN: 1234 to process setup",
                        fontSize = 11.sp,
                        color = grayText,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Beautiful Numeric Pad grid conforming to 48dp target target guidelines (each is 72dp circle)
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val padRows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9")
                )

                for (row in padRows) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        for (key in row) {
                            PinButton(
                                text = key,
                                onClick = { viewModel.enterPinDigit(key) },
                                backgroundColor = cardSlate,
                                textColor = whiteText
                            )
                        }
                    }
                }

                // Bottom row with Fingerprint indicator, 0 and Backspace
                Row(
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Quick Fingerprint bypass
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(cardSlate.copy(alpha = 0.3f))
                            .clickable(onClickLabel = "Use fingerprint") {
                                if (biometricLockEnabled) {
                                    viewModel.triggerBiometricPrompt(true)
                                } else {
                                    viewModel.addNotification("Fingerprint block: Enable Biometrics in Privacy settings first.")
                                }
                            }
                            .testTag("action_fingerprint_touch"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Biometric Lock",
                            tint = if (biometricLockEnabled) oxygenRed else grayText.copy(alpha = 0.4f),
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    PinButton(
                        text = "0",
                        onClick = { viewModel.enterPinDigit("0") },
                        backgroundColor = cardSlate,
                        textColor = whiteText
                    )

                    // Delete last digit
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(cardSlate)
                            .clickable { viewModel.deleteLastPinDigit() }
                            .testTag("delete_pin_digit"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete digit",
                            tint = whiteText,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Security Disclaimer Notice
            Text(
                text = "PaySync securely locks connection keys. Transmissions to external processors (PhonePe Gateway) are shielded with AES-GCM and verified with RSA.",
                color = grayText,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Beautiful Simulated Android System Biometric Dialog Overlay
        if (showBiometricPrompt) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { viewModel.triggerBiometricPrompt(false) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(cardSlate)
                        .border(1.dp, grayText.copy(alpha = 0.2f), RoundedCornerShape(28.dp))
                        .padding(24.dp)
                        .testTag("biometric_dialog_overlay")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "Fingerprint verify scanner",
                            tint = oxygenRed,
                            modifier = Modifier
                                .size(64.dp)
                                .padding(8.dp)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        Text(
                            text = "Verify Fingerprint",
                            color = whiteText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        Text(
                            text = "Authenticate secure credentials for SatishSura2012@gmail.com. Place your finger on the OnePlus 9R scanner.",
                            color = grayText,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            lineHeight = 15.sp
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            androidx.compose.material3.TextButton(
                                onClick = { viewModel.triggerBiometricPrompt(false) },
                                modifier = Modifier.testTag("biometric_dismiss_btn")
                            ) {
                                Text(
                                    text = "Use PIN instead",
                                    color = grayText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            androidx.compose.material3.Button(
                                onClick = { viewModel.authenticateWithBiometrics() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = oxygenRed,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("biometric_simulate_success_btn")
                            ) {
                                Text(
                                    text = "Simulate Match",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PinButton(
    text: String,
    onClick: () -> Unit,
    backgroundColor: Color,
    textColor: Color
) {
    Box(
        modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .testTag("pin_key_$text"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}
