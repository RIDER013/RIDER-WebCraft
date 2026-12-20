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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.RiderCard
import com.example.ui.components.RiderTopBar
import com.example.data.WebsiteHtml
import com.example.ui.theme.*

@Composable
fun CreateAppWizard(
    onSaveProject: (
        appName: String,
        websiteUrl: String,
        websiteHtml: String,
        isBuiltInWebsite: Boolean,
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
    val context = LocalContext.current
    var currentStep by remember { mutableStateOf(1) }

    // Step 1 State: Website Configuration
    var websiteUrl by remember { mutableStateOf("https://") }
    var websiteMode by remember { mutableStateOf("url") }
    var websiteHeadline by remember { mutableStateOf("Welcome to my website") }
    var websiteSubtitle by remember { mutableStateOf("A simple place to share what I do.") }
    var websiteAbout by remember { mutableStateOf("Add a short introduction about your business, service, or idea.") }
    var websiteButtonText by remember { mutableStateOf("Contact Us") }
    var websiteButtonUrl by remember { mutableStateOf("") }
    var appName by remember { mutableStateOf("") }
    var packageId by remember { mutableStateOf("com.rider.mywebapp") }
    var appDescription by remember { mutableStateOf("") }
    var urlError by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var packageError by remember { mutableStateOf(false) }

    // Step 2 State: Customization
    var selectedThemeColor by remember { mutableStateOf("Sky Blue") }
    var statusBarAppearance by remember { mutableStateOf("Dark") }
    var iconStyle by remember { mutableStateOf("Default RIDER") }
    var selectedIconPath by remember { mutableStateOf("") }
    var iconError by remember { mutableStateOf("") }
    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val sourceBytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= 10 * 1024 * 1024) { "Image must be 10 MB or smaller." }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                } ?: error("Unable to read selected image.")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(sourceBytes, 0, sourceBytes.size, bounds)
                require(bounds.outWidth in 1..4096 && bounds.outHeight in 1..4096) { "Image dimensions must be 1–4096 pixels." }
                val options = BitmapFactory.Options().apply { inSampleSize = maxOf(1, minOf(bounds.outWidth, bounds.outHeight) / 512) }
                val decoded = BitmapFactory.decodeByteArray(sourceBytes, 0, sourceBytes.size, options) ?: error("Unsupported image format.")
                val side = minOf(decoded.width, decoded.height)
                val crop = Bitmap.createBitmap(decoded, (decoded.width - side) / 2, (decoded.height - side) / 2, side, side)
                var encoded: ByteArray? = null
                for (size in listOf(192, 160, 128, 96)) {
                    val scaled = Bitmap.createScaledBitmap(crop, size, size, true)
                    val bytes = ByteArrayOutputStream().use { stream ->
                        scaled.compress(Bitmap.CompressFormat.PNG, 100, stream)
                        stream.toByteArray()
                    }
                    if (bytes.size <= 42 * 1024) { encoded = bytes; break }
                }
                require(encoded != null) { "Choose a simpler icon image; the compressed PNG is still too large." }
                val folder = File(context.filesDir, "webcraft-icons").apply { mkdirs() }
                val target = File(folder, "icon-${UUID.randomUUID()}.png")
                target.writeBytes(encoded!!)
                selectedIconPath = target.absolutePath
                iconError = ""
            }.onFailure { iconError = it.message ?: "Unable to use this image." }
        }
    }
    var selectedSplashPath by remember { mutableStateOf("") }
    var splashError by remember { mutableStateOf("") }
    val splashPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            runCatching {
                val sourceBytes = context.contentResolver.openInputStream(uri)?.use { input ->
                    val output = ByteArrayOutputStream()
                    val buffer = ByteArray(8192)
                    var total = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= 10 * 1024 * 1024) { "Image must be 10 MB or smaller." }
                        output.write(buffer, 0, count)
                    }
                    output.toByteArray()
                } ?: error("Unable to read selected splash image.")
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(sourceBytes, 0, sourceBytes.size, bounds)
                require(bounds.outWidth in 1..4096 && bounds.outHeight in 1..4096) { "Image dimensions must be 1–4096 pixels." }
                val decoded = BitmapFactory.decodeByteArray(sourceBytes, 0, sourceBytes.size) ?: error("Unsupported image format.")
                val scale = minOf(1f, 1280f / maxOf(decoded.width, decoded.height))
                val scaled = if (scale < 1f) Bitmap.createScaledBitmap(decoded, (decoded.width * scale).toInt().coerceAtLeast(1), (decoded.height * scale).toInt().coerceAtLeast(1), true) else decoded
                var encoded: ByteArray? = null
                for (quality in listOf(85, 75, 65, 55, 45)) {
                    val bytes = ByteArrayOutputStream().use { stream ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, quality, stream)
                        stream.toByteArray()
                    }
                    if (bytes.size <= 24 * 1024) { encoded = bytes; break }
                }
                require(encoded != null) { "Choose a simpler splash image; it must compress below 24 KB." }
                val folder = File(context.filesDir, "webcraft-splashes").apply { mkdirs() }
                val target = File(folder, "splash-${UUID.randomUUID()}.jpg")
                target.writeBytes(encoded!!)
                selectedSplashPath = target.absolutePath
                splashError = ""
            }.onFailure { splashError = it.message ?: "Unable to use this splash image." }
        }
    }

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

                                Text("Website Source", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(
                                        selected = websiteMode == "url",
                                        onClick = { websiteMode = "url"; urlError = false },
                                        label = { Text("I have a website") }
                                    )
                                    FilterChip(
                                        selected = websiteMode == "built_in",
                                        onClick = { websiteMode = "built_in"; urlError = false },
                                        label = { Text("Build website here") }
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (websiteMode == "url") {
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
                                } else {
                                    Text("Build a simple responsive landing page. You can edit these details before creating the APK.", fontSize = 12.sp, color = RiderTextSecondary)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("Main Heading *", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                    OutlinedTextField(value = websiteHeadline, onValueChange = { websiteHeadline = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Welcome to my website") }, shape = RoundedCornerShape(12.dp), colors = riderTextFieldColors(), singleLine = true)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Short Description", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                    OutlinedTextField(value = websiteSubtitle, onValueChange = { websiteSubtitle = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("What is your website about?") }, shape = RoundedCornerShape(12.dp), colors = riderTextFieldColors(), maxLines = 2)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("About / Details", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                    OutlinedTextField(value = websiteAbout, onValueChange = { websiteAbout = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Tell visitors about your business or idea") }, shape = RoundedCornerShape(12.dp), colors = riderTextFieldColors(), minLines = 3, maxLines = 5)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Button Text", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                    OutlinedTextField(value = websiteButtonText, onValueChange = { websiteButtonText = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Contact Us") }, shape = RoundedCornerShape(12.dp), colors = riderTextFieldColors(), singleLine = true)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Button Link (optional)", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                    OutlinedTextField(value = websiteButtonUrl, onValueChange = { websiteButtonUrl = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("https://example.com/contact") }, shape = RoundedCornerShape(12.dp), colors = riderTextFieldColors(), singleLine = true)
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
                                    onValueChange = { packageId = it; packageError = false },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = { Text("com.rider.webapp", color = RiderTextSecondary) },
                                    isError = packageError,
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
                                    text = "Choose your app theme, launcher icon, and optional startup image.",
                                    fontSize = 12.sp,
                                    color = RiderTextSecondary
                                )
                                Spacer(modifier = Modifier.height(16.dp))

                                Text("Custom App Icon (PNG/JPG)", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(onClick = { iconPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.Image, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (selectedIconPath.isBlank()) "Choose App Icon" else "Change App Icon")
                                }
                                Text(if (selectedIconPath.isBlank()) "Optional. Choose a square image for the Android launcher icon." else "Custom icon selected.", fontSize = 11.sp, color = RiderTextSecondary)
                                if (iconError.isNotBlank()) Text(iconError, color = RiderError, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(14.dp))
                                Text("Custom Splash Screen (PNG/JPG)", fontSize = 13.sp, color = RiderTextSecondary, fontWeight = FontWeight.Medium)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(onClick = { splashPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.Wallpaper, contentDescription = null)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(if (selectedSplashPath.isBlank()) "Choose Splash Image" else "Change Splash Image")
                                }
                                Text(if (selectedSplashPath.isBlank()) "Optional. Shown while the website loads. Wide images work best." else "Custom splash image selected.", fontSize = 11.sp, color = RiderTextSecondary)
                                if (splashError.isNotBlank()) Text(splashError, color = RiderError, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(12.dp))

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
                                SummaryRow("Website", if (websiteMode == "url") websiteUrl else "Built inside WebCraft")
                                SummaryRow("Package ID", packageId)
                                SummaryRow("Theme Color", selectedThemeColor)
                                SummaryRow("Status Bar", statusBarAppearance)
                                SummaryRow("Splash Screen", if (selectedSplashPath.isBlank()) "Default" else "Custom image")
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
                                            text = "Your project will be saved first. Open its details and tap Generate APK. Configure the Cloud Build Service URL in Settings before requesting a build.",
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
                                            appName,
                                            if (websiteMode == "url") websiteUrl.trim() else "webcraft://local",
                                            if (websiteMode == "built_in") WebsiteHtml.build(appName, websiteHeadline, websiteSubtitle, websiteAbout, websiteButtonText, websiteButtonUrl, when (selectedThemeColor) { "Emerald" -> "#16A36A"; "Amber" -> "#D99A19"; "Violet" -> "#805AD5"; "Electric Blue" -> "#2875E8"; else -> "#55B8F2" }) else "",
                                            websiteMode == "built_in",
                                            packageId, appDescription,
                                            selectedIconPath, selectedSplashPath, selectedThemeColor, statusBarAppearance,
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
                                    Text("Save Project & Continue", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                                if (websiteMode == "url" && !websiteUrl.trim().startsWith("https://")) {
                                    urlError = true
                                    return@Button
                                }
                                if (websiteMode == "built_in" && websiteHeadline.isBlank()) {
                                    nameError = true
                                    return@Button
                                }
                                if (appName.isBlank()) {
                                    nameError = true
                                    return@Button
                                }
                                if (!packageId.matches(Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+"))) {
                                    packageError = true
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
