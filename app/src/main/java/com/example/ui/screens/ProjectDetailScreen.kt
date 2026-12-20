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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    onUpdateStatus: (String) -> Unit
) {
    var showBuildPlaceholderDialog by remember { mutableStateOf(false) }

    if (showBuildPlaceholderDialog) {
        AlertDialog(
            onDismissRequest = { showBuildPlaceholderDialog = false },
            title = { Text("Cloud Build Integration", color = RiderTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Cloud APK builds are coming in the upcoming RIDER WebCraft backend release. Your configuration is fully saved and ready for export.",
                    color = RiderTextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showBuildPlaceholderDialog = false
                    onUpdateStatus("Building")
                }) {
                    Text("Simulate Build", color = RiderSkyBlue)
                }
            },
            dismissButton = {
                TextButton(onClick = { showBuildPlaceholderDialog = false }) {
                    Text("Close", color = RiderTextSecondary)
                }
            },
            containerColor = RiderCardBg
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(project.appName, color = RiderTextPrimary, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = RiderTextPrimary)
                    }
                },
                actions = {
                    IconButton(onClick = onDelete) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", tint = RiderError)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = RiderBlack)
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
            // Status and Header Card
            item {
                RiderCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.appName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = RiderTextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = project.websiteUrl,
                                fontSize = 13.sp,
                                color = RiderSkyBlue
                            )
                        }
                        StatusBadge(status = project.status)
                    }

                    if (project.appDescription.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = project.appDescription,
                            fontSize = 12.sp,
                            color = RiderTextSecondary
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { showBuildPlaceholderDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                    ) {
                        Icon(imageVector = Icons.Default.RocketLaunch, contentDescription = null, tint = Color.Black)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate APK", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }

            // Configuration details
            item {
                RiderCard {
                    Text(
                        text = "Configuration Details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    SummaryRow("Package ID", project.packageId)
                    SummaryRow("Theme Color", project.themeColor)
                    SummaryRow("Status Bar", project.statusBarAppearance)
                    SummaryRow("Pull to Refresh", if (project.pullToRefresh) "Enabled" else "Disabled")
                    SummaryRow("Offline Screen", if (project.offlineScreen) "Enabled" else "Disabled")
                    SummaryRow("External Links", if (project.externalLinkHandling) "External Browser" else "In-App")
                    SummaryRow("File Upload / Download", "${if (project.fileUpload) "Upload" else ""}, ${if (project.fileDownload) "Download" else ""}")
                    SummaryRow("Camera / Mic", "${if (project.cameraPermission) "Camera" else ""}, ${if (project.micPermission) "Mic" else ""}")
                }
            }

            // Build History Placeholder
            item {
                RiderCard {
                    Text(
                        text = "Build History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = RiderTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No prior cloud builds generated yet. Click 'Generate APK' above to test build submission.",
                        fontSize = 12.sp,
                        color = RiderTextSecondary
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
