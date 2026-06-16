package com.example.coffeebliss.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.coffeebliss.data.model.MembershipTier

data class TierVisual(
    val cardBrush: Brush,
    val onCard: Color,
    val onCardMuted: Color,
    val accent: Color,
    val isLight: Boolean
)

fun MembershipTier.visual(): TierVisual = when (this) {
    // Gardener: warm Earth Brown
    MembershipTier.GARDENER -> TierVisual(
        cardBrush = Brush.linearGradient(listOf(Color(0xFF9C7A57), EarthBrown)),
        onCard = Cream,
        onCardMuted = Color(0xFFEADDCB),
        accent = Cream,
        isLight = false
    )
    // Adventurer: Moss Green
    MembershipTier.ADVENTURER -> TierVisual(
        cardBrush = Brush.linearGradient(listOf(Color(0xFF7FA32B), MossGreen)),
        onCard = Cream,
        onCardMuted = Color(0xFFEDF0DD),
        accent = Cream,
        isLight = false
    )
    // Nature Lover: deep Forest Green into Charcoal for a premium feel
    MembershipTier.NATURE_LOVER -> TierVisual(
        cardBrush = Brush.linearGradient(listOf(MossGreen, ForestGreen, Charcoal)),
        onCard = Cream,
        onCardMuted = Color(0xFFD7E0CC),
        accent = Color(0xFFB7D08A),
        isLight = false
    )
}
