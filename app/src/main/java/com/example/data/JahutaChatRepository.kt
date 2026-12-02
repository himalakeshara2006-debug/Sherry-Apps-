package com.example.data

import android.content.Context
import com.example.R
import com.example.model.ChatConversation
import com.example.model.ChatMessage
import com.example.model.PublicUserSummary
import com.example.model.UserRole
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

class JahutaChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun deterministicChatId(uid1: String, uid2: String): String {
        return listOf(uid1.trim(), uid2.trim()).sorted().joinToString("_")
    }

    suspend fun syncPublicUser(
        userId: String,
        displayName: String,
        role: UserRole,
        photoUrl: String?,
        groupName: String?
    ): Result<Unit> {
        val docPath = "publicUsers/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch" }
            val cleanName = displayName.trim().take(60).ifEmpty { "Jahuta Member" }
            val cleanPhoto = photoUrl?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val cleanGroup = groupName?.trim()?.take(100)?.takeIf { it.isNotEmpty() }

            val docRef = db.collection("publicUsers").document(uid)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val payload = buildMap<String, Any> {
                    put("userId", uid)
                    put("displayName", cleanName)
                    put("role", role.name)
                    if (cleanPhoto != null) put("photoUrl", cleanPhoto)
                    if (cleanGroup != null) put("groupName", cleanGroup)
                    put("visibility", "PUBLIC")
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.set(payload).await()
            } else {
                val updates = buildMap<String, Any> {
                    put("displayName", cleanName)
                    put("role", role.name)
                    if (cleanPhoto != null) put("photoUrl", cleanPhoto)
                    put("groupName", cleanGroup ?: "")
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observePublicUsers(currentUserId: String): Flow<List<PublicUserSummary>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "publicUsers"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PublicUserSummary::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.displayName.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeChatsForUser(currentUserId: String): Flow<List<ChatConversation>> = flow {
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantIds", currentUserId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatConversation::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.lastMessageAt ?: it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(chatId: String, currentUserId: String): Flow<List<ChatMessage>> = flow {
        require(chatId.isNotBlank()) { "Chat ID cannot be blank" }
        require(currentUserId.isNotBlank()) { "Authenticated UID required" }
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("participantIds", currentUserId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == currentUserId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun openOrCreateChat(
        myName: String,
        myPhoto: String?,
        myGroup: String?,
        peerUid: String,
        peerName: String,
        peerPhoto: String?,
        peerGroup: String?
    ): Result<String> {
        var docPath = "chats"
        return try {
            val myUid = requireUserId()
            val cleanPeerUid = peerUid.trim()
            require(cleanPeerUid.isNotEmpty() && cleanPeerUid != myUid) {
                "Invalid recipient for chat"
            }
            val chatId = deterministicChatId(myUid, cleanPeerUid)
            val docRef = db.collection("chats").document(chatId)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.success(chatId)
            }

            val sortedIds = listOf(myUid, cleanPeerUid).sorted()
            val firstIsMe = sortedIds[0] == myUid
            val p1Id = sortedIds[0]
            val p2Id = sortedIds[1]
            val p1Name = (if (firstIsMe) myName else peerName).trim().take(60).ifEmpty { "Jahuta Member" }
            val p2Name = (if (firstIsMe) peerName else myName).trim().take(60).ifEmpty { "Jahuta Member" }
            val p1Photo = (if (firstIsMe) myPhoto else peerPhoto)?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val p2Photo = (if (firstIsMe) peerPhoto else myPhoto)?.trim()?.take(500)?.takeIf { it.isNotEmpty() }
            val p1Group = (if (firstIsMe) myGroup else peerGroup)?.trim()?.take(100)?.takeIf { it.isNotEmpty() }
            val p2Group = (if (firstIsMe) peerGroup else myGroup)?.trim()?.take(100)?.takeIf { it.isNotEmpty() }

            val payload = buildMap<String, Any> {
                put("participantIds", sortedIds)
                put("participant1Id", p1Id)
                put("participant1Name", p1Name)
                if (p1Photo != null) put("participant1Photo", p1Photo)
                if (p1Group != null) put("participant1Group", p1Group)
                put("participant2Id", p2Id)
                put("participant2Name", p2Name)
                if (p2Photo != null) put("participant2Photo", p2Photo)
                if (p2Group != null) put("participant2Group", p2Group)
                put("lastMessage", "")
                put("lastSenderId", "")
                put("lastMessageAt", FieldValue.serverTimestamp())
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.set(payload).await()
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chatId: String,
        participantIds: List<String>,
        senderName: String,
        text: String
    ): Result<Unit> {
        var docPath = "chats/$chatId/messages"
        return try {
            val uid = requireUserId()
            require(chatId.isNotBlank()) { "Chat ID cannot be blank" }
            require(participantIds.size == 2 && uid in participantIds) { "Invalid chat participants" }
            val cleanText = text.trim().take(1000)
            require(cleanText.isNotEmpty()) { "Message cannot be empty" }
            val cleanSenderName = senderName.trim().take(60).ifEmpty { "Jahuta Member" }

            val chatRef = db.collection("chats").document(chatId)
            val msgRef = chatRef.collection("messages").document()
            docPath = msgRef.path

            val batch = db.batch()
            batch.set(
                msgRef,
                mapOf(
                    "chatId" to chatId,
                    "participantIds" to participantIds,
                    "senderId" to uid,
                    "senderName" to cleanSenderName,
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                chatRef,
                mapOf(
                    "lastMessage" to cleanText.take(500),
                    "lastSenderId" to uid,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }
}
