package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "predictions")
data class PredictionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userName: String,
    val multiplier: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val hourString: String
)
