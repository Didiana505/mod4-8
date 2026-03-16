package com.example.prak8

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class CompressPhotoWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            for (i in 1..100) {
                delay(30)
                setProgress(workDataOf("PROGRESS" to i))
            }

            val outputData = workDataOf(
                "COMPRESSED_FILE_NAME" to "compressed_photo_${System.currentTimeMillis()}.jpg"
            )
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure()
        }
    }
}