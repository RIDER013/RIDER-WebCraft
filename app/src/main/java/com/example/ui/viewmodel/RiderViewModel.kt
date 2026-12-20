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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import com.example.data.BuildApi

class RiderViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ProjectRepository

    val projects: StateFlow<List<ProjectEntity>>
    private val _buildMessage = MutableStateFlow("")
    private val activeBuilds = mutableSetOf<Long>()
    val buildMessage = _buildMessage.asStateFlow()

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


    fun generateApk(project: ProjectEntity) {
        if (!activeBuilds.add(project.id)) {
            _buildMessage.value = "A build is already running for this project. Check its status instead."
            return
        }
        viewModelScope.launch {
            try {
                val context = getApplication<Application>()
                val endpoint = context.getSharedPreferences("rider_webcraft_settings", Application.MODE_PRIVATE)
                    .getString("build_api_url", "").orEmpty()
                if (endpoint.isBlank()) {
                    _buildMessage.value = "Build service is not configured. Add the Worker URL in Settings first."
                    return@launch
                }
                _buildMessage.value = "Sending your app configuration to the secure build service..."
                val submission = BuildApi.submit(endpoint, project)
                repository.getProjectById(project.id)?.let {
                    repository.updateProject(it.copy(
                        status = "Building",
                        buildRequestId = submission.requestId,
                        buildDownloadUrl = "",
                        updatedAt = System.currentTimeMillis()
                    ))
                }
                _buildMessage.value = "Build request accepted. Your APK is being prepared."
                repeat(120) {
                    delay(5000)
                    val status = BuildApi.status(endpoint, submission.requestId)
                    when (status.status.lowercase()) {
                        "completed" -> {
                            if (status.downloadUrl.isNotBlank()) {
                                repository.getProjectById(project.id)?.let {
                                    repository.updateProject(it.copy(status = "Completed", buildDownloadUrl = status.downloadUrl, updatedAt = System.currentTimeMillis()))
                                }
                                _buildMessage.value = "APK build completed. Download the APK package from this project."
                            } else {
                                _buildMessage.value = "Build completed, but the download package is not available yet. Check status again shortly."
                            }
                            return@launch
                        }
                        "failed", "cancelled", "failure" -> {
                            repository.getProjectById(project.id)?.let {
                                repository.updateProject(it.copy(status = "Failed", updatedAt = System.currentTimeMillis()))
                            }
                            _buildMessage.value = "The build failed. Open the build log from the service to see the reason."
                            return@launch
                        }
                        else -> _buildMessage.value = "Build in progress. Please keep WebCraft open while it checks the result."
                    }
                }
                _buildMessage.value = "Build is still running. Use Check Status later to refresh."
            } catch (error: Exception) {
                _buildMessage.value = error.message ?: "Unable to submit the build request."
            } finally {
                activeBuilds.remove(project.id)
            }
        }
    }

    fun refreshBuildStatus(project: ProjectEntity) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val endpoint = context.getSharedPreferences("rider_webcraft_settings", Application.MODE_PRIVATE)
                .getString("build_api_url", "").orEmpty()
            if (endpoint.isBlank() || project.buildRequestId.isBlank()) {
                _buildMessage.value = "No build request is available to check."
                return@launch
            }
            try {
                val status = BuildApi.status(endpoint, project.buildRequestId)
                when (status.status.lowercase()) {
                    "completed" -> {
                        repository.getProjectById(project.id)?.let {
                            repository.updateProject(it.copy(status = "Completed", buildDownloadUrl = status.downloadUrl, updatedAt = System.currentTimeMillis()))
                        }
                        _buildMessage.value = if (status.downloadUrl.isNotBlank()) {
                            "Build completed. Download the APK package."
                        } else {
                            "Build completed, but the APK package is not available yet. Check status again shortly."
                        }
                    }
                    "failed", "cancelled", "failure" -> {
                        repository.getProjectById(project.id)?.let {
                            repository.updateProject(it.copy(status = "Failed", updatedAt = System.currentTimeMillis()))
                        }
                        _buildMessage.value = "The build failed. Check the build service logs."
                    }
                    else -> _buildMessage.value = "Build is still " + status.status + ". Check again shortly."
                }
            } catch (error: Exception) {
                _buildMessage.value = error.message ?: "Unable to check build status."
            }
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
