package com.example.prak8

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class AddWatermarkWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            val inputFileName = inputData.getString("COMPRESSED_FILE_NAME") ?: return Result.failure()

            for (i in 1..100) {
                delay(25)
                setProgress(workDataOf("PROGRESS" to i))
            }

            val outputData = workDataOf(
                "WATERMARKED_FILE_NAME" to "watermarked_${inputFileName}"
            )
            Result.success(outputData)
        } catch (e: Exception) {
            Result.failure()
        }
    }
}