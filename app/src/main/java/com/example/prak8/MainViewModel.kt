package com.example.prak8

import androidx.work.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val workManager = WorkManager.getInstance(application)

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState

    private val uniqueWorkName = "photo_processing_chain"

    fun startProcessing() {
        _uiState.value = UiState(
            isLoading = true,
            currentStep = "Сжимаем фото...",
            progress = 0
        )

        val compressRequest = OneTimeWorkRequestBuilder<CompressPhotoWorker>()
            .addTag("compress_worker")
            .build()

        val watermarkRequest = OneTimeWorkRequestBuilder<AddWatermarkWorker>()
            .addTag("watermark_worker")
            .build()

        val uploadRequest = OneTimeWorkRequestBuilder<UploadPhotoWorker>()
            .addTag("upload_worker")
            .build()

        workManager
            .beginUniqueWork(
                uniqueWorkName,
                ExistingWorkPolicy.REPLACE,
                compressRequest
            )
            .then(watermarkRequest)
            .then(uploadRequest)
            .enqueue()

        observeUniqueWork()
    }

    private fun observeUniqueWork() {
        workManager.getWorkInfosForUniqueWorkLiveData(uniqueWorkName)
            .observeForever { workInfos ->
                if (workInfos.isNullOrEmpty()) return@observeForever

                viewModelScope.launch {
                    processWorkInfos(workInfos)
                }
            }
    }

    private suspend fun processWorkInfos(workInfos: List<WorkInfo>) {
        val anyFailedOrCancelled = workInfos.any { info ->
            info.state == WorkInfo.State.FAILED || info.state == WorkInfo.State.CANCELLED
        }

        if (anyFailedOrCancelled) {
            _uiState.value = UiState(
                isLoading = false,
                errorMessage = "Ошибка: обработка прервана."
            )
            return
        }

        workInfos.forEach { info ->
            when {
                info.tags.contains("compress_worker") && info.state == WorkInfo.State.RUNNING -> {
                    val progress = info.progress.getInt("PROGRESS", 0)
                    _uiState.value = _uiState.value.copy(
                        currentStep = "Сжимаем фото...",
                        progress = progress
                    )
                }
                info.tags.contains("watermark_worker") && info.state == WorkInfo.State.RUNNING -> {
                    val progress = info.progress.getInt("PROGRESS", 0)
                    _uiState.value = _uiState.value.copy(
                        currentStep = "Добавляем водяной знак...",
                        progress = progress
                    )
                }
                info.tags.contains("upload_worker") && info.state == WorkInfo.State.RUNNING -> {
                    val progress = info.progress.getInt("PROGRESS", 0)
                    _uiState.value = _uiState.value.copy(
                        currentStep = "Загружаем...",
                        progress = progress
                    )
                }
            }
        }

        val uploadInfo = workInfos.find { it.tags.contains("upload_worker") && it.state == WorkInfo.State.SUCCEEDED }
        if (uploadInfo != null) {
            val finalUrl = uploadInfo.outputData.getString("UPLOADED_FILE_URL")
                ?: "https://cloud.example.com/unknown.jpg"

            _uiState.value = UiState(
                isLoading = false,
                resultMessage = "Готово! Фото загружено\nСсылка: $finalUrl"
            )
        }
    }

    fun cancelWork() {
        workManager.cancelUniqueWork(uniqueWorkName)
        _uiState.value = UiState(
            isLoading = false,
            errorMessage = "Работа отменена"
        )
    }

    data class UiState(
        val isLoading: Boolean = false,
        val currentStep: String = "",
        val progress: Int = 0,
        val resultMessage: String? = null,
        val errorMessage: String? = null
    )
}