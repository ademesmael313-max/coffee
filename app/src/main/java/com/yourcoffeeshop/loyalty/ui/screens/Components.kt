package com.yourcoffeeshop.loyalty.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Coffee
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable fun CoffeeBottomBar(current: String, onNavigate: (String) -> Unit) {
    val items = listOf(Triple("home", "Home", Icons.Default.Home), Triple("menu", "Rewards", Icons.Default.CardGiftcard), Triple("offers", "Offers", Icons.Default.LocalOffer), Triple("tiers", "Tiers", Icons.Default.Coffee))
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        items.forEach { (route, label, icon) -> NavigationBarItem(selected = current == route, onClick = { onNavigate(route) }, icon = { Icon(icon, contentDescription = label) }, label = { Text(label) }, alwaysShowLabel = false)
        }
    }
}

@Composable fun ScreenTitle(title: String, subtitle: String? = null) {
    Column(Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground.copy(alpha = .65f), modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable fun CoffeeCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier, shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

@Composable fun Tag(text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.secondary) {
    Box(modifier.background(color.copy(alpha = .13f), CircleShape).padding(horizontal = 10.dp, vertical = 5.dp)) { Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
}

@Composable fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(horizontal = 20.dp).padding(top = 22.dp), content = content)
}
