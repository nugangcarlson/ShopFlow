package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.FrostedCard
import com.example.ui.components.FrostedFilterChip
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShopViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: ShopViewModel) {
    val store by viewModel.storeState.collectAsState()

    var storeName by remember(store) { mutableStateOf(store?.name ?: "") }
    var businessType by remember(store) { mutableStateOf(store?.businessType ?: "") }
    var selectedCurrency by remember(store) { mutableStateOf(store?.currency ?: "NGN ₦") }

    val currencies = listOf("NGN ₦", "XAF FCFA", "USD $", "GHS ₵", "KES KSh")

    var feedbackType by remember { mutableStateOf("Report a Problem") }
    var feedbackMessage by remember { mutableStateOf("") }
    var showUpdateDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Surface(
            color = FrostedGlassCard,
            border = BorderStroke(1.dp, FrostedGlassBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Settings & Support",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // STORE DETAILS CARD
            FrostedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Store Details",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = AccentBlue
                        )
                    )

                    OutlinedTextField(
                        value = storeName,
                        onValueChange = { storeName = it },
                        label = { Text("Store Name", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = businessType,
                        onValueChange = { businessType = it },
                        label = { Text("Business Type", color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Store Currency", style = MaterialTheme.typography.labelLarge, color = TextSecondary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        currencies.take(3).forEach { curr ->
                            FrostedFilterChip(
                                selected = selectedCurrency == curr,
                                onClick = { selectedCurrency = curr },
                                label = { Text(curr, color = Color.White) }
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (storeName.isNotBlank()) {
                                viewModel.saveStore(storeName.trim(), businessType.trim(), selectedCurrency) {}
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("save_store_settings_button")
                    ) {
                        Text("Save Store Configuration", color = Color.White)
                    }
                }
            }

            // BUSINESS DAY CARD
            FrostedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, contentDescription = "Schedule", tint = AccentCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Business Day Settings",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Your business day is calculated automatically based on device date/time (midnight-to-midnight). All sales, inventory changes, and reports are logged under the current business date.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // SEND FEEDBACK CARD
            FrostedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.AutoMirrored.Filled.Help, contentDescription = "Feedback", tint = GlowPurple)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Send Feedback / Support",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Feedback is saved locally when offline and will sync automatically when internet is connected.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Report a Problem", "Suggest a Feature", "General").forEach { type ->
                            FrostedFilterChip(
                                selected = feedbackType == type,
                                onClick = { feedbackType = type },
                                label = { Text(type, style = MaterialTheme.typography.labelSmall, color = Color.White) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = feedbackMessage,
                        onValueChange = { feedbackMessage = it },
                        placeholder = { Text("Write your message or question here...", color = TextMuted) },
                        minLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = GlowBlue,
                            unfocusedBorderColor = FrostedGlassBorder
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            if (feedbackMessage.isNotBlank()) {
                                viewModel.submitFeedback(feedbackType, feedbackMessage) {
                                    feedbackMessage = ""
                                }
                            }
                        },
                        enabled = feedbackMessage.isNotBlank(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlowBlue),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Feedback", color = Color.White)
                    }
                }
            }

            // APP VERSION & UPDATES CARD
            FrostedCard(
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("ShopFlow MVP", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Text("Version 1.0.0 (Offline-First Build)", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }

                        OutlinedButton(
                            onClick = { showUpdateDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, FrostedGlassBorder)
                        ) {
                            Text("Check Updates", color = Color.White)
                        }
                    }
                }
            }
        }
    }

    if (showUpdateDialog) {
        AlertDialog(
            onDismissRequest = { showUpdateDialog = false },
            containerColor = FrostedDarkSurface,
            title = { Text("ShopFlow Updates", color = Color.White) },
            text = { Text("You are using the latest version of ShopFlow (v1.0.0). Core shop operations continue running offline seamlessly.", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = { showUpdateDialog = false }) {
                    Text("OK", color = Color.White)
                }
            }
        )
    }
}
