package com.aftab.studio.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aftab.studio.data.StudioConfig
import com.aftab.studio.ui.components.StudioCrestEmblem
import com.aftab.studio.ui.theme.StudioColors

@Composable
fun AuthScreen(
    isLoading: Boolean,
    errorMessage: String?,
    onSignIn: (email: String, password: String) -> Unit
) {
    var email by remember { mutableStateOf(StudioConfig.OWNER_EMAIL) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(StudioColors.DeepPanel, StudioColors.CosmicObsidian)
                )
            )
            .imePadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            StudioCrestEmblem(size = 92.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "AK STUDIO",
                style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = 3.sp),
                color = StudioColors.BurnishedGold
            )

            Text(
                text = "Founder & Publishing Command Center",
                style = MaterialTheme.typography.bodyMedium,
                color = StudioColors.MutedInk
            )

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                color = StudioColors.DeepPanel,
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, StudioColors.GoldHairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = StudioColors.BurnishedGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "OWNER AUTHENTICATION",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioColors.BurnishedGold
                        )
                    }

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Founder Email") },
                        leadingIcon = {
                            Icon(Icons.Rounded.MailOutline, contentDescription = null)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Lock, contentDescription = null)
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                if (!isLoading && email.isNotBlank() && password.isNotBlank()) {
                                    onSignIn(email, password)
                                }
                            }
                        ),
                        colors = studioTextFieldColors(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Surface(
                            color = StudioColors.UnreadAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, StudioColors.UnreadAccent.copy(alpha = 0.5f)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = StudioColors.UnreadAccent,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    Button(
                        onClick = { onSignIn(email, password) },
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioColors.BurnishedGold,
                            contentColor = StudioColors.CosmicObsidian,
                            disabledContainerColor = StudioColors.CardBorder,
                            disabledContentColor = StudioColors.SubtleInk
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = StudioColors.CosmicObsidian,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Verifying Founder Access...")
                        } else {
                            Text(
                                text = "Enter Founder Desk",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }

                    Text(
                        text = "Strictly restricted to ${StudioConfig.OWNER_EMAIL}",
                        style = MaterialTheme.typography.labelMedium,
                        color = StudioColors.SubtleInk
                    )
                }
            }
        }
    }
}

@Composable
fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = StudioColors.BurnishedGold,
    unfocusedBorderColor = StudioColors.CardBorder,
    focusedLabelColor = StudioColors.BurnishedGold,
    unfocusedLabelColor = StudioColors.MutedInk,
    focusedTextColor = StudioColors.WarmInk,
    unfocusedTextColor = StudioColors.WarmInk,
    cursorColor = StudioColors.BurnishedGold,
    focusedLeadingIconColor = StudioColors.BurnishedGold,
    unfocusedLeadingIconColor = StudioColors.MutedInk,
    focusedTrailingIconColor = StudioColors.BurnishedGold,
    unfocusedTrailingIconColor = StudioColors.MutedInk,
    focusedContainerColor = StudioColors.CosmicObsidian.copy(alpha = 0.65f),
    unfocusedContainerColor = StudioColors.CosmicObsidian.copy(alpha = 0.45f)
)
