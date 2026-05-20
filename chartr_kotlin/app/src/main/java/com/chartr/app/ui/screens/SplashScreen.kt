package com.chartr.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.chartr.app.ui.theme.Green
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: (Boolean) -> Unit, isLoggedIn: Boolean?) {
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "scale"
    )

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn != null) {
            delay(2000)
            onFinished(isLoggedIn)
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Green),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier
                    .scale(scale)
                    .size(90.dp)
                    .background(Color.White, RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DirectionsBus, contentDescription = null,
                    tint = Green, modifier = Modifier.size(54.dp))
            }
            Text("chartr", fontWeight = FontWeight.Black, fontSize = 44.sp,
                color = Color.White, letterSpacing = (-1).sp)
            Text("Bus Ticketing", fontWeight = FontWeight.Normal, fontSize = 16.sp,
                color = Color.White.copy(alpha = 0.85f), letterSpacing = 2.sp)
        }
    }
}
