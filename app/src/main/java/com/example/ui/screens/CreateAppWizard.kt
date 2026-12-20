package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RiderCard
import com.example.ui.components.RiderTopBar
import com.example.ui.theme.*

@Composable
fun CreateAppWizard(
    onSaveProject: (
        appName: String,
        websiteUrl: String,
        packageId: String,
        appDescription: String,
        iconUri: String,
        splashScreenUri: String,
        themeColor: String,
        statusBarAppearance: String,
        pullToRefresh: Boolean,
        offlineScreen: Boolean,
        externalLinkHandling: Boolean,
        fileUpload: Boolean,
        fileDownload: Boolean,
        backButtonHandling: Boolean,
        nativeShare: Boolean,
        cameraPermission: Boolean,
        micPermission: Boolean,
        status: String
    ) -> Unit,
    onCancel: () -> Unit
) {
    var currentStep by remember { mutableStateOf(1) }

    // Step 1 State: Website Configuration
    var websiteUrl by remember { mutableStateOf("https://") }
    var appName by remember { mutableStateOf("") }
    var packageId by remember { mutableStateOf("com.rider.mywebapp") }
    var appDescription by remember { mutableStateOf("") }
    var urlError by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    // Step 2 State: Customization
    var selectedThemeColor by remember { mutableStateOf("Sky Blue") }
    var statusBarAppearance by remember { mutableStateOf("Dark") }
    var iconStyle by remember { mutableStateOf("Default RIDER") }
    var splashStyle by remember { mutableStateOf("Branded Dark") }

    // Step 3 State: Features
    var pullToRefresh by remember { mutableStateOf(true) }
    var offlineScreen by remember { mutableStateOf(true) }
    var externalLinkHandling by remember { mutableStateOf(true) }
    var fileUpload by remember { mutableStateOf(true) }
    var fileDownload by remember { mutableStateOf(true) }
    var backButtonHandling by remember { mutableStateOf(true) }
    var nativeShare by remember { mutableStateOf(false) }
    var cameraPermission by remember { mutableStateOf(false) }
    var micPermission by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            RiderTopBar(
                title = "Create New App",
                subtitle = "Step $currentStep of 4: ${
                    when (currentStep) {
                        1 -> "Website Configuration"
                        2 -> "App Customization"
                        3 -> "App Features"
                        else -> "Build & Generate APK"
                    }
                }"
            )
        },
        containerColor = RiderBlack
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(RiderBlack)
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Step Indicator Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (i in 1..4) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(4.dp)
                            .background(
                                if (i <= currentStep) RiderSkyBlue else RiderSurfaceVariant,
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
            }

            // Step Content
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (currentStep) {
                    1 -> {
                        item {
                            RiderCard {
                                Text(
                                    text = "Website & Identity",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = RiderTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Enter the target website URL and basic app metadata.",
                                    fontSize = 12.sp,
                                    color = RiderTextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Text("Website URL *", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = websiteUrl,
                                    onValueChange = {
                                        websiteUrl = it
                                        urlError = false
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("https://example.com", color = RiderTextSecondary) },
                                    isError = urlError,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = riderTextFieldColors(),
                                    singleLine = true
                                )
                                if (urlError) {
                                    Text("Please enter a valid http:// or https:// URL", color = RiderError, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("App Name *", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = appName,
                                    onValueChange = {
                                        appName = it
                                        nameError = false
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("My Web App", color = RiderTextSecondary) },
                                    isError = nameError,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = riderTextFieldColors(),
                                    singleLine = true
                                )
                                if (nameError) {
                                    Text("App name is required", color = RiderError, fontSize = 11.sp)
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Package ID *", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = packageId,
                                    onValueChange = { packageId = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("com.rider.webapp", color = RiderTextSecondary) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = riderTextFieldColors(),
                                    singleLine = true
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("App Description", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = appDescription,
                                    onValueChange = { appDescription = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("Brief description of your app...", color = RiderTextSecondary) },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = riderTextFieldColors(),
                                    maxLines = 3
                                )
                            }
                        }
                    }

                    2 -> {
                        item {
                            RiderCard {
                                Text(
                                    text = "Visual Customization & Preview",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = RiderTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Customize your app theme color, status bar, and icons.",
                                    fontSize = 12.sp,
                                    color = RiderTextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                // Live Visual Preview Card
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(RiderBlack, RoundedCornerShape(14.dp))
                                        .border(1.dp, RiderBorderColor, RoundedCornerShape(14.dp))
                                        .padding(16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .background(RiderSkyContainer, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(imageVector = Icons.Default.PhoneAndroid, contentDescription = null, tint = RiderSkyBlue)
                                        }
                                        Text(
                                            text = if (appName.isBlank()) "Preview App Name" else appName,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            color = RiderTextPrimary
                                        )
                                        Text(
                                            text = if (websiteUrl.isBlank()) "https://example.com" else websiteUrl,
                                            fontSize = 12.sp,
                                            color = RiderSkyBlue
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(RiderSurfaceVariant, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(text = "Theme: $selectedThemeColor", fontSize = 10.sp, color = RiderTextSecondary)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Primary Theme Color", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Sky Blue", "Electric Blue", "Emerald", "Amber", "Violet").forEach { colorName ->
                                        FilterChip(
                                            selected = selectedThemeColor == colorName,
                                            onClick = { selectedThemeColor = colorName },
                                            label = { Text(colorName, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RiderSkyContainer,
                                                selectedLabelColor = RiderSkyBlue,
                                                containerColor = RiderCardBg,
                                                labelColor = RiderTextSecondary
                                            )
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Status Bar Appearance", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf("Dark", "Light", "Transparent").forEach { statusAppearance ->
                                        FilterChip(
                                            selected = statusBarAppearance == statusAppearance,
                                            onClick = { statusBarAppearance = statusAppearance },
                                            label = { Text(statusAppearance, fontSize = 11.sp) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = RiderSkyContainer,
                                                selectedLabelColor = RiderSkyBlue,
                                                containerColor = RiderCardBg,
                                                labelColor = RiderTextSecondary
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        item {
                            RiderCard {
                                Text(
                                    text = "App Features & Capabilities",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = RiderTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Configure native behaviors and permission switches for your app.",
                                    fontSize = 12.sp,
                                    color = RiderTextSecondary
                                )
                                Spacer(modifier = Modifier.height(12.dp))

                                FeatureSwitchItem("Pull to Refresh", "Allow users to pull down to reload website", pullToRefresh) { pullToRefresh = it }
                                FeatureSwitchItem("Offline / No Internet Screen", "Show fallback screen when offline", offlineScreen) { offlineScreen = it }
                                FeatureSwitchItem("External Link Handling", "Open external links in external browser", externalLinkHandling) { externalLinkHandling = it }
                                FeatureSwitchItem("File Upload", "Enable file picker uploads from web forms", fileUpload) { fileUpload = it }
                                FeatureSwitchItem("File Download", "Allow downloading files directly to device", fileDownload) { fileDownload = it }
                                FeatureSwitchItem("Android Back Button", "Support hardware back button navigation", backButtonHandling) { backButtonHandling = it }
                                FeatureSwitchItem("Native Share", "Enable native share sheet integration", nativeShare) { nativeShare = it }
                                FeatureSwitchItem("Camera Permission", "Optional camera access for web QR/photos", cameraPermission) { cameraPermission = it }
                                FeatureSwitchItem("Microphone Permission", "Optional mic access for audio recording", micPermission) { micPermission = it }
                            }
                        }
                    }

                    4 -> {
                        item {
                            RiderCard {
                                Text(
                                    text = "Configuration Summary",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = RiderTextPrimary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Review your app details before finalizing and generating the APK.",
                                    fontSize = 12.sp,
                                    color = RiderTextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                SummaryRow("App Name", appName)
                                SummaryRow("Website URL", websiteUrl)
                                SummaryRow("Package ID", packageId)
                                SummaryRow("Theme Color", selectedThemeColor)
                                SummaryRow("Status Bar", statusBarAppearance)
                                SummaryRow("Features Enabled", listOf(
                                    if (pullToRefresh) "Pull Refresh" else null,
                                    if (offlineScreen) "Offline Screen" else null,
                                    if (fileUpload) "Upload" else null,
                                    if (fileDownload) "Download" else null
                                ).filterNotNull().joinToString(", "))

                                Spacer(modifier = Modifier.height(20.dp))

                                // Clear placeholder banner regarding Cloud Build
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(RiderSurfaceVariant, RoundedCornerShape(12.dp))
                                        .padding(14.dp)
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = RiderSkyBlue)
                                        Text(
                                            text = "Cloud build integration is coming soon. You can save your project configuration as a Draft now and generate APKs later.",
                                            fontSize = 12.sp,
                                            color = RiderTextSecondary,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                Button(
                                    onClick = {
                                        onSaveProject(
                                            appName, websiteUrl, packageId, appDescription,
                                            iconStyle, splashStyle, selectedThemeColor, statusBarAppearance,
                                            pullToRefresh, offlineScreen, externalLinkHandling,
                                            fileUpload, fileDownload, backButtonHandling, nativeShare,
                                            cameraPermission, micPermission, "Draft"
                                        )
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                                ) {
                                    Icon(imageVector = Icons.Default.RocketLaunch, contentDescription = null, tint = Color.Black)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Save Project & Generate APK", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Navigation Buttons in Wizard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RiderTextPrimary)
                    ) {
                        Text("Back")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                }

                if (currentStep < 4) {
                    Button(
                        onClick = {
                            if (currentStep == 1) {
                                if (websiteUrl.isBlank() || !websiteUrl.startsWith("http")) {
                                    urlError = true
                                    return@Button
                                }
                                if (appName.isBlank()) {
                                    nameError = true
                                    return@Button
                                }
                            }
                            currentStep++
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                    ) {
                        Text("Continue", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = RiderTextSecondary)
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
fun FeatureSwitchItem(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = RiderTextPrimary)
            Text(text = subtitle, fontSize = 11.sp, color = RiderTextSecondary)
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
fun SummaryRow(label: String, value: String) {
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

@Composable
fun riderTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = RiderSkyBlue,
    unfocusedBorderColor = RiderBorderColor,
    focusedTextColor = RiderTextPrimary,
    unfocusedTextColor = RiderTextPrimary,
    focusedContainerColor = RiderCardBg,
    unfocusedContainerColor = RiderCardBg
)
