package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import com.example.data.BuildApi
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.RiderCard
import com.example.ui.components.RiderTopBar
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    isDarkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var buildApiUrl by remember { mutableStateOf(context.getSharedPreferences("rider_webcraft_settings", android.content.Context.MODE_PRIVATE).getString("build_api_url", "").orEmpty()) }
    var savedMessage by remember { mutableStateOf("") }
    var isTestingConnection by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            RiderTopBar(
                title = "Settings",
                subtitle = "Preferences & App Information"
            )
        },
        containerColor = RiderBlack
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(RiderBlack)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RiderCard {
                    Text(
                        text = "Appearance",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isDarkTheme) "Dark mode" else "Light mode",
                                fontWeight = FontWeight.SemiBold,
                                color = RiderTextPrimary,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Choose the app appearance",
                                color = RiderTextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = onThemeChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = RiderSkyBlue,
                                uncheckedThumbColor = RiderSkyBlueDark
                            )
                        )
                    }
                }
            }

            item {
                RiderCard {
                    Text(
                        text = "Cloud Build Service",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Paste the Worker URL after the RIDER WebCraft build backend is deployed.",
                        fontSize = 11.sp,
                        color = RiderTextSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = buildApiUrl,
                        onValueChange = { buildApiUrl = it; savedMessage = "" },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("https://your-worker.workers.dev", color = RiderTextSecondary) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RiderSkyBlue,
                            unfocusedBorderColor = RiderBorderColor,
                            focusedTextColor = RiderTextPrimary,
                            unfocusedTextColor = RiderTextPrimary,
                            focusedContainerColor = RiderCardBg,
                            unfocusedContainerColor = RiderCardBg
                        )
                    )
                    Button(
                        onClick = {
                            val value = buildApiUrl.trim().trimEnd('/')
                            if (value.startsWith("https://")) {
                                context.getSharedPreferences("rider_webcraft_settings", android.content.Context.MODE_PRIVATE)
                                    .edit().putString("build_api_url", value).apply()
                                savedMessage = "Build service URL saved on this device."
                            } else {
                                savedMessage = "Enter a valid HTTPS Worker URL."
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                    ) {
                        Text("Save Build Service URL", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = {
                            val value = buildApiUrl.trim().trimEnd('/')
                            if (!value.startsWith("https://")) {
                                savedMessage = "Enter and save a valid HTTPS Worker URL first."
                            } else {
                                isTestingConnection = true
                                savedMessage = "Checking build service..."
                                scope.launch {
                                    try {
                                        val result = BuildApi.health(value)
                                        savedMessage = result.second
                                    } catch (error: Exception) {
                                        savedMessage = error.message ?: "Unable to reach the build service."
                                    } finally {
                                        isTestingConnection = false
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isTestingConnection
                    ) {
                        Text(if (isTestingConnection) "Testing Connection..." else "Test Connection")
                    }
                    if (savedMessage.isNotBlank()) {
                        Text(savedMessage, color = RiderSkyBlue, fontSize = 12.sp)
                    }
                }
            }

            item {
                RiderCard {
                    Text(
                        text = "About RIDER WebCraft",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    AboutRow("Application", "RIDER WebCraft")
                    AboutRow("Description", "Website-to-Android-App Builder")
                    AboutRow("Developer", "RIDER")
                    AboutRow("Version", "1.0.0 (Preview)")
                }
            }

            item {
                RiderCard {
                    Text(
                        text = "Privacy & Security",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Build requests are sent to the HTTPS Worker URL you configure. The GitHub token stays on the server and is never stored in this app. Avoid submitting private or sensitive website content. Configure rate limits before making the build service public.",
                        fontSize = 12.sp,
                        color = RiderTextSecondary,
                        lineHeight = 16.sp
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun AboutRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = RiderTextSecondary)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = RiderTextPrimary)
    }
}
