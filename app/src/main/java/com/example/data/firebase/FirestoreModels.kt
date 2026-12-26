package com.example.data.firebase

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserPreferencesDoc(
    val userId: String = "",
    val darkTheme: Boolean = true,
    val knowledgeSeedVersion: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicId: String = "",
    val titleBn: String = "",
    val category: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedQaDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val localRoomId: Long = 0L,
    val question: String = "",
    val answer: String = "",
    val mode: String = "QA",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ResearchCacheDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val cacheKey: String = "",
    val topicType: String = "OTHER",
    val title: String = "",
    val searchText: String = "",
    val payload: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class KnowledgeSeedEntry(
    val cacheKey: String,
    val topicType: String,
    val title: String,
    val searchText: String,
    val payload: String
)
