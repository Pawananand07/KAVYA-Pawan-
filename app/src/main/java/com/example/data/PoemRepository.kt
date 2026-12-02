package com.example.data

import android.content.Context
import com.example.R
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

class PoemRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        }
        return uid
    }

    private fun poemsCollection(userId: String) =
        db.collection("users").document(userId).collection("poems")

    fun observePoems(userId: String): Flow<List<Poem>> = flow {
        require(userId.isNotBlank()) { "User ID must not be blank." }
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user does not match requested poem library." }
        val path = "users/$userId/poems"

        emitAll(
            poemsCollection(userId)
                .snapshots()
                .map { snapshot ->
                    snapshot
                        .toObjects(Poem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun addPoem(
        userId: String,
        title: String,
        content: String,
        authorName: String,
        category: PoemCategory,
        background: PoemBackground
    ): Result<String> {
        var docPath = "users/$userId/poems"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }

            val cleanTitle = title.trim()
            val cleanContent = content.trim()
            val cleanAuthor = authorName.trim()

            require(cleanTitle.length in 1..MAX_TITLE_LENGTH) {
                "शीर्षक 1 से $MAX_TITLE_LENGTH अक्षरों के बीच होना चाहिए।"
            }
            require(cleanContent.length in 1..MAX_CONTENT_LENGTH) {
                "कविता 1 से $MAX_CONTENT_LENGTH अक्षरों के बीच होनी चाहिए।"
            }
            require(cleanAuthor.length in 1..MAX_AUTHOR_LENGTH) {
                "रचनाकार का नाम 1 से $MAX_AUTHOR_LENGTH अक्षरों के बीच होना चाहिए।"
            }

            val docRef = poemsCollection(userId).document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "title" to cleanTitle,
                "content" to cleanContent,
                "authorName" to cleanAuthor,
                "category" to category.key,
                "backgroundTheme" to background.key,
                "favorite" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updatePoem(
        userId: String,
        poemId: String,
        title: String,
        content: String,
        authorName: String,
        category: PoemCategory,
        background: PoemBackground
    ): Result<Unit> {
        var docPath = "users/$userId/poems/$poemId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(poemId.isNotBlank()) { "Poem ID must not be blank for update." }

            val cleanTitle = title.trim()
            val cleanContent = content.trim()
            val cleanAuthor = authorName.trim()

            require(cleanTitle.length in 1..MAX_TITLE_LENGTH) {
                "शीर्षक 1 से $MAX_TITLE_LENGTH अक्षरों के बीच होना चाहिए।"
            }
            require(cleanContent.length in 1..MAX_CONTENT_LENGTH) {
                "कविता 1 से $MAX_CONTENT_LENGTH अक्षरों के बीच होनी चाहिए।"
            }
            require(cleanAuthor.length in 1..MAX_AUTHOR_LENGTH) {
                "रचनाकार का नाम 1 से $MAX_AUTHOR_LENGTH अक्षरों के बीच होना चाहिए।"
            }

            val docRef = poemsCollection(userId).document(poemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "title" to cleanTitle,
                    "content" to cleanContent,
                    "authorName" to cleanAuthor,
                    "category" to category.key,
                    "backgroundTheme" to background.key,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleFavorite(
        userId: String,
        poemId: String,
        favorite: Boolean
    ): Result<Unit> {
        var docPath = "users/$userId/poems/$poemId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user write." }
            require(poemId.isNotBlank()) { "Poem ID must not be blank." }

            val docRef = poemsCollection(userId).document(poemId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "favorite" to favorite,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePoem(userId: String, poemId: String): Result<Unit> {
        var docPath = "users/$userId/poems/$poemId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user changed; refusing cross-user delete." }
            require(poemId.isNotBlank()) { "Poem ID must not be blank." }

            val docRef = poemsCollection(userId).document(poemId)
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

    companion object {
        const val MAX_TITLE_LENGTH = 150
        const val MAX_CONTENT_LENGTH = 15000
        const val MAX_AUTHOR_LENGTH = 80
    }
}
