package com.emenziot.quickdo
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.security.SecureRandom

class HouseholdRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    suspend fun findHouseholdId(uid: String): String? =
        db.collection("households")
            .whereArrayContains("members", uid)
            .limit(1)
            .get().await()
            .documents.firstOrNull()?.id

    suspend fun createHousehold(uid: String): String {
        val ref = db.collection("households").document()
        ref.set(mapOf("members" to listOf(uid))).await()
        return ref.id
    }

    suspend fun createInvite(householdId: String, uid: String): String {
        val code = generateCode()
        db.collection("invites").document(code)
            .set(mapOf("householdId" to householdId, "createdBy" to uid))
            .await()
        return code
    }

    suspend fun joinWithCode(rawCode: String, uid: String): String {
        val code = rawCode.trim().uppercase()
        val invite = db.collection("invites").document(code).get().await()
        val householdId = invite.getString("householdId")
            ?: throw IllegalArgumentException("Invalid or expired invite code")

        db.collection("households").document(householdId)
            .update(
                mapOf(
                    "members" to FieldValue.arrayUnion(uid),
                    "joinCode" to code
                )
            ).await()

        runCatching { invite.reference.delete().await() } // best effort; the join already succeeded
        return householdId
    }

    private fun generateCode(length: Int = 8): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // no 0/O/1/I to avoid misreading
        val random = SecureRandom()
        return (1..length).map { chars[random.nextInt(chars.length)] }.joinToString("")
    }
}