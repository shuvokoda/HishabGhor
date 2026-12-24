package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.PreferencesRepository
import com.example.ui.strings.AppStrings
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

enum class PinDialogMode {
    VERIFY_DELETE,
    SET_NEW,
    CHANGE_PIN,
    REMOVE_PIN
}

@Composable
fun DeletePinDialog(
    mode: PinDialogMode,
    savedPinHash: String,
    strings: AppStrings,
    useBanglaDigits: Boolean,
    customSubtitle: String? = null,
    onDismiss: () -> Unit,
    onVerified: () -> Unit = {},
    onSaveNewPin: (String) -> Unit = {},
    onRemovePin: () -> Unit = {}
) {
    val colors = HishabTheme.colors
    val scope = rememberCoroutineScope()
    val shakeOffset = remember { Animatable(0f) }

    // Step state for multi-step setup/change
    var step by remember {
        mutableStateOf(
            when (mode) {
                PinDialogMode.VERIFY_DELETE -> "verify"
                PinDialogMode.REMOVE_PIN -> "verify_old_remove"
                PinDialogMode.CHANGE_PIN -> "verify_old_change"
                PinDialogMode.SET_NEW -> "new"
            }
        )
    }
    var firstNewPin by remember { mutableStateOf("") }
    var currentInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun triggerShake(message: String) {
        errorMsg = message
        scope.launch {
            shakeOffset.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 360
                    (-18f) at 50
                    18f at 110
                    (-14f) at 170
                    14f at 230
                    (-6f) at 290
                    0f at 360
                }
            )
            delay(180)
            currentInput = ""
        }
    }

    fun handleCompletePin(pin: String) {
        when (step) {
            "verify" -> {
                if (PreferencesRepository.matchesPin(pin, savedPinHash)) {
                    onVerified()
                    onDismiss()
                } else {
                    triggerShake(strings.pinWrongError)
                }
            }
            "verify_old_remove" -> {
                if (PreferencesRepository.matchesPin(pin, savedPinHash)) {
                    onRemovePin()
                    onDismiss()
                } else {
                    triggerShake(strings.pinWrongError)
                }
            }
            "verify_old_change" -> {
                if (PreferencesRepository.matchesPin(pin, savedPinHash)) {
                    errorMsg = null
                    currentInput = ""
                    step = "new"
                } else {
                    triggerShake(strings.pinWrongError)
                }
            }
            "new" -> {
                firstNewPin = pin
                errorMsg = null
                currentInput = ""
                step = "confirm"
            }
            "confirm" -> {
                if (pin == firstNewPin) {
                    onSaveNewPin(pin)
                    onDismiss()
                } else {
                    firstNewPin = ""
                    step = "new"
                    triggerShake(strings.pinMismatchError)
                }
            }
        }
    }

    LaunchedEffect(currentInput) {
        if (currentInput.length == 4) {
            delay(110)
            handleCompletePin(currentInput)
        }
    }

    val title = when (step) {
        "verify" -> strings.enterPinTitle
        "verify_old_remove", "verify_old_change" -> strings.enterOldPinTitle
        "new" -> strings.enterNewPinTitle
        "confirm" -> strings.confirmNewPinTitle
        else -> strings.enterPinTitle
    }
    val subtitle = when (step) {
        "verify" -> customSubtitle ?: strings.pinVerifySubtitle
        "verify_old_remove" -> strings.removeDeletePinBtn
        "verify_old_change" -> strings.changeDeletePinBtn
        "new" -> strings.deletePinOffSub
        "confirm" -> strings.confirmNewPinTitle
        else -> ""
    }

    val isDanger = step == "verify" || step == "verify_old_remove"
    val accentStart = if (isDanger) colors.debit else colors.heroEnd
    val accentEnd = if (isDanger) Color(0xFFBE123C) else colors.heroStart

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassCard(
            shape = RoundedCornerShape(30.dp),
            alphaTop = 0.96f,
            alphaBottom = 0.90f,
            elevation = 16.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 22.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.size(48.dp))
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(accentStart, accentEnd))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isDanger) Icons.Rounded.Lock else Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("pin_dialog_close")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.cancelButton,
                            tint = colors.inkMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = colors.inkPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(color = colors.inkSecondary),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                // 4 glossy PIN dots with shake feedback
                Row(
                    modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) },
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        val filled = index < currentInput.length
                        val dotColor = when {
                            errorMsg != null -> colors.debit
                            filled -> accentStart
                            else -> colors.subtleSurface
                        }
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                                .border(
                                    width = 1.5.dp,
                                    color = if (filled) dotColor else colors.cardBorder,
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.height(22.dp), contentAlignment = Alignment.Center) {
                    errorMsg?.let { msg ->
                        Text(
                            text = msg,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = colors.debit,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sleek glass numeric keypad
                val rows = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "BK")
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            row.forEach { key ->
                                val interaction = remember { MutableInteractionSource() }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .calmPressScale(interaction, 0.92f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(
                                            if (key == "C" || key == "BK") colors.subtleSurface.copy(alpha = 0.8f)
                                            else colors.canvas.copy(alpha = 0.9f)
                                        )
                                        .border(1.dp, colors.cardBorder.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                                        .clickable(
                                            interactionSource = interaction,
                                            indication = androidx.compose.material3.ripple(color = accentStart.copy(alpha = 0.2f))
                                        ) {
                                            errorMsg = null
                                            when (key) {
                                                "C" -> currentInput = ""
                                                "BK" -> if (currentInput.isNotEmpty()) currentInput = currentInput.dropLast(1)
                                                else -> if (currentInput.length < 4) currentInput += key
                                            }
                                        }
                                        .testTag("pin_key_$key"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    when (key) {
                                        "BK" -> Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Backspace",
                                            tint = colors.inkSecondary,
                                            modifier = Modifier.size(21.dp)
                                        )
                                        "C" -> Text(
                                            text = strings.clearKey,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                color = colors.debit,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                        else -> Text(
                                            text = key.toLocalizedDigits(useBanglaDigits),
                                            style = NumberTextStyle.copy(
                                                fontSize = 21.sp,
                                                color = colors.inkPrimary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
