package com.example.coffeebliss.ui.member

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CardMembership
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coffeebliss.data.local.entity.CafeOrder
import com.example.coffeebliss.data.local.entity.Member
import com.example.coffeebliss.data.local.entity.MemberTransaction
import com.example.coffeebliss.data.model.MenuCategory
import com.example.coffeebliss.data.model.Reward
import com.example.coffeebliss.ui.components.EmptyState
import com.example.coffeebliss.ui.components.MembershipCard
import com.example.coffeebliss.ui.components.QrDialog
import com.example.coffeebliss.ui.components.SectionHeader
import com.example.coffeebliss.ui.components.TierProgressCard
import com.example.coffeebliss.util.toRupiah
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class MemberTab(val label: String, val icon: ImageVector) {
    CARD("Card", Icons.Filled.CardMembership),
    MENU("Menu", Icons.Filled.LocalCafe),
    HISTORY("History", Icons.AutoMirrored.Filled.ReceiptLong),
    REWARDS("Rewards", Icons.Filled.Redeem)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberHomeScreen(
    viewModel: MemberViewModel,
    orderViewModel: OrderViewModel,
    onLogout: () -> Unit
) {
    val member by viewModel.member.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val pendingOrders by viewModel.pendingOrders.collectAsStateWithLifecycle()
    val memberMessage by viewModel.message.collectAsStateWithLifecycle()
    val orderMessage by orderViewModel.message.collectAsStateWithLifecycle()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showQr by remember { mutableStateOf(false) }

    LaunchedEffect(memberMessage) {
        memberMessage?.let { snackbarHostState.showSnackbar(it); viewModel.consumeMessage() }
    }
    LaunchedEffect(orderMessage) {
        orderMessage?.let { snackbarHostState.showSnackbar(it); orderViewModel.consumeMessage() }
    }

    val current = member
    if (current != null && showQr) {
        QrDialog(
            memberNumber = current.memberNumber,
            memberName = current.name,
            onDismiss = { showQr = false }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tea & Trail") },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Filled.Logout, contentDescription = "Log out")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                MemberTab.entries.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            if (current == null) {
                EmptyState("Loading your membership...")
            } else {
                when (MemberTab.entries[selectedTab]) {
                    MemberTab.CARD -> CardTab(current, pendingOrders) { showQr = true }
                    MemberTab.MENU -> MenuTab(orderViewModel)
                    MemberTab.HISTORY -> HistoryTab(transactions)
                    MemberTab.REWARDS -> RewardsTab(current, viewModel::redeem, viewModel::useVoucher)
                }
            }
        }
    }
}

@Composable
private fun CardTab(member: Member, pendingOrders: List<CafeOrder>, onQrClick: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)
    ) {
        MembershipCard(member, onQrClick = onQrClick)
        Spacer(Modifier.height(16.dp))
        if (pendingOrders.isNotEmpty()) {
            OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("Pending order", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    pendingOrders.forEach { order ->
                        Text(order.itemSummary, style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Subtotal ${order.totalAmount.toRupiah()} · show your QR at the counter",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
        TierProgressCard(member)
    }
}

@Composable
private fun MenuTab(orderViewModel: OrderViewModel) {
    val cart by orderViewModel.cart.collectAsStateWithLifecycle()
    val subtotal = cart.entries.sumOf { (id, qty) ->
        (orderViewModel.menu.firstOrNull { it.id == id }?.price ?: 0.0) * qty
    }
    val itemCount = cart.values.sum()

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MenuCategory.entries.forEach { category ->
                item(key = "header_${category.name}") {
                    SectionHeader(category.displayName, Modifier.padding(top = 6.dp, bottom = 2.dp))
                }
                items(orderViewModel.menu.filter { it.category == category }, key = { it.id }) { item ->
                    val qty = cart[item.id] ?: 0
                    OutlinedCard(shape = RoundedCornerShape(14.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    item.price.toRupiah(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (qty > 0) {
                                FilledIconButton(
                                    onClick = { orderViewModel.remove(item) },
                                    modifier = Modifier.size(32.dp)
                                ) { Icon(Icons.Filled.Remove, contentDescription = "Remove") }
                                Text(
                                    "$qty",
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            FilledIconButton(
                                onClick = { orderViewModel.add(item) },
                                modifier = Modifier.size(32.dp)
                            ) { Icon(Icons.Filled.Add, contentDescription = "Add") }
                        }
                    }
                }
            }
        }

        if (itemCount > 0) {
            Column(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$itemCount item(s)", style = MaterialTheme.typography.bodyMedium)
                    Text(subtotal.toRupiah(), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { orderViewModel.placeOrder() },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) { Text("Place order", fontWeight = FontWeight.SemiBold) }
                Text(
                    "Tier discount is applied by the cashier at checkout.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun HistoryTab(transactions: List<MemberTransaction>) {
    if (transactions.isEmpty()) {
        EmptyState("No purchases yet. Your transactions will appear here.")
        return
    }
    val df = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(transactions) { tx ->
            OutlinedCard(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.fillMaxWidth().padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(tx.finalAmount.toRupiah(), fontWeight = FontWeight.SemiBold)
                        Text(
                            "+${tx.pointEarned} pts",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        df.format(Date(tx.date)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val detail = buildString {
                        if (tx.note.isNotBlank()) append(tx.note) else append("Walk-in")
                        if (tx.discountRate > 0) append(" · ${(tx.discountRate * 100).toInt()}% off (was ${tx.grossAmount.toRupiah()})")
                    }
                    Text(
                        detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RewardsTab(member: Member, onRedeem: (Reward) -> Unit, onUseVoucher: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedCard(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Free-item vouchers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Earned from lifetime points (one per 100 pts past 300). Use for ANY item on the menu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Available: ${member.vouchersAvailable}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedButton(onClick = onUseVoucher, enabled = member.vouchersAvailable > 0) {
                        Text("Use a free item")
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        SectionHeader("Redeem with points  ·  Balance: ${member.pointsBalance} pts")
        Spacer(Modifier.height(12.dp))

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(Reward.entries) { reward ->
                val affordable = member.pointsBalance >= reward.cost
                OutlinedCard(shape = RoundedCornerShape(16.dp)) {
                    Column(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.Redeem, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(reward.displayName, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Badge { Text("${reward.cost} pts") }
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onRedeem(reward) },
                            enabled = affordable,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(if (affordable) "Redeem" else "Locked") }
                    }
                }
            }
        }
    }
}
