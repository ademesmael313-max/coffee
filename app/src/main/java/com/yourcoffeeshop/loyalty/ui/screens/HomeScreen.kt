package com.yourcoffeeshop.loyalty.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.PersonAddAlt1
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcoffeeshop.loyalty.viewmodel.CoffeeViewModel

@Composable fun HomeScreen(vm: CoffeeViewModel, go: (String) -> Unit) {
    val state = vm.state.collectAsStateWithLifecycle().value
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 20.dp, bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Column { Text("YOUR COFFEE SHOP", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold); Text("Good morning, Alex ☀️", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
            Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)), Alignment.Center) { Text("A", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
        }
        Spacer(Modifier.height(18.dp))
        Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.Transparent), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.background(Brush.linearGradient(listOf(Color(0xFF5B3828), Color(0xFF876147)))).padding(22.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    Column { Text("YOUR BALANCE", color = Color.White.copy(alpha = .76f), style = MaterialTheme.typography.labelMedium); Row(verticalAlignment = Alignment.Bottom) { Text("${state.points}", color = Color.White, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold); Text(" pts", color = Color.White.copy(alpha = .85f), modifier = Modifier.padding(bottom = 6.dp)) } }
                    Tag(state.tier.name.uppercase(), color = Color(0xFFFFDDAA))
                }
                Spacer(Modifier.height(18.dp))
                if (state.nextTier != null) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("${state.pointsToNext} pts to ${state.nextTier.name}", color = Color.White, style = MaterialTheme.typography.bodySmall); Text("${(state.progress * 100).toInt()}%", color = Color.White.copy(alpha = .85f), style = MaterialTheme.typography.bodySmall) }
                    Spacer(Modifier.height(8.dp)); LinearProgressIndicator(progress = { state.progress }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Color(0xFFEBC69E), trackColor = Color.White.copy(alpha = .25f))
                } else Text("You’ve reached our highest tier — enjoy the perks!", color = Color.White)
                Spacer(Modifier.height(8.dp)); Text("${state.tier.bonus} · ${state.tier.name} member", color = Color.White.copy(alpha = .8f), style = MaterialTheme.typography.labelMedium)
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("A little fun, a lot of coffee", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); TextButton(onClick = { go("spin") }) { Text("See all") } }
        val actions = listOf(Triple("Daily spin", "spin", "🎡"), Triple("Scratch & win", "scratch", "✨"), Triple("Invite friends", "referral", "💌"), Triple("Leaderboard", "leaderboard", "🏆"), Triple("Offers & notes", "offers", "📣"))
        actions.chunked(2).forEach { row -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            row.forEach { (label, route, emoji) -> Card(Modifier.weight(1f).padding(bottom = 10.dp).clickable { go(route) }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Text(emoji, style = MaterialTheme.typography.headlineSmall); Spacer(Modifier.width(10.dp)); Text(label, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold) } } }
            if (row.size == 1) Spacer(Modifier.weight(1f))
        } }
        Spacer(Modifier.height(8.dp))
        CoffeeCard {
            Row(verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Earn points on visits", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text("Scan your member pass at the counter", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .65f)) }; Text("▦", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary) }
            Spacer(Modifier.height(12.dp)); Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) { Column { Text("MEMBER PASS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary); Text("YC · 2048  7731", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold) }; Text("▦ ▦ ▦\n▦ ▢ ▦", lineHeight = MaterialTheme.typography.bodySmall.lineHeight) }
            Spacer(Modifier.height(14.dp)); Button(onClick = { vm.logVisit() }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Savings, null); Spacer(Modifier.width(8.dp)); Text("Log coffee visit  +${if (state.tier.name == "Gold") 15 else if (state.tier.name == "Silver") 12 else 10} pts") }
        }
        Spacer(Modifier.height(14.dp))
        CoffeeCard(Modifier.fillMaxWidth().clickable { go("menu") }) { Row(verticalAlignment = Alignment.CenterVertically) { Text("☕", style = MaterialTheme.typography.headlineMedium); Spacer(Modifier.width(12.dp)); Column(Modifier.weight(1f)) { Text("Your next treat is closer", fontWeight = FontWeight.Bold); Text("Browse the menu and redeem your points", style = MaterialTheme.typography.bodySmall) }; Text("›", style = MaterialTheme.typography.headlineMedium) } }
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("Recent activity", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text("POINTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary) }
        CoffeeCard(Modifier.fillMaxWidth().padding(top = 10.dp)) {
            state.entries.take(3).forEachIndexed { index, entry ->
                Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(13.dp)), Alignment.Center) { Text(if (entry.points < 0) "🎁" else "☕") }
                    Column(Modifier.weight(1f).padding(start = 11.dp)) { Text(entry.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold); Text(entry.detail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = .6f)) }
                    Text(if (entry.points > 0) "+${entry.points}" else "${entry.points}", fontWeight = FontWeight.Bold, color = if (entry.points > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface)
                }
                if (index < state.entries.take(3).lastIndex) HorizontalDivider(Modifier.padding(start = 49.dp))
            }
        }
    }
}
