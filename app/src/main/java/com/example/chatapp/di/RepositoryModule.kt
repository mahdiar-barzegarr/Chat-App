package com.example.chatapp.di

import com.example.chatapp.repository.ChatRepository
import com.example.chatapp.repository.DummyChatRepository
import com.example.chatapp.repository.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindChatRepository(impl: DummyChatRepository): ChatRepository
}