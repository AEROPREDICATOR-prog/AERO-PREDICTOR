package com.example.data.database

import kotlinx.coroutines.flow.Flow

class PredictionRepository(private val predictionDao: PredictionDao) {
    val allPredictions: Flow<List<PredictionEntity>> = predictionDao.getAllPredictions()

    suspend fun insert(prediction: PredictionEntity) {
        predictionDao.insertPrediction(prediction)
    }

    suspend fun clearAll() {
        predictionDao.clearHistory()
    }
}
