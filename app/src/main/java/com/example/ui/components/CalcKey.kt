package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.example.ui.theme.*

enum class CalcKeyType {
    NUMBER,
    OPERATOR,
    ACTION,
    EQUALS,
    SCIENTIFIC
}

@Composable
fun CalcKey(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: CalcKeyType = CalcKeyType.NUMBER,
    fontSize: TextUnit = 22.sp,
    testTag: String = "key_$text"
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1.0f,
        label = "keyScale"
    )

    val isDark = MaterialTheme.colorScheme.background == Slate950

    val (bgColor, contentColor, borderColor) = when (type) {
        CalcKeyType.NUMBER -> {
            if (isDark) {
                Triple(DarkKeyNumBg, Slate100, DarkBorder)
            } else {
                Triple(LightKeyNumBg, Slate900, LightBorder)
            }
        }
        CalcKeyType.OPERATOR -> {
            if (isDark) {
                Triple(DarkKeyOpBg, CyanAccent, Slate700)
            } else {
                Triple(LightKeyOpBg, CyanAccent, LightBorder)
            }
        }
        CalcKeyType.ACTION -> {
            if (isDark) {
                Triple(DarkKeyFuncBg, TerracottaAccent, Slate800)
            } else {
                Triple(LightKeyFuncBg, TerracottaAccent, LightBorder)
            }
        }
        CalcKeyType.EQUALS -> {
            if (isDark) {
                Triple(AmberAccent, Slate950, AmberAccentDark)
            } else {
                Triple(AmberAccent, Slate950, AmberAccentDark)
            }
        }
        CalcKeyType.SCIENTIFIC -> {
            if (isDark) {
                Triple(Slate900, Slate200, Slate800)
            } else {
                Triple(Slate100, Slate700, Slate200)
            }
        }
    }

    Surface(
        modifier = modifier
            .scale(scale)
            .testTag(testTag)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(18.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                color = contentColor,
                fontSize = fontSize,
                fontWeight = if (type == CalcKeyType.EQUALS || type == CalcKeyType.NUMBER) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(2.dp)
            )
        }
    }
}
