package com.example.coffeebliss.ui.components

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.coffeebliss.util.QrGenerator

/**
 * Full-screen QR for scanning at the counter. Tapping anywhere dismisses it.
 * Screen brightness is boosted to maximum while open to help the scanner.
 */
@Composable
fun QrDialog(
    memberNumber: String,
    memberName: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val qr = remember(memberNumber) { QrGenerator.generate(memberNumber, sizePx = 900) }

    // Boost brightness while the dialog is shown, then restore.
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        val original = window?.attributes?.screenBrightness
        window?.let {
            val attrs = it.attributes
            attrs.screenBrightness = 1f
            it.attributes = attrs
        }
        onDispose {
            window?.let {
                val attrs = it.attributes
                attrs.screenBrightness = original ?: -1f
                it.attributes = attrs
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xCC000000))
                .clickable(onClick = onDismiss)
                .padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                bitmap = qr,
                contentDescription = "Membership QR code",
                modifier = Modifier
                    .size(280.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(16.dp)
            )
            Column(Modifier.height(20.dp)) {}
            Text(
                memberName,
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                memberNumber,
                color = Color(0xFFD7E0CC),
                style = MaterialTheme.typography.titleMedium
            )
            Column(Modifier.height(12.dp)) {}
            Text(
                "Show this to the cashier  ·  tap to close",
                color = Color(0xFFBFC8B5),
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
