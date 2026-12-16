package com.emenziot.quickdo
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class TodoItem(
    @DocumentId val id: String = "",
    val description: String = "",
    val createdBy: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Date? = null,
    val completed: Boolean = false,
    val completedBy: String? = null,
    val completedAt: Date? = null
)