package com.yourcoffeeshop.loyalty.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yourcoffeeshop.loyalty.viewmodel.CoffeeViewModel

@Composable fun OffersScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    var ownerPreview by remember { mutableStateOf(false) }
    var previewAudience by remember { mutableStateOf("Everyone") }
    ScreenColumn {
        ScreenTitle("Notes from the shop", "Fresh offers, little surprises and good news.")
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            CoffeeCard(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text("Owner campaign preview", fontWeight = FontWeight.Bold); Text("Switch audience to preview messages", style = MaterialTheme.typography.bodySmall) }; Switch(checked = ownerPreview, onCheckedChange = { ownerPreview = it }) }
                if (ownerPreview) { Spacer(Modifier.height(14.dp)); SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("Everyone", "Not in for 30 days").forEachIndexed { index, value -> SegmentedButton(selected = previewAudience == value, onClick = { previewAudience = value }, shape = SegmentedButtonDefaults.itemShape(index, 2)) { Text(value, maxLines = 1, style = MaterialTheme.typography.labelSmall) } }
                } }
            }
            Spacer(Modifier.height(16.dp))
            state.promos.forEach { promo ->
                CoffeeCard(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Text(promo.emoji, style = MaterialTheme.typography.headlineMedium)
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(promo.tag, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold); Tag(if (ownerPreview) previewAudience.uppercase() else promo.audience) }
                            Text(promo.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                            Text(promo.message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 5.dp))
                        }
                    }
                    if (promo.tag == "JUST FOR YOU") Text("Valid through Sunday · show this message at checkout", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 12.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable fun MenuRewardsScreen(vm: CoffeeViewModel) {
    val state = vm.state.collectAsStateWithLifecycle().value
    var category by remember { mutableStateOf("All") }
    var feedback by remember { mutableStateOf<String?>(null) }
    val snack = remember { SnackbarHostState() }
    LaunchedEffect(feedback) { feedback?.let { snack.showSnackbar(it); feedback = null } }
    val items = vm.menu.filter { category == "All" || it.category == category }
    ScreenColumn {
        ScreenTitle("Menu & rewards", "Your everyday favorites, made with care.")
        Column(Modifier.fillMaxSize()) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("All", "Coffee", "Bakery").forEach { filter -> FilterChip(selected = category == filter, onClick = { category = filter }, label = { Text(filter) }) } }
            SnackbarHost(hostState = snack, modifier = Modifier.heightIn(max = 64.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                items.forEach { item ->
                    CoffeeCard(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(item.emoji, style = MaterialTheme.typography.displaySmall)
                            Column(Modifier.weight(1f).padding(start = 12.dp)) { Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold); Text(item.description, style = MaterialTheme.typography.bodySmall); Text(item.price, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(top = 5.dp)) }
                        }
                        HorizontalDivider(Modifier.padding(vertical = 12.dp))
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) { Text("Redeem for ${item.redeemPoints} pts", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold); Button(enabled = state.points >= item.redeemPoints, onClick = { feedback = if (vm.redeem(item)) "${item.name} redeemed — enjoy!" else "Not quite enough points yet." }, shape = RoundedCornerShape(12.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)) { Text("Redeem") } }
                    }
                }
            }
            Spacer(Modifier.height(6.dp)); Text("Balance: ${state.points} points", modifier = Modifier.align(Alignment.CenterHorizontally), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
        }
    }
}
