package com.volco.app.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.volco.app.domain.model.BatteryState
import com.volco.app.presentation.theme.BatteryCharging
import com.volco.app.presentation.theme.BatteryGreen
import com.volco.app.presentation.theme.BatteryRed
import com.volco.app.presentation.theme.BatteryYellow

@Composable
fun BatteryIndicator(
    batteryState: BatteryState,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    strokeWidth: Dp = 10.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = batteryState.level / 100f,
        animationSpec = tween(durationMillis = 800),
        label = "batteryProgress"
    )

    val batteryColor = when {
        batteryState.isCharging -> BatteryCharging
        batteryState.level > 50 -> BatteryGreen
        batteryState.level > 20 -> BatteryYellow
        else -> BatteryRed
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(size)
    ) {
        // Background arc
        Canvas(modifier = Modifier.size(size)) {
            drawArc(
                color = batteryColor.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        // Progress arc
        Canvas(modifier = Modifier.size(size)) {
            drawArc(
                color = batteryColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            )
        }

        // Center content
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (batteryState.isCharging)
                    Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryFull,
                contentDescription = "Battery",
                tint = batteryColor,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = "${batteryState.level}%",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = batteryColor
            )
        }
    }
}
