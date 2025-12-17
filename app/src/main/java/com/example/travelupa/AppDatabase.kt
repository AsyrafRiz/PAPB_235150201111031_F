package com.example.travelupa

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Database(
    entities = [ImageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun imageDao(): ImageDao
}
sealed class UploadResult {
    data class Success(val tempatWisata: TempatWisata) : UploadResult()
    data class Failure(val exception: Exception) : UploadResult()
}
fun uploadImageToFirestore(
    firestore: FirebaseFirestore,
    context: Context,
    gambarUri: Uri,
    tempatWisata: TempatWisata,
    onResult: (UploadResult) -> Unit
) {
    val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "travelupa-database"
    ).build()

    val imageDao = db.imageDao()

    val localPath = saveImageLocally(context, gambarUri)

    CoroutineScope(Dispatchers.IO).launch {
        try {
            imageDao.insert(
                ImageEntity(localPath = localPath)
            )

            val updatedTempatWisata =
                tempatWisata.copy(gambarUriString = localPath)

            firestore.collection("tempat_wisata")
                .add(updatedTempatWisata)
                .addOnSuccessListener {
                    onResult(UploadResult.Success(updatedTempatWisata))
                }
                .addOnFailureListener { e ->
                    onResult(UploadResult.Failure(e))
                }

        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                onResult(UploadResult.Failure(e))
            }
        }
    }
}


fun saveImageLocally(context: Context, uri: Uri): String {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri)

        val file = File(
            context.filesDir,
            "image_${System.currentTimeMillis()}.jpg"
        )

        inputStream?.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        Log.d("ImageSave", "Image saved to: ${file.absolutePath}")
        file.absolutePath

    } catch (e: Exception) {
        Log.e("ImageSave", "Error saving image", e)
        throw e
    }
}
