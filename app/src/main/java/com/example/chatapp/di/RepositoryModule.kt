package com.example.chatapp.di

import com.example.chatapp.repository.ChatRepository
import com.example.chatapp.repository.DummyChatRepository
import com.example.chatapp.repository.DummyProfileRepository
import com.example.chatapp.repository.ProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    abstract fun bindChatRepository(impl: DummyChatRepository): ChatRepository

    @Binds
    abstract fun bindProfileRepository(impl: DummyProfileRepository): ProfileRepository
}