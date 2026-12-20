package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val appName: String,
    val websiteUrl: String,
    val websiteHtml: String = "",
    val isBuiltInWebsite: Boolean = false,
    val buildRequestId: String = "",
    val buildDownloadUrl: String = "",
    val packageId: String,
    val appDescription: String,
    val iconUri: String = "",
    val splashScreenUri: String = "",
    val themeColor: String = "Sky Blue",
    val statusBarAppearance: String = "Dark",
    val pullToRefresh: Boolean = true,
    val offlineScreen: Boolean = true,
    val externalLinkHandling: Boolean = true,
    val fileUpload: Boolean = true,
    val fileDownload: Boolean = true,
    val backButtonHandling: Boolean = true,
    val nativeShare: Boolean = false,
    val cameraPermission: Boolean = false,
    val micPermission: Boolean = false,
    val status: String = "Draft", // Draft, Building, Completed, Failed
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
