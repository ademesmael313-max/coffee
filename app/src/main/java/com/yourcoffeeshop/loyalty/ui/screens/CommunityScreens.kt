package com.yourcoffeeshop.loyalty.ui.screens

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcoffeeshop.loyalty.model.Tier
import com.yourcoffeeshop.loyalty.viewmodel.CoffeeViewModel

@Composable fun TiersScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    ScreenColumn {
        ScreenTitle("Membership tiers", "More love for every cup you share with us.")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("Your status updates automatically as you earn points.", style = MaterialTheme.typography.bodyMedium)
            listOf(Tier("Bronze", 0, "1× points", listOf("10 points per visit", "Birthday treat")), Tier("Silver", 150, "1.25× points", listOf("12 points per visit", "Free size upgrade", "Birthday treat")), Tier("Gold", 400, "1.5× points", listOf("15 points per visit", "Free size upgrade", "Monthly free drink", "Birthday treat"))).forEach { tier ->
                val active = state.tier.name == tier.name
                CoffeeCard(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(48.dp).background(when (tier.name) { "Gold" -> Color(0xFFFFE4A8); "Silver" -> Color(0xFFE4E5E3); else -> Color(0xFFEBD2B7) }, CircleShape), Alignment.Center) { Text(when (tier.name) { "Gold" -> "✦"; "Silver" -> "✧"; else -> "●" }, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary) }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(tier.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold); Text(if (tier.threshold == 0) "Starting tier" else "${tier.threshold}+ points", style = MaterialTheme.typography.bodySmall) }
                        if (active) Tag("CURRENT")
                    }
                    Spacer(Modifier.height(12.dp)); Text(tier.bonus, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                    tier.perks.forEach { perk -> Text("✓  $perk", modifier = Modifier.padding(top = 7.dp), style = MaterialTheme.typography.bodyMedium) }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable fun ReferralScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    val context = LocalContext.current
    ScreenColumn {
        ScreenTitle("Good coffee is better shared", "Invite a friend and you both get a little bonus.")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            CoffeeCard(Modifier.fillMaxWidth()) {
                Text("YOUR PERSONAL CODE", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                Text("BREW-ALEX", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(top = 5.dp, bottom = 12.dp))
                Text("Your friend gets 50 points on their first visit. You get 50 points too.", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    val send = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "Let's get coffee! Join me at Your Coffee Shop with code BREW-ALEX and we'll both earn 50 points. https://yourcoffeeshop.example/join?ref=BREW-ALEX") }
                    context.startActivity(Intent.createChooser(send, "Invite a coffee friend"))
                }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) { Text("Share your invite") }
            }
            Spacer(Modifier.height(22.dp)); Text("Your invites", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            state.referrals.forEach { friend -> CoffeeCard(Modifier.fillMaxWidth().padding(top = 10.dp)) { Row(verticalAlignment = Alignment.CenterVertically) { Box(Modifier.size(42.dp).background(MaterialTheme.colorScheme.surfaceVariant, CircleShape), Alignment.Center) { Text("☕") }; Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(friend.name, fontWeight = FontWeight.Bold); Text(friend.status, style = MaterialTheme.typography.bodySmall) }; if (friend.bonus > 0) Tag("+${friend.bonus} pts") } } }
            Spacer(Modifier.height(18.dp)); Text("Invite as many friends as you like — your bonus lands when they make their first visit.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable fun LeaderboardScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    ScreenColumn {
        ScreenTitle("Monthly coffee club", "A friendly little points challenge.")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            CoffeeCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) { Text("🏆", style = MaterialTheme.typography.headlineMedium); Column(Modifier.padding(start = 12.dp)) { Text("June prizes", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium); Text("Top 3 win a drink on us next month", style = MaterialTheme.typography.bodySmall) } }
            }
            Spacer(Modifier.height(18.dp)); Text("TOP BREWERS", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
            state.leaderboard.forEach { row ->
                val medal = when (row.rank) { 1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "${row.rank}" }
                Card(Modifier.fillMaxWidth().padding(top = 9.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = if (row.isCurrentUser) MaterialTheme.colorScheme.primary.copy(alpha = .09f) else MaterialTheme.colorScheme.surface)) {
                    Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) { Text(medal, fontWeight = FontWeight.Bold) }
                        Box(Modifier.size(42.dp).background(if (row.isCurrentUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant, CircleShape), Alignment.Center) { Text(row.initials, color = if (row.isCurrentUser) Color.White else MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(row.name, fontWeight = FontWeight.Bold); if (row.isCurrentUser) Text("That's you! Keep brewing.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary) }
                        Text("${row.points} pts", fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(Modifier.height(14.dp)); Text("Your rank · #${state.leaderboard.firstOrNull { it.isCurrentUser }?.rank ?: "—"}   ·   ${state.monthPoints} points this month", modifier = Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(18.dp))
        }
    }
}
