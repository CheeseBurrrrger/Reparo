package com.example.reparo.di

import com.example.reparo.util.Constants
import com.google.firebase.Firebase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent  // ← Add this line
import io.github.jan.supabase.SupabaseClient
import javax.inject.Singleton
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

@Module
@InstallIn(SingletonComponent::class)  // ← Now it resolves!
object SupabaseModule {
    @Provides @Singleton
    fun provideSupabaseClient(): SupabaseClient = createSupabaseClient(
        supabaseUrl = Constants.SUPABASE_URL,
        supabaseKey = Constants.SUPABASE_ANON_KEY
    ) {
        install(Postgrest)
        install(Storage)
    }

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = Firebase.auth
}