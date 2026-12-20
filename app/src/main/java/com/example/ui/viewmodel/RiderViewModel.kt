package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.ProjectEntity
import com.example.data.ProjectRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class RiderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ProjectRepository

    val projects: StateFlow<List<ProjectEntity>>

    init {
        val projectDao = AppDatabase.getDatabase(application).projectDao()
        repository = ProjectRepository(projectDao)
        projects = repository.allProjects.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    suspend fun getProjectById(id: Long): ProjectEntity? {
        return repository.getProjectById(id)
    }

    fun saveProject(
        id: Long = 0L,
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
        status: String = "Draft",
        onComplete: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val project = if (id == 0L) {
                ProjectEntity(
                    appName = appName,
                    websiteUrl = websiteUrl,
                    websiteHtml = websiteHtml,
                    isBuiltInWebsite = isBuiltInWebsite,
                    packageId = packageId,
                    appDescription = appDescription,
                    iconUri = iconUri,
                    splashScreenUri = splashScreenUri,
                    themeColor = themeColor,
                    statusBarAppearance = statusBarAppearance,
                    pullToRefresh = pullToRefresh,
                    offlineScreen = offlineScreen,
                    externalLinkHandling = externalLinkHandling,
                    fileUpload = fileUpload,
                    fileDownload = fileDownload,
                    backButtonHandling = backButtonHandling,
                    nativeShare = nativeShare,
                    cameraPermission = cameraPermission,
                    micPermission = micPermission,
                    status = status,
                    createdAt = now,
                    updatedAt = now
                )
            } else {
                val existing = repository.getProjectById(id)
                existing?.copy(
                    appName = appName,
                    websiteUrl = websiteUrl,
                    websiteHtml = websiteHtml,
                    isBuiltInWebsite = isBuiltInWebsite,
                    packageId = packageId,
                    appDescription = appDescription,
                    iconUri = iconUri,
                    splashScreenUri = splashScreenUri,
                    themeColor = themeColor,
                    statusBarAppearance = statusBarAppearance,
                    pullToRefresh = pullToRefresh,
                    offlineScreen = offlineScreen,
                    externalLinkHandling = externalLinkHandling,
                    fileUpload = fileUpload,
                    fileDownload = fileDownload,
                    backButtonHandling = backButtonHandling,
                    nativeShare = nativeShare,
                    cameraPermission = cameraPermission,
                    micPermission = micPermission,
                    status = status,
                    updatedAt = now
                ) ?: ProjectEntity(
                    appName = appName,
                    websiteUrl = websiteUrl,
                    packageId = packageId,
                    appDescription = appDescription,
                    createdAt = now,
                    updatedAt = now
                )
            }

            val savedId = if (id == 0L) {
                repository.insertProject(project)
            } else {
                repository.updateProject(project)
                id
            }
            onComplete(savedId)
        }
    }

    fun deleteProject(project: ProjectEntity) {
        viewModelScope.launch {
            repository.deleteProject(project)
        }
    }

    fun deleteProjectById(id: Long) {
        viewModelScope.launch {
            repository.deleteProjectById(id)
        }
    }

    fun updateProjectStatus(id: Long, newStatus: String) {
        viewModelScope.launch {
            repository.getProjectById(id)?.let { proj ->
                repository.updateProject(proj.copy(status = newStatus, updatedAt = System.currentTimeMillis()))
            }
        }
    }
}
