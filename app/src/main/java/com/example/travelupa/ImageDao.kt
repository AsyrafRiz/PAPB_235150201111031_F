package com.example.travelupa

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface ImageDao {

    @Insert
    suspend fun insert(image: ImageEntity): Long

    @Query("Select * FROM imageEntity WHERE id = :imageId")
    fun getImageById(imageId: Long): ImageEntity?

    @Query("SELECT * FROM ImageEntity WHERE tempatWisataId = :firestoreId")
    fun getImagesByTempatWisataId(firestoreId: String): List<ImageEntity>

    @Query("SELECT * FROM imageEntity")
    fun getAllImages(): Flow<List<ImageEntity>>

    @Delete
    fun delete(image: ImageEntity)
}