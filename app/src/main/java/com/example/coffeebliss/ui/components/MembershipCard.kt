package com.example.coffeebliss.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.coffeebliss.data.local.entity.Member
import com.example.coffeebliss.ui.theme.visual
import com.example.coffeebliss.util.QrGenerator

@Composable
fun MembershipCard(
    member: Member,
    modifier: Modifier = Modifier,
    onQrClick: (() -> Unit)? = null
) {
    val tier = member.tier
    val v = tier.visual()
    val qr = remember(member.memberNumber) { QrGenerator.generate(member.memberNumber) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 6.dp)
    ) {
        Box(modifier = Modifier.background(v.cardBrush)) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = "TEA & TRAIL",
                            color = v.onCardMuted,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tier.displayName.uppercase(),
                            color = v.accent,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .then(if (onQrClick != null) Modifier.clickable(onClick = onQrClick) else Modifier)
                            .padding(6.dp)
                    ) {
                        Image(
                            bitmap = qr,
                            contentDescription = "Member QR code (tap to enlarge)",
                            modifier = Modifier.size(64.dp)
                        )
                    }
                }

                Spacer(Modifier.height(28.dp))

                Text(
                    text = member.name,
                    color = v.onCard,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = member.memberNumber,
                    color = v.onCardMuted,
                    style = MaterialTheme.typography.bodyMedium
                )

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Text(
                            text = "POINTS BALANCE",
                            color = v.onCardMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${member.pointsBalance} Pts",
                            color = v.onCard,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "LIFETIME",
                            color = v.onCardMuted,
                            style = MaterialTheme.typography.labelSmall
                        )
                        Text(
                            text = "${member.lifetimePoints} Pts",
                            color = v.onCard,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}
