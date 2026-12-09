package com.yourcoffeeshop.loyalty.ui.screens

import android.graphics.Paint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcoffeeshop.loyalty.model.Prize
import com.yourcoffeeshop.loyalty.viewmodel.CoffeeViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val wheelLabels = listOf("10 points", "25 points", "50 points", "100 points", "Free pastry", "Free espresso shot")
private val wheelColors = listOf(Color(0xFFB77551), Color(0xFFE6C89F), Color(0xFF789078), Color(0xFF5B3828), Color(0xFFD99D69), Color(0xFF9A6C50))

@Composable fun SpinWheelScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    val prize = vm.lastPrize.collectAsStateWithLifecycle().value
    var showWin by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableStateOf("") }
    LaunchedEffect(state.spinAvailable, state.nextSpinAt) {
        while (!state.spinAvailable) {
            val millis = (state.nextSpinAt - System.currentTimeMillis()).coerceAtLeast(0L)
            val hours = millis / 3_600_000L
            val minutes = (millis % 3_600_000L) / 60_000L
            timeRemaining = "Next spin in ${hours}h ${minutes}m"
            delay(60_000L)
        }
    }
    val rotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    ScreenColumn {
        ScreenTitle("Daily spin", "One little spin. A little coffee-shop magic.")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(6.dp))
            Box(contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(312.dp).graphicsLayer { rotationZ = rotation.value }) {
                    val arc = 360f / wheelLabels.size
                    wheelLabels.indices.forEach { i ->
                        drawArc(wheelColors[i], startAngle = -90f + i * arc, sweepAngle = arc, useCenter = true)
                        drawArc(Color.White.copy(alpha = .75f), startAngle = -90f + i * arc, sweepAngle = arc, useCenter = true, style = Stroke(width = 2.dp.toPx()))
                        val mid = Math.toRadians((-90.0 + i * arc + arc / 2))
                        val x = center.x + cos(mid).toFloat() * size.minDimension * .31f
                        val y = center.y + sin(mid).toFloat() * size.minDimension * .31f
                        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE; textSize = 12.dp.toPx(); typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD); textAlign = Paint.Align.CENTER }
                        drawContext.canvas.nativeCanvas.drawText(wheelLabels[i], x, y + 4.dp.toPx(), paint)
                    }
                    drawCircle(Color(0xFFFFF9F1), radius = size.minDimension * .13f, center = center)
                    drawCircle(Color(0xFF5B3828), radius = size.minDimension * .105f, center = center)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("YOUR", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold); Text("LUCK", color = Color.White, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                Text("▼", color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopCenter).offset(y = (-8).dp))
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceEvenly) { wheelLabels.forEachIndexed { i, _ -> Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("●", color = wheelColors[i]); Text(listOf("10", "25", "50", "100", "Treat", "Shot")[i], style = MaterialTheme.typography.labelSmall) } } }
            Text("Spin for a chance at points, a free pastry or an espresso shot.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .7f))
            Spacer(Modifier.height(20.dp))
            Button(enabled = state.spinAvailable, onClick = {
                if (!state.spinAvailable) return@Button
                scope.launch {
                    val earned = vm.spin()
                    if (earned != null) {
                        val index = wheelLabels.indexOf(earned.label).coerceAtLeast(0)
                        val target = (330f - index * 60f + 360f) % 360f
                        val current = rotation.value % 360f
                        val offset = (target - current + 360f) % 360f
                        rotation.animateTo(rotation.value + 1440f + offset, tween(3600))
                        showWin = true
                    }
                }
            }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text(if (state.spinAvailable) "SPIN THE WHEEL" else "COME BACK TOMORROW") }
            if (!state.spinAvailable) Text(timeRemaining.ifBlank { "Your next spin is coming soon." }, modifier = Modifier.padding(top = 10.dp), style = MaterialTheme.typography.bodySmall)
        }
    }
    if (showWin && prize != null) AlertDialog(onDismissRequest = { showWin = false }, icon = { Text(prize.emoji, style = MaterialTheme.typography.displaySmall) }, title = { Text("You won ${prize.label}!") }, text = { Text(if (prize.points > 0) "${prize.points} points have been added to your balance. Come back tomorrow for another spin." else "A lovely little treat is yours. Show this screen at the counter!") }, confirmButton = { TextButton(onClick = { showWin = false }) { Text("Lovely!") } })
}

@Composable fun ScratchCardScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    var erased by remember { mutableFloatStateOf(0f) }
    ScreenColumn {
        ScreenTitle("Scratch & win", "A surprise treat, hidden just for you.")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(22.dp))
            Box(Modifier.fillMaxWidth().height(280.dp), contentAlignment = Alignment.Center) {
                androidx.compose.material3.Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFE7C7)), modifier = Modifier.fillMaxWidth().height(260.dp)) {
                    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        if (state.scratchRevealed) {
                            Text(state.activePrize?.emoji ?: "✨", style = MaterialTheme.typography.displayMedium)
                            Text(state.activePrize?.label ?: "A surprise!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color(0xFF5B3828))
                            Text(if (state.scratchClaimed) "Reward added to your account" else "Your surprise is ready to claim", color = Color(0xFF5B3828))
                        } else {
                            Text("A little surprise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF5B3828))
                            Text("Scratch below to reveal your prize", color = Color(0xFF5B3828))
                        }
                    }
                }
                if (!state.scratchRevealed && state.scratchAvailable) {
                    Canvas(Modifier.fillMaxWidth().height(260.dp).pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume(); erased += (kotlin.math.abs(drag.x) + kotlin.math.abs(drag.y)) / (size.width * 2f)
                            if (erased > .24f) vm.revealScratch()
                        }
                    }) {
                        drawRoundRect(brush = androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF9A745A), Color(0xFFC5A586))), cornerRadius = androidx.compose.ui.geometry.CornerRadius(28.dp.toPx()))
                        drawCircle(Color.White.copy(alpha = .17f), size.minDimension * .22f, center)
                    }
                    Text("SCRATCH HERE", color = Color.White, fontWeight = FontWeight.Bold)
                }
                if (!state.scratchAvailable && !state.scratchRevealed) Text("Your next card arrives tomorrow", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(18.dp))
            Text(if (state.scratchRevealed) "Nice one!" else "Use your finger to rub away the card.", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            if (state.scratchRevealed && !state.scratchClaimed) Button(onClick = { vm.claimScratch() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("Claim my reward") }
            else if (state.scratchClaimed) AssistChip(onClick = {}, label = { Text("Reward claimed ✓") })
            else Text("One scratch card refreshes each day.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .6f))
        }
    }
}
