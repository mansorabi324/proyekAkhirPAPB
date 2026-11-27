package com.example.satuhati.data.repository

import com.example.satuhati.core.common.Resource
import com.example.satuhati.data.remote.service.FirestoreNoteService
import com.example.satuhati.domain.model.PregnancyNote
import com.example.satuhati.domain.repository.INoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class NoteRepositoryImpl(
    private val firestoreService: FirestoreNoteService
) : INoteRepository {

    override fun getNotes(coupleId: String): Flow<List<PregnancyNote>> {
        return firestoreService.observeNotes(coupleId)
    }

    override fun addNote(note: PregnancyNote): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            firestoreService.saveNote(note)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal menyimpan catatan."))
        }
    }

    override fun markNotesAsRead(coupleId: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            firestoreService.markAllNotesAsRead(coupleId)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal memperbarui status terbaca."))
        }
    }

    override fun respondToNote(
        coupleId: String,
        noteId: String,
        response: String
    ): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading)
        try {
            firestoreService.respondToNote(coupleId, noteId, response)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Gagal mengirimkan tanggapan."))
        }
    }
}
