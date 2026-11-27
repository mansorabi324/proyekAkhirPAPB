package com.example.satuhati.core.di

import android.content.Context
import com.example.satuhati.data.local.AuthPreferencesDataStore
import com.example.satuhati.data.remote.service.FirebaseAuthService
import com.example.satuhati.data.remote.service.FirestoreCoupleService
import com.example.satuhati.data.remote.service.FirestoreLearningService
import com.example.satuhati.data.remote.service.FirestoreNoteService
import com.example.satuhati.data.remote.service.FirestoreScheduleService
import com.example.satuhati.data.repository.AuthRepositoryImpl
import com.example.satuhati.data.repository.LearningRepositoryImpl
import com.example.satuhati.data.repository.NoteRepositoryImpl
import com.example.satuhati.data.repository.ScheduleRepositoryImpl
import com.example.satuhati.domain.repository.IAuthRepository
import com.example.satuhati.domain.repository.ILearningRepository
import com.example.satuhati.domain.repository.INoteRepository
import com.example.satuhati.domain.repository.IScheduleRepository

class AppContainer(context: Context) {

    val authPreferencesDataStore: AuthPreferencesDataStore by lazy {
        AuthPreferencesDataStore(context.applicationContext)
    }

    val firebaseAuthService: FirebaseAuthService by lazy {
        FirebaseAuthService()
    }

    val firestoreCoupleService: FirestoreCoupleService by lazy {
        FirestoreCoupleService()
    }

    val firestoreNoteService: FirestoreNoteService by lazy {
        FirestoreNoteService()
    }

    val firestoreScheduleService: FirestoreScheduleService by lazy {
        FirestoreScheduleService()
    }

    val firestoreLearningService: FirestoreLearningService by lazy {
        FirestoreLearningService()
    }

    val authRepository: IAuthRepository by lazy {
        AuthRepositoryImpl(
            authService = firebaseAuthService,
            firestoreService = firestoreCoupleService,
            authPreferencesDataStore = authPreferencesDataStore
        )
    }

    val noteRepository: INoteRepository by lazy {
        NoteRepositoryImpl(
            firestoreService = firestoreNoteService
        )
    }

    val learningRepository: ILearningRepository by lazy {
        LearningRepositoryImpl(
            authService = firebaseAuthService,
            firestoreLearningService = firestoreLearningService,
            firestoreCoupleService = firestoreCoupleService
        )
    }

    val scheduleRepository: IScheduleRepository by lazy {
        ScheduleRepositoryImpl(
            firestoreService = firestoreScheduleService
        )
    }
}
