package com.floraflow.app.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.floraflow.app.data.model.AgronomicDiagnostic
import com.floraflow.app.data.model.DiagnosticSeverity
import com.floraflow.app.theme.AmberWarning
import com.floraflow.app.theme.BorderSubtle
import com.floraflow.app.theme.CoralDanger
import com.floraflow.app.theme.EmeraldLight
import com.floraflow.app.theme.EmeraldPrimary
import com.floraflow.app.theme.SurfaceCard
import com.floraflow.app.theme.SurfaceElevated
import com.floraflow.app.theme.TextMuted
import com.floraflow.app.theme.TextPrimary
import com.floraflow.app.theme.TextSecondary
import com.floraflow.app.theme.WaterBlue

@Composable
fun SoilMetricCard(
    title: String,
    valueString: String,
    unit: String,
    targetRangeString: String,
    currentValue: Float?,
    minValue: Float,
    maxValue: Float,
    statusText: String,
    isOptimal: Boolean,
    isOnline: Boolean = true,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val progress = if (isOnline && currentValue != null) {
        ((currentValue - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
    } else {
        0f
    }

    val cardBorderColor = when {
        !isOnline -> BorderSubtle
        isOptimal -> BorderSubtle
        else -> AmberWarning.copy(alpha = 0.6f)
    }

    val badgeBg = when {
        !isOnline -> SurfaceElevated
        isOptimal -> EmeraldPrimary.copy(alpha = 0.15f)
        else -> AmberWarning.copy(alpha = 0.15f)
    }

    val badgeColor = when {
        !isOnline -> TextMuted
        isOptimal -> EmeraldLight
        else -> AmberWarning
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .background(SurfaceCard)
            .border(1.dp, cardBorderColor, RoundedCornerShape(18.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary,
                letterSpacing = 0.5.sp,
                maxLines = 1
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(badgeBg)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = statusText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    maxLines = 1
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = valueString,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isOnline) TextPrimary else TextMuted,
                fontFamily = FontFamily.Monospace
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = unit,
                fontSize = 13.sp,
                color = TextMuted,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (isOnline && currentValue != null) {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = accentColor,
                trackColor = SurfaceElevated
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(SurfaceElevated.copy(alpha = 0.5f))
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Target Range: $targetRangeString",
            fontSize = 11.sp,
            color = TextMuted,
            maxLines = 1
        )
    }
}

@Composable
fun ValveStatusChip(
    name: String,
    isOpen: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier
) {
    val alphaAnim = if (isOpen) {
        val infiniteTransition = rememberInfiniteTransition(label = "pulse")
        val alpha by infiniteTransition.animateFloat(
            initialValue = 0.4f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(400),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
        alpha
    } else {
        0.5f
    }

    val bgColor by animateColorAsState(
        targetValue = if (isOpen) activeColor.copy(alpha = 0.2f) else SurfaceElevated,
        label = "bg"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(
                1.dp,
                if (isOpen) activeColor.copy(alpha = alphaAnim) else BorderSubtle,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (isOpen) activeColor else TextMuted)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = name,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = if (isOpen) TextPrimary else TextSecondary,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = if (isOpen) "OPEN" else "OFF",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isOpen) activeColor else TextMuted,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}

@Composable
fun PurgeIndicator(
    isPurging: Boolean,
    modifier: Modifier = Modifier
) {
    val glowAnim = if (isPurging) {
        val infiniteTransition = rememberInfiniteTransition(label = "purgePulse")
        val glow by infiniteTransition.animateFloat(
            initialValue = 0.5f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(200),
                repeatMode = RepeatMode.Reverse
            ),
            label = "purgeGlow"
        )
        glow
    } else {
        0.5f
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (isPurging) WaterBlue.copy(alpha = 0.25f) else SurfaceElevated)
            .border(
                1.dp,
                if (isPurging) WaterBlue.copy(alpha = glowAnim) else BorderSubtle,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(if (isPurging) WaterBlue else TextMuted)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = "200ms Pulse Purge: ",
            fontSize = 12.sp,
            color = TextSecondary
        )
        Text(
            text = if (isPurging) "FLUSHING" else "IDLE (CLEAN)",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isPurging) WaterBlue else EmeraldLight,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun DiagnosticAlertCard(
    diagnostic: AgronomicDiagnostic,
    modifier: Modifier = Modifier
) {
    val (borderColor, iconColor) = when (diagnostic.severity) {
        DiagnosticSeverity.CRITICAL -> CoralDanger to CoralDanger
        DiagnosticSeverity.WARNING -> AmberWarning to AmberWarning
        DiagnosticSeverity.INFO -> EmeraldPrimary to EmeraldPrimary
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(1.dp, borderColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (diagnostic.severity == DiagnosticSeverity.INFO) Icons.Default.CheckCircle else Icons.Default.Warning,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = diagnostic.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = diagnostic.message,
                fontSize = 12.sp,
                color = TextSecondary,
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Recommendation: ${diagnostic.actionRecommendation}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = iconColor
            )
        }
    }
}
