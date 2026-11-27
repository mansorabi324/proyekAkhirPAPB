package com.example.satuhati.data.remote.service

import com.example.satuhati.domain.model.AncSchedule
import com.example.satuhati.domain.model.HusbandChecklistItem
import com.example.satuhati.domain.model.VisitType
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreScheduleService(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private fun coupleDocument(coupleId: String) =
        firestore.collection("couples").document(coupleId)

    private fun schedulesCollection(coupleId: String) =
        coupleDocument(coupleId).collection("schedules")

    suspend fun saveSchedule(schedule: AncSchedule) {
        schedulesCollection(schedule.coupleId)
            .document(schedule.id)
            .set(schedule.toFirestoreMap())
            .await()
    }

    suspend fun getScheduleById(coupleId: String, scheduleId: String): AncSchedule? {
        val doc = schedulesCollection(coupleId).document(scheduleId).get().await()
        if (!doc.exists()) return null
        return doc.toAncSchedule(coupleId)
    }

    suspend fun seedDefaultSchedulesIfNeeded(coupleId: String, defaults: List<AncSchedule>) {
        val coupleDoc = coupleDocument(coupleId).get().await()
        if (coupleDoc.getBoolean("defaultSchedulesSeeded") == true) {
            return
        }

        val existing = schedulesCollection(coupleId).limit(1).get().await()
        if (!existing.isEmpty) {
            coupleDocument(coupleId)
                .set(mapOf("defaultSchedulesSeeded" to true), SetOptions.merge())
                .await()
            return
        }

        val batch = firestore.batch()
        defaults.forEach { schedule ->
            val ref = schedulesCollection(coupleId).document(schedule.id)
            batch.set(ref, schedule.toFirestoreMap())
        }
        batch.set(
            coupleDocument(coupleId),
            mapOf("defaultSchedulesSeeded" to true),
            SetOptions.merge()
        )
        batch.commit().await()
    }

    suspend fun updateCompletion(coupleId: String, scheduleId: String, isCompleted: Boolean) {
        schedulesCollection(coupleId).document(scheduleId).update("isCompleted", isCompleted).await()
    }

    suspend fun updateChecklist(coupleId: String, scheduleId: String, checklist: List<HusbandChecklistItem>) {
        val checklistMapList = checklist.map { item ->
            mapOf(
                "id" to item.id,
                "title" to item.title,
                "isChecked" to item.isChecked
            )
        }
        schedulesCollection(coupleId).document(scheduleId).update("husbandChecklist", checklistMapList).await()
    }

    suspend fun deleteSchedule(coupleId: String, scheduleId: String) {
        schedulesCollection(coupleId).document(scheduleId).delete().await()
    }

    fun observeSchedules(coupleId: String): Flow<List<AncSchedule>> = callbackFlow {
        val listener: ListenerRegistration = schedulesCollection(coupleId)
            .orderBy("dateEpochMillis", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val schedules = snapshot.documents.map { doc ->
                        doc.toAncSchedule(coupleId)
                    }
                    trySend(schedules)
                } else {
                    trySend(emptyList())
                }
            }
        awaitClose { listener.remove() }
    }

    private fun AncSchedule.toFirestoreMap(): Map<String, Any> {
        val checklistMapList = husbandChecklist.map { item ->
            mapOf(
                "id" to item.id,
                "title" to item.title,
                "isChecked" to item.isChecked
            )
        }

        return hashMapOf(
            "id" to id,
            "coupleId" to coupleId,
            "visitType" to visitType.name,
            "title" to title,
            "dateEpochMillis" to dateEpochMillis,
            "location" to location,
            "doctorOrMidwife" to doctorOrMidwife,
            "notes" to notes,
            "isCompleted" to isCompleted,
            "husbandChecklist" to checklistMapList,
            "createdAtEpochMillis" to createdAtEpochMillis
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun DocumentSnapshot.toAncSchedule(fallbackCoupleId: String): AncSchedule {
        val rawChecklist = get("husbandChecklist") as? List<Map<String, Any>> ?: emptyList()
        val checklistItems = rawChecklist.map { itemMap ->
            HusbandChecklistItem(
                id = itemMap["id"] as? String ?: "",
                title = itemMap["title"] as? String ?: "",
                isChecked = itemMap["isChecked"] as? Boolean ?: false
            )
        }

        val visitTypeName = getString("visitType") ?: VisitType.K1.name
        val vType = try {
            VisitType.valueOf(visitTypeName)
        } catch (_: Exception) {
            VisitType.K1
        }

        return AncSchedule(
            id = getString("id") ?: id,
            coupleId = getString("coupleId") ?: fallbackCoupleId,
            visitType = vType,
            title = getString("title") ?: "",
            dateEpochMillis = getLong("dateEpochMillis") ?: System.currentTimeMillis(),
            location = getString("location") ?: "",
            doctorOrMidwife = getString("doctorOrMidwife") ?: "",
            notes = getString("notes") ?: "",
            isCompleted = getBoolean("isCompleted") ?: false,
            husbandChecklist = checklistItems,
            createdAtEpochMillis = getLong("createdAtEpochMillis") ?: System.currentTimeMillis()
        )
    }
}
