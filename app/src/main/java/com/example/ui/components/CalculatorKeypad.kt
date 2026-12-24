package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.strings.toLocalizedDigits
import com.example.ui.theme.HishabTheme
import com.example.ui.theme.NumberTextStyle

@Composable
fun CalculatorAmountKeypad(
    amountText: String,
    accentColor: Color,
    useBanglaDigits: Boolean,
    clearLabel: String,
    onDigit: (String) -> Unit,
    onAddPreset: (Int) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = HishabTheme.colors
    val presets = listOf(100, 500, 1000, 5000)

    Column(modifier = modifier.fillMaxWidth()) {
        // Quick amount chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { preset ->
                Surface(
                    onClick = { onAddPreset(preset) },
                    shape = RoundedCornerShape(12.dp),
                    color = accentColor.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("preset_$preset")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+${preset.toString().toLocalizedDigits(useBanglaDigits)}",
                            style = NumberTextStyle.copy(
                                fontSize = 13.sp,
                                color = accentColor
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Keypad 4x3 grid
        val rows = listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9"),
            listOf("C", "0", "BK")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { key ->
                        val interaction = remember { MutableInteractionSource() }
                        val isSpecial = key == "C" || key == "BK"
                        val keyBg = if (isSpecial) colors.subtleSurface else colors.canvas
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .calmPressScale(interaction, 0.94f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(keyBg)
                                .clickable(
                                    interactionSource = interaction,
                                    indication = androidx.compose.material3.ripple(
                                        color = accentColor.copy(alpha = 0.15f)
                                    )
                                ) {
                                    when (key) {
                                        "C" -> onClear()
                                        "BK" -> onBackspace()
                                        else -> {
                                            if (amountText.length < 9) onDigit(key)
                                        }
                                    }
                                }
                                .testTag("keypad_$key"),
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
                                    text = clearLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = colors.debit,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                else -> Text(
                                    text = key.toLocalizedDigits(useBanglaDigits),
                                    style = NumberTextStyle.copy(
                                        fontSize = 20.sp,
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
