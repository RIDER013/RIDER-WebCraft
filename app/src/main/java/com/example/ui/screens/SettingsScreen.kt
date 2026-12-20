package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.example.ui.components.RiderCard
import com.example.ui.components.RiderTopBar
import com.example.ui.theme.*

@Composable
fun SettingsScreen() {
    var darkModeEnabled by remember { mutableStateOf(true) }
    val context = LocalContext.current
    var buildApiUrl by remember { mutableStateOf(context.getSharedPreferences("rider_webcraft_settings", android.content.Context.MODE_PRIVATE).getString("build_api_url", "").orEmpty()) }
    var savedMessage by remember { mutableStateOf("") }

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
                        text = "Appearance & Theme",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SettingSwitchItem(
                        icon = Icons.Default.DarkMode,
                        title = "Dark Theme",
                        subtitle = "RIDER professional dark interface",
                        checked = darkModeEnabled,
                        onCheckedChange = { darkModeEnabled = it }
                    )
                    Text(
                        text = "Cloud Build Service",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RiderTextPrimary
                    )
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
                    AboutRow("Version", "1.0.0 (Production Build)")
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
fun SettingSwitchItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = RiderSkyBlue)
            Column {
                Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = RiderTextPrimary)
                Text(text = subtitle, fontSize = 11.sp, color = RiderTextSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.Black,
                checkedTrackColor = RiderSkyBlue,
                uncheckedThumbColor = RiderTextSecondary,
                uncheckedTrackColor = RiderSurfaceVariant
            )
        )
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
