package com.zenoscripter.vyora.data.apple

import android.content.Context
import com.zenoscripter.vyora.BuildConfig
import com.zenoscripter.vyora.data.network.VyoraHttpClientFactory

@Volatile
private var tokenProviderInstance: AppleDeveloperTokenProvider? = null

@Volatile
private var editorialRepositoryInstance: AppleMusicEditorialRepository? = null

fun AppleDeveloperTokenProvider.Companion.get(context: Context): AppleDeveloperTokenProvider =
    tokenProviderInstance ?: synchronized(AppleDeveloperTokenProvider) {
        tokenProviderInstance ?: AppleDeveloperTokenProvider(VyoraHttpClientFactory.general(context.applicationContext))
            .also { tokenProviderInstance = it }
    }

fun AppleMusicEditorialRepository.Companion.get(context: Context): AppleMusicEditorialRepository =
    editorialRepositoryInstance ?: synchronized(AppleMusicEditorialRepository) {
        val appContext = context.applicationContext
        editorialRepositoryInstance ?: AppleMusicEditorialRepository(
            baseClient = VyoraHttpClientFactory.feeds(appContext),
            cacheRoot = appContext.cacheDir,
            tokenProvider = AppleDeveloperTokenProvider.get(appContext),
            userAgent = "Vyora/${BuildConfig.VERSION_NAME} Android"
        ).also { editorialRepositoryInstance = it }
    }
