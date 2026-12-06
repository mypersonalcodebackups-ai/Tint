package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.example.model.CreationDraft
import com.example.model.PublicCreationDoc
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class CreatorRepository(
  private val db: FirebaseFirestore,
  private val auth: FirebaseAuth = Firebase.auth,
) {
  constructor(context: Context) : this(
    FirebaseFirestore.getInstance(
      context.applicationContext.getString(R.string.firestore_database_id)
    )
  )

  private fun requireUserId(): String {
    return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
      ?: throw IllegalStateException("Please sign in with Google before accessing Tint Cloud.")
  }

  fun observePublicCreations(): Flow<List<PublicCreationDoc>> = flow {
    val uid = requireUserId()
    val path = "public_creations"
    emitAll(
      db.collection(path)
        .whereEqualTo("visibility", "public")
        .snapshots()
        .map { snapshot ->
          snapshot
            .toObjects(PublicCreationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
        }
        .catch { error ->
          val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
          if (firestoreError == null && error is CancellationException) throw error
          val exceptionToLog = firestoreError ?: (error as? Exception)
          if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, OperationType.LIST, path)
          }
          throw error
        }
    )
  }

  suspend fun ensureUserProfile(displayName: String, avatarIndex: Int): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val existing = docRef.get().await()
      if (!existing.exists()) {
        val safeName = displayName.trim().ifBlank { "Tint Creator" }.take(40)
        val payload = mapOf(
          "userId" to uid,
          "displayName" to safeName,
          "avatarIndex" to avatarIndex.coerceIn(0, 5),
          "createdAt" to FieldValue.serverTimestamp(),
          "updatedAt" to FieldValue.serverTimestamp(),
        )
        docRef.set(payload).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.WRITE, docPath)
      Result.failure(e)
    }
  }

  suspend fun updateCloudProfile(displayName: String, avatarIndex: Int): Result<Unit> {
    var docPath = "users/unknown"
    return try {
      val uid = requireUserId()
      val docRef = db.collection("users").document(uid)
      docPath = docRef.path
      val safeName = displayName.trim().ifBlank { "Tint Creator" }.take(40)
      val snap = docRef.get().await()
      if (snap.exists()) {
        docRef.update(
          mapOf(
            "displayName" to safeName,
            "avatarIndex" to avatarIndex.coerceIn(0, 5),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      } else {
        docRef.set(
          mapOf(
            "userId" to uid,
            "displayName" to safeName,
            "avatarIndex" to avatarIndex.coerceIn(0, 5),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
          )
        ).await()
      }
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun publishCreation(draft: CreationDraft, creatorName: String): Result<String> {
    var docPath = "public_creations"
    return try {
      val uid = requireUserId()
      val cleanName = draft.name.trim()
      require(cleanName.length in 2..50) { "Name must be between 2 and 50 characters." }
      val cleanDesc = draft.description.trim().take(240)
      val cleanCreator = creatorName.trim().ifBlank { "Tint Creator" }.take(40)
      val cleanSample = draft.fontSampleText.trim().take(140)
      val cleanBase64 = draft.imageBase64?.takeIf { it.length <= 220_000 }

      val docRef = db.collection("public_creations").document()
      docPath = docRef.path

      val rawPayload = mutableMapOf<String, Any?>(
        "creatorId" to uid,
        "creatorName" to cleanCreator,
        "visibility" to "public",
        "itemType" to draft.itemType.name,
        "name" to cleanName,
        "description" to cleanDesc,
        "colorCategory" to draft.colorCategory.name,
        "styleCategory" to draft.styleCategory.name,
        "artPreset" to draft.artPreset.name,
        "accentColorHex" to draft.accentColorHex,
        "bgColorHex" to draft.bgColorHex,
        "darkPalette" to draft.darkPalette,
        "iconRadiusDp" to draft.iconRadiusDp.coerceIn(4, 28).toLong(),
        "fontLanguage" to draft.fontLanguage.name,
        "fontResKey" to draft.fontResKey.ifBlank { "playfair_display" }.take(50),
        "fontSampleText" to cleanSample,
        "imageBase64" to cleanBase64,
        "downloadsCount" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
      )
      @Suppress("UNCHECKED_CAST")
      val payload = rawPayload.filterValues { it != null } as Map<String, Any>

      docRef.set(payload).await()
      Result.success(docRef.id)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.CREATE, docPath)
      Result.failure(e)
    }
  }

  suspend fun deleteCreation(creationId: String): Result<Unit> {
    var docPath = "public_creations/$creationId"
    return try {
      requireUserId()
      require(creationId.isNotBlank()) { "Creation ID is required." }
      val docRef = db.collection("public_creations").document(creationId)
      docPath = docRef.path
      docRef.delete().await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      handleFirestoreError(e, OperationType.DELETE, docPath)
      Result.failure(e)
    }
  }

  suspend fun incrementDownloadCount(creationId: String): Result<Unit> {
    var docPath = "public_creations/$creationId"
    return try {
      requireUserId()
      if (creationId.isBlank()) return Result.success(Unit)
      val docRef = db.collection("public_creations").document(creationId)
      docPath = docRef.path
      docRef.update("downloadsCount", FieldValue.increment(1L)).await()
      Result.success(Unit)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w("CreatorRepo", "Skipping download count increment: ${e.message}")
      handleFirestoreError(e, OperationType.UPDATE, docPath)
      Result.failure(e)
    }
  }
}
