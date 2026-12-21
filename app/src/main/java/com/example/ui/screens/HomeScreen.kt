package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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

@Composable
fun HomeScreen(
    projects: List<ProjectEntity>,
    onCreateNewClick: () -> Unit,
    onProjectClick: (Long) -> Unit,
    onViewAllProjects: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(RiderBlack)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Branding Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(RiderSkyContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "R",
                            color = RiderSkyBlue,
                            fontSize = 29.sp,
                            fontWeight = FontWeight.Black,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            letterSpacing = (-2).sp
                        )
                    }
                    Column {
                        Text(
                            text = "RIDER WebCraft",
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = RiderTextPrimary
                        )
                        Text(
                            text = "Powered by RIDER",
                            fontSize = 11.sp,
                            color = RiderTextSecondary
                        )
                    }
                }
            }
        }

        // Hero Banner Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = RiderCardBg)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(RiderSkyContainer, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "WEB TO ANDROID BUILDER",
                            color = RiderSkyBlue,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Text(
                        text = "Turn Your Website Into an App",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = RiderTextPrimary,
                        lineHeight = 30.sp
                    )

                    Text(
                        text = "Create a simple website here or convert an existing HTTPS website into an Android app. Customize supported features and request a test APK.",
                        fontSize = 13.sp,
                        color = RiderTextSecondary,
                        lineHeight = 18.sp
                    )

                    Button(
                        onClick = onCreateNewClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RiderSkyBlue)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null,
                            tint = Color.Black,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Create New App",
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // Quick Stats / Features Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                RiderCard(modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.PhoneAndroid,
                        contentDescription = null,
                        tint = RiderSkyBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${projects.size}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = RiderTextPrimary
                    )
                    Text(
                        text = "Total Projects",
                        fontSize = 12.sp,
                        color = RiderTextSecondary
                    )
                }

                RiderCard(modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Code,
                        contentDescription = null,
                        tint = RiderSkyBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "WebView",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = RiderTextPrimary
                    )
                    Text(
                        text = "App Engine",
                        fontSize = 12.sp,
                        color = RiderTextSecondary
                    )
                }
            }
        }

        // Recent Projects Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Projects",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = RiderTextPrimary
                )
                if (projects.isNotEmpty()) {
                    TextButton(onClick = onViewAllProjects) {
                        Text(
                            text = "View All",
                            color = RiderSkyBlue,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Projects List or Empty State
        if (projects.isEmpty()) {
            item {
                RiderCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .background(RiderSurfaceVariant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = null,
                                tint = RiderTextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = "No projects yet",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = RiderTextPrimary
                        )
                        Text(
                            text = "Create your first website-to-app project to get started.",
                            fontSize = 13.sp,
                            color = RiderTextSecondary,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedButton(
                            onClick = onCreateNewClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RiderSkyBlue)
                        ) {
                            Text("Create App Now")
                        }
                    }
                }
            }
        } else {
            items(projects.take(3)) { project ->
                RiderCard(onClick = { onProjectClick(project.id) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = project.appName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = RiderTextPrimary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (project.isBuiltInWebsite) "Built-in website" else project.websiteUrl,
                                fontSize = 12.sp,
                                color = RiderTextSecondary,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Package: ${project.packageId}",
                                fontSize = 11.sp,
                                color = RiderTextSecondary,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        StatusBadge(status = project.status)
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
