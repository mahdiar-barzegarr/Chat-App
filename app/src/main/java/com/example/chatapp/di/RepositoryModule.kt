package com.example.chatapp.di

import com.example.chatapp.repository.ChatRepository
import com.example.chatapp.repository.DummyChatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindChatRepository(impl: DummyChatRepository): ChatRepository
}