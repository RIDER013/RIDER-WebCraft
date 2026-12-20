package com.example.ui.screens

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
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
                                runCatching {
                                    val request = DownloadManager.Request(Uri.parse(project.buildDownloadUrl))
                                        .setTitle(project.appName + " APK package")
                                        .setDescription("Downloading the generated APK ZIP package")
                                        .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                        .setDestinationInExternalPublicDir(
                                            Environment.DIRECTORY_DOWNLOADS,
                                            project.packageId.replace(".", "-") + "-webcraft.zip"
                                        )
                                    (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                                    Toast.makeText(context, "APK package download started", Toast.LENGTH_SHORT).show()
                                }.onFailure {
                                    Toast.makeText(context, "Unable to start download", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Download APK Package (ZIP)", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = onGenerateApk,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                        ) {
                            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color.Black)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generate APK", color = Color.Black, fontWeight = FontWeight.Bold)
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
                            "The download is a ZIP file. Extract it to find the APK inside.",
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
