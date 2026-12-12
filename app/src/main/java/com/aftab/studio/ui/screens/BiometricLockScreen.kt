package com.aftab.studio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.aftab.studio.security.BiometricHelper
import com.aftab.studio.ui.components.StudioCrestEmblem
import com.aftab.studio.ui.theme.StudioColors

@Composable
fun BiometricLockScreen(
    onUnlocked: () -> Unit,
    onSignOutFallback: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun triggerPrompt() {
        if (activity == null) {
            errorMessage = "Biometric prompt unavailable in current host."
            return
        }
        errorMessage = null
        BiometricHelper.authenticate(
            activity = activity,
            onSuccess = onUnlocked,
            onError = { msg -> errorMessage = msg }
        )
    }

    LaunchedEffect(Unit) {
        triggerPrompt()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StudioColors.DeepPanel, StudioColors.CosmicObsidian)
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = StudioColors.DeepPanel,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, StudioColors.GoldHairline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                StudioCrestEmblem(size = 84.dp)

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Founder Vault Locked",
                    style = MaterialTheme.typography.headlineSmall,
                    color = StudioColors.WarmInk
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Authenticate with Fingerprint, Face, or Device PIN to unlock AK Studio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = StudioColors.MutedInk,
                    textAlign = TextAlign.Center
                )

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodyMedium,
                        color = StudioColors.UnreadAccent,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { triggerPrompt() },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioColors.BurnishedGold,
                        contentColor = StudioColors.CosmicObsidian
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Fingerprint,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Unlock with Biometrics",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onSignOutFallback,
                    border = BorderStroke(1.dp, StudioColors.CardBorder),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Logout,
                        contentDescription = null,
                        tint = StudioColors.MutedInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sign Out & Use Password",
                        color = StudioColors.MutedInk
                    )
                }
            }
        }
    }
}
