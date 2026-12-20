package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Search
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
import com.example.ui.components.RiderTopBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.*

@Composable
fun ProjectsScreen(
    projects: List<ProjectEntity>,
    onProjectClick: (Long) -> Unit,
    onCreateNewClick: () -> Unit,
    onDeleteProject: (ProjectEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredProjects = projects.filter {
        val matchesSearch = it.appName.contains(searchQuery, ignoreCase = true) ||
                it.websiteUrl.contains(searchQuery, ignoreCase = true) ||
                it.packageId.contains(searchQuery, ignoreCase = true)
        val matchesFilter = selectedFilter == "All" || it.status.equals(selectedFilter, ignoreCase = true)
        matchesSearch && matchesFilter
    }

    Scaffold(
        topBar = {
            RiderTopBar(
                title = "My Projects",
                subtitle = "${projects.size} total apps configured"
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreateNewClick,
                containerColor = RiderSkyBlue,
                contentColor = Color.Black,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create App")
            }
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
            // Search Input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search by name, URL, or package...", color = RiderTextSecondary) },
                leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = null, tint = RiderTextSecondary) },
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = RiderSkyBlue,
                    unfocusedBorderColor = RiderBorderColor,
                    focusedTextColor = RiderTextPrimary,
                    unfocusedTextColor = RiderTextPrimary,
                    focusedContainerColor = RiderCardBg,
                    unfocusedContainerColor = RiderCardBg
                ),
                singleLine = true
            )

            // Filter Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Draft", "Building", "Completed", "Failed").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RiderSkyContainer,
                            selectedLabelColor = RiderSkyBlue,
                            containerColor = RiderCardBg,
                            labelColor = RiderTextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selectedFilter == filter,
                            borderColor = RiderBorderColor,
                            selectedBorderColor = RiderSkyBlue
                        )
                    )
                }
            }

            // List
            if (filteredProjects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = RiderTextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No matching projects",
                            color = RiderTextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Try adjusting your search or create a new app.",
                            color = RiderTextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredProjects, key = { it.id }) { project ->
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
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusBadge(status = project.status)
                                        Text(
                                            text = project.packageId,
                                            fontSize = 11.sp,
                                            color = RiderTextSecondary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { onDeleteProject(project) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete project",
                                        tint = RiderTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
