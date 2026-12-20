package com.example.ui.screens

import android.content.Context
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import com.example.data.ProjectEntity
import com.example.data.BuildApi
import com.example.ui.components.RiderCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProjectDetailScreen(
    project: ProjectEntity,
    onBack: () -> Unit,
    onDelete: () -> Unit,
    onGenerateApk: () -> Unit,
    onRefreshBuildStatus: () -> Unit,
    buildMessage: String
) {
    var showWebsitePreview by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var downloadingApk by remember { mutableStateOf(false) }

    if (showWebsitePreview && project.isBuiltInWebsite && project.websiteHtml.isNotBlank()) {
        Dialog(onDismissRequest = { showWebsitePreview = false }) {
            Surface(
                modifier = Modifier.fillMaxWidth().fillMaxHeight(0.82f),
                shape = RoundedCornerShape(18.dp),
                color = RiderCardBg
            ) {
                Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Website Preview", color = RiderTextPrimary, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showWebsitePreview = false }) { Text("Close", color = RiderSkyBlue) }
                    }
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { webContext ->
                            WebView(webContext).apply {
                                settings.javaScriptEnabled = false
                                loadDataWithBaseURL("https://webcraft.local/", project.websiteHtml, "text/html", "UTF-8", null)
                            }
                        },
                        update = {
                            it.loadDataWithBaseURL("https://webcraft.local/", project.websiteHtml, "text/html", "UTF-8", null)
                        }
                    )
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project.appName, color = RiderTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = RiderTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = RiderError)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RiderBlack)
            )
        },
        containerColor = RiderBlack
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(RiderBlack).padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RiderCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(project.appName, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = RiderTextPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (project.isBuiltInWebsite) "Website built inside WebCraft" else project.websiteUrl,
                                fontSize = 13.sp,
                                color = RiderSkyBlue
                            )
                        }
                        StatusBadge(status = project.status)
                    }
                    if (project.appDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(project.appDescription, fontSize = 12.sp, color = RiderTextSecondary)
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (project.isBuiltInWebsite && project.websiteHtml.isNotBlank()) {
                        OutlinedButton(
                            onClick = { showWebsitePreview = true },
                            modifier = Modifier.fillMaxWidth().height(46.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Visibility, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Preview Website")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    if (project.buildDownloadUrl.isNotBlank()) {
                        Button(
                            onClick = {
                                if (!downloadingApk) {
                                    downloadingApk = true
                                    scope.launch {
                                        try {
                                            val endpoint = context.getSharedPreferences(
                                                "rider_webcraft_settings", Context.MODE_PRIVATE
                                            ).getString("build_api_url", "").orEmpty()
                                            val location = BuildApi.downloadApk(
                                                context, endpoint, project.buildDownloadUrl, project.packageId
                                            )
                                            Toast.makeText(
                                                context,
                                                if (location.startsWith("content://")) "APK saved in Downloads."
                                                else "APK saved in app Downloads: $location",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } catch (error: Exception) {
                                            Toast.makeText(
                                                context, error.message ?: "Unable to download APK.",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        } finally {
                                            downloadingApk = false
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(if (downloadingApk) "Preparing APK..." else "Download APK", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onGenerateApk,
                            enabled = !project.status.equals("Building", ignoreCase = true),
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (project.status.equals("Building", ignoreCase = true)) "Build In Progress" else "Generate APK",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (project.buildRequestId.isNotBlank() && project.buildDownloadUrl.isBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onRefreshBuildStatus,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Check Build Status")
                        }
                    }
                    if (buildMessage.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(buildMessage, color = RiderSkyBlue, fontSize = 12.sp, lineHeight = 17.sp)
                    }
                    if (project.buildDownloadUrl.isNotBlank()) {
                        Text(
                            "WebCraft extracts the APK from the build package and saves it in Downloads.",
                            color = RiderTextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            item {
                RiderCard {
                    Text("Configuration Details", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RiderTextPrimary)
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryRow("Website Type", if (project.isBuiltInWebsite) "Built inside WebCraft" else "Existing website")
                    SummaryRow("Package ID", project.packageId)
                    SummaryRow("Theme Color", project.themeColor)
                    SummaryRow("Status Bar", project.statusBarAppearance)
                    SummaryRow("Pull to Refresh", if (project.pullToRefresh) "Enabled" else "Disabled")
                    SummaryRow("Offline Screen", if (project.offlineScreen) "Enabled" else "Disabled")
                    SummaryRow("External Links", if (project.externalLinkHandling) "External Browser" else "In-App")
                    SummaryRow("File Upload / Download", "${if (project.fileUpload) "Upload" else "Off"} / ${if (project.fileDownload) "Download" else "Off"}")
                    SummaryRow("Native Share", if (project.nativeShare) "Enabled" else "Disabled")
                }
            }

            item {
                RiderCard {
                    Text("Build History", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = RiderTextPrimary)
                    Spacer(modifier = Modifier.height(8.dp))
                    if (project.buildRequestId.isBlank()) {
                        Text("No APK build has been submitted for this project yet.", fontSize = 12.sp, color = RiderTextSecondary)
                    } else {
                        Text("Request ID: " + project.buildRequestId, fontSize = 11.sp, color = RiderTextSecondary)
                        Text("Latest status: " + project.status, fontSize = 12.sp, color = RiderTextPrimary)
                    }
                }
            }
        }
    }
}
