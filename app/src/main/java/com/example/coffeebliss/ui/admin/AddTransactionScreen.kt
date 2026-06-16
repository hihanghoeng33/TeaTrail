package com.example.coffeebliss.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.coffeebliss.ui.components.AppTextField
import com.example.coffeebliss.util.toRupiah

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    viewModel: AdminViewModel,
    memberId: Long,
    onBack: () -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("") }

    val member by viewModel.observeMember(memberId).collectAsStateWithLifecycle(initialValue = null)
    val pendingOrders by viewModel.observePendingOrders(memberId).collectAsStateWithLifecycle(initialValue = emptyList())
    val purchase by viewModel.lastPurchase.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record purchase") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.consumePurchase(); onBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            member?.let { m ->
                Text(m.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(
                    "${m.memberNumber} · ${m.tier.displayName} · ${m.tier.discountPercent}% off",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(20.dp))
            }

            if (pendingOrders.isNotEmpty()) {
                Text("Pending orders", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(8.dp))
                pendingOrders.forEach { order ->
                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(order.itemSummary, fontWeight = FontWeight.Medium)
                            Spacer(Modifier.height(4.dp))
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                            ) {
                                Text("Subtotal ${order.totalAmount.toRupiah()}")
                                Button(onClick = { viewModel.ringUpOrder(order.id) }) { Text("Ring up") }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("or enter an amount manually", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(8.dp))
            } else {
                Text(
                    "The tier discount is applied automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
            }

            AppTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                label = "Amount (Rupiah)",
                keyboardType = KeyboardType.Number
            )

            if (message != null) {
                Spacer(Modifier.height(8.dp))
                Text(message!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    viewModel.consumeMessage()
                    viewModel.recordPurchase(memberId, amountText.toDoubleOrNull() ?: 0.0)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Record purchase", fontWeight = FontWeight.SemiBold) }

            val result = purchase
            if (result != null) {
                Spacer(Modifier.height(24.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Purchase recorded", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.height(12.dp))
                        SummaryRow("Tier", result.tierAtPurchase.displayName)
                        SummaryRow("Discount", "${(result.discountRate * 100).toInt()}%")
                        SummaryRow("Gross", result.grossAmount.toRupiah())
                        SummaryRow("Paid", result.finalAmount.toRupiah())
                        SummaryRow("Points earned", "+${result.pointEarned}")
                        SummaryRow("New lifetime", "${result.newLifetimePoints} pts")
                        if (result.newTier != result.tierAtPurchase) {
                            SummaryRow("Tier up!", result.newTier.displayName)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                OutlinedButton(
                    onClick = { viewModel.consumePurchase(); onBack() },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Done") }
            }
        }
    }
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.bodyMedium)
        Text(value, color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
    }
}
