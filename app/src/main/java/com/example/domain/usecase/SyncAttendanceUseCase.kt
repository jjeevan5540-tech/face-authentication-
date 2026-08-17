package com.example.domain.usecase

import com.example.data.repository.FaceAuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SyncAttendanceUseCase(private val repository: FaceAuthRepository) {

    suspend operator fun invoke(backendUrl: String = ""): Int = withContext(Dispatchers.IO) {
        repository.syncOfflineLogs(backendUrl)
    }
}
