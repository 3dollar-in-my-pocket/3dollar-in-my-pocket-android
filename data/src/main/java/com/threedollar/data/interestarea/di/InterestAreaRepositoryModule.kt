package com.threedollar.data.interestarea.di

import com.threedollar.data.interestarea.repository.InterestAreaRepositoryImpl
import com.threedollar.domain.interestarea.repository.InterestAreaRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.android.components.ViewModelComponent
import dagger.hilt.android.scopes.ViewModelScoped

@InstallIn(ViewModelComponent::class)
@Module
interface InterestAreaRepositoryModule {

    @Binds
    @ViewModelScoped
    fun bindInterestAreaRepository(impl: InterestAreaRepositoryImpl): InterestAreaRepository
}
