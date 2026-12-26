package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.search.BanglishSearchHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

class FirestoreSyncRepository(
    private val db: FirebaseFirestore,
    private val userId: String,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context, userId: String) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        userId = userId
    )

    private fun requireActiveUserId(): String {
        val current = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(current == userId && userId.isNotBlank()) {
            "Signed-in user changed; refusing cross-user Firestore access."
        }
        return userId
    }

    private fun userRoot(uid: String) = db.collection("users").document(uid)

    fun observeBookmarks(): Flow<List<BookmarkDoc>> = flow {
        val uid = requireActiveUserId()
        val path = "users/$uid/bookmarks"
        val query = userRoot(uid).collection("bookmarks")
        emitAllBookmarks(query, uid, path)
    }

    private suspend fun kotlinx.coroutines.flow.FlowCollector<List<BookmarkDoc>>.emitAllBookmarks(
        query: Query,
        uid: String,
        path: String
    ) {
        query.snapshots()
            .map { snap ->
                snap.toObjects(BookmarkDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
            .collect { emit(it) }
    }

    fun observeSavedQa(): Flow<List<SavedQaDoc>> = flow {
        val uid = requireActiveUserId()
        val path = "users/$uid/saved_qa"
        userRoot(uid).collection("saved_qa")
            .snapshots()
            .map { snap ->
                snap.toObjects(SavedQaDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
            .collect { emit(it) }
    }

    fun observePreferences(): Flow<UserPreferencesDoc?> = flow {
        val uid = requireActiveUserId()
        val path = "users/$uid/preferences/settings"
        userRoot(uid).collection("preferences").document("settings")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(UserPreferencesDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                } else {
                    null
                }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val exceptionToLog = firestoreError ?: (error as? Exception)
                if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(exceptionToLog, OperationType.GET, path)
                }
                throw error
            }
            .collect { emit(it) }
    }

    suspend fun savePreferences(darkTheme: Boolean, knowledgeSeedVersion: Int): Result<Unit> {
        var docPath = "users/$userId/preferences/settings"
        return try {
            val uid = requireActiveUserId()
            val ref = userRoot(uid).collection("preferences").document("settings")
            docPath = ref.path
            val safeVersion = knowledgeSeedVersion.coerceIn(0, 1000)
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "darkTheme" to darkTheme,
                        "knowledgeSeedVersion" to safeVersion,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "darkTheme" to darkTheme,
                        "knowledgeSeedVersion" to safeVersion,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setBookmark(
        topicId: String,
        titleBn: String,
        category: String,
        bookmarked: Boolean
    ): Result<Unit> {
        val safeId = sanitizeId(topicId)
        var docPath = "users/$userId/bookmarks/$safeId"
        return try {
            val uid = requireActiveUserId()
            require(safeId.isNotBlank()) { "Bookmark topicId cannot be blank" }
            val ref = userRoot(uid).collection("bookmarks").document(safeId)
            docPath = ref.path
            if (bookmarked) {
                val snap = ref.get().await()
                if (snap.exists()) {
                    ref.update(
                        mapOf(
                            "titleBn" to titleBn.take(300),
                            "category" to category.take(100),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    ref.set(
                        mapOf(
                            "userId" to uid,
                            "topicId" to safeId,
                            "titleBn" to titleBn.take(300),
                            "category" to category.take(100),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (bookmarked) OperationType.WRITE else OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addSavedQa(
        localRoomId: Long,
        question: String,
        answer: String,
        mode: String,
        subtitle: String
    ): Result<String> {
        var docPath = "users/$userId/saved_qa"
        return try {
            val uid = requireActiveUserId()
            val cleanQ = question.trim().ifBlank { "সংরক্ষিত নোট" }.take(2000)
            val cleanA = answer.trim().ifBlank { cleanQ }.take(100000)
            val cleanMode = normalizeSavedMode(mode)
            val cleanSub = subtitle.trim().take(500)
            val ref = userRoot(uid).collection("saved_qa").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "localRoomId" to localRoomId.coerceAtLeast(0L),
                "question" to cleanQ,
                "answer" to cleanA,
                "mode" to cleanMode,
                "subtitle" to cleanSub,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(ref.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedQa(docId: String): Result<Unit> {
        val safeId = sanitizeId(docId)
        var docPath = "users/$userId/saved_qa/$safeId"
        return try {
            val uid = requireActiveUserId()
            require(safeId.isNotBlank()) { "Saved QA document ID must not be blank" }
            val ref = userRoot(uid).collection("saved_qa").document(safeId)
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun getCachedResearch(cacheKey: String): Result<String?> {
        val docId = cacheDocId(cacheKey)
        var docPath = "users/$userId/research_cache/$docId"
        return try {
            val uid = requireActiveUserId()
            val ref = userRoot(uid).collection("research_cache").document(docId)
            docPath = ref.path
            val snap = ref.get().await()
            val payload = if (snap.exists()) snap.getString("payload") else null
            Result.success(payload?.takeIf { it.isNotBlank() })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docPath)
            Result.failure(e)
        }
    }

    suspend fun searchCachedResearch(query: String, topicTypeFilter: String? = null): Result<List<ResearchCacheDoc>> {
        val path = "users/$userId/research_cache"
        return try {
            val uid = requireActiveUserId()
            val terms = BanglishSearchHelper.expandSearchTerms(query)
            if (terms.isEmpty()) return Result.success(emptyList())
            val snap = userRoot(uid).collection("research_cache").get().await()
            val docs = snap.toObjects(
                ResearchCacheDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).filter { doc ->
                val typeOk = topicTypeFilter == null || doc.topicType == topicTypeFilter
                val hay = "${doc.title} ${doc.searchText} ${doc.cacheKey} ${doc.payload}".lowercase()
                typeOk && BanglishSearchHelper.matches(hay, terms)
            }
            Result.success(docs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchAllResearchCache(): Result<List<ResearchCacheDoc>> {
        val path = "users/$userId/research_cache"
        return try {
            val uid = requireActiveUserId()
            val snap = userRoot(uid).collection("research_cache").get().await()
            val docs = snap.toObjects(
                ResearchCacheDoc::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            Result.success(docs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun upsertResearchCache(
        cacheKey: String,
        topicType: String,
        title: String,
        searchText: String,
        payload: String
    ): Result<Unit> {
        val docId = cacheDocId(cacheKey)
        var docPath = "users/$userId/research_cache/$docId"
        return try {
            val uid = requireActiveUserId()
            val cleanKey = cacheKey.trim().take(500)
            val cleanPayload = payload.trim().take(245000)
            require(cleanKey.isNotEmpty() && cleanPayload.isNotEmpty()) {
                "Cache key and payload must not be empty"
            }
            val cleanType = normalizeTopicType(topicType)
            val cleanTitle = title.trim().take(500)
            val cleanSearch = searchText.trim().lowercase().take(2000)

            val ref = userRoot(uid).collection("research_cache").document(docId)
            docPath = ref.path
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "topicType" to cleanType,
                        "title" to cleanTitle,
                        "searchText" to cleanSearch,
                        "payload" to cleanPayload,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "cacheKey" to cleanKey,
                        "topicType" to cleanType,
                        "title" to cleanTitle,
                        "searchText" to cleanSearch,
                        "payload" to cleanPayload,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedInitialKnowledgeIfNeeded(
        targetVersion: Int,
        entries: List<KnowledgeSeedEntry>
    ): Result<Int> {
        val prefPath = "users/$userId/preferences/settings"
        return try {
            val uid = requireActiveUserId()
            val prefRef = userRoot(uid).collection("preferences").document("settings")
            val prefSnap = prefRef.get().await()
            val currentSeedVersion = (prefSnap.getLong("knowledgeSeedVersion") ?: 0L).toInt()
            if (currentSeedVersion >= targetVersion) {
                return Result.success(0)
            }

            val existingSnap = userRoot(uid).collection("research_cache").get().await()
            val existingIds = existingSnap.documents.map { it.id }.toHashSet()

            val batch = db.batch()
            var opsCount = 0
            entries.forEach { entry ->
                val docId = cacheDocId(entry.cacheKey)
                val ref = userRoot(uid).collection("research_cache").document(docId)
                val cleanPayload = entry.payload.trim().take(245000)
                if (cleanPayload.isNotEmpty() && opsCount < 450) {
                    if (docId in existingIds) {
                        batch.update(
                            ref,
                            mapOf(
                                "topicType" to normalizeTopicType(entry.topicType),
                                "title" to entry.title.take(500),
                                "searchText" to entry.searchText.lowercase().take(2000),
                                "payload" to cleanPayload,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    } else {
                        batch.set(
                            ref,
                            mapOf(
                                "userId" to uid,
                                "cacheKey" to entry.cacheKey.take(500),
                                "topicType" to normalizeTopicType(entry.topicType),
                                "title" to entry.title.take(500),
                                "searchText" to entry.searchText.lowercase().take(2000),
                                "payload" to cleanPayload,
                                "createdAt" to FieldValue.serverTimestamp(),
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                    opsCount++
                }
            }

            val existingDark = prefSnap.getBoolean("darkTheme") ?: true
            if (prefSnap.exists()) {
                batch.update(
                    prefRef,
                    mapOf(
                        "darkTheme" to existingDark,
                        "knowledgeSeedVersion" to targetVersion.coerceIn(0, 1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    prefRef,
                    mapOf(
                        "userId" to uid,
                        "darkTheme" to existingDark,
                        "knowledgeSeedVersion" to targetVersion.coerceIn(0, 1000),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(opsCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, prefPath)
            Result.failure(e)
        }
    }

    companion object {
        private val VALID_MODES = setOf(
            "QA", "TAFSIR", "HADITH", "SCRIPTURE", "SEERAH", "DIALOGUE", "ANALYSIS", "ALLREL"
        )
        private val VALID_TOPIC_TYPES = setOf(
            "ALL_RELIGIONS", "TAFSIR", "HADITH", "SCRIPTURE", "TOPIC", "SEERAH", "QA", "DIALOGUE", "OTHER"
        )

        fun normalizeSavedMode(raw: String): String {
            val upper = raw.trim().uppercase()
            return if (upper in VALID_MODES) upper else "QA"
        }

        fun normalizeTopicType(raw: String): String {
            val upper = raw.trim().uppercase()
            return if (upper in VALID_TOPIC_TYPES) upper else "OTHER"
        }

        fun sanitizeId(raw: String): String =
            raw.trim().replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)

        fun cacheDocId(cacheKey: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
                .digest(cacheKey.trim().toByteArray(Charsets.UTF_8))
            val hex = digest.joinToString("") { "%02x".format(it) }
            return "rc_${hex.take(48)}"
        }
    }
}
