package com.example.prak8

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class UploadPhotoWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val fileName = inputData.getString("WATERMARKED_FILE_NAME") ?: return Result.failure()


            for (i in 1..100) {
                delay(20)
                setProgress(workDataOf("PROGRESS" to i))
            }

            val outputData = workDataOf(
                "UPLOADED_FILE_URL" to "https://cloud.example.com/uploaded_${fileName}",
                "FINAL_MESSAGE" to "Готово! Фото загружено"
            )
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure()
        }
    }
}