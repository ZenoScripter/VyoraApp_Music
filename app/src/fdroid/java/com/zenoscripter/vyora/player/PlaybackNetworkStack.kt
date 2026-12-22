package com.zenoscripter.vyora.player

import android.content.Context
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.HttpDataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import com.zenoscripter.vyora.data.network.VyoraHttpClientFactory

@UnstableApi
object PlaybackNetworkStack {
    private const val USER_AGENT = "VyoraPlayer/1.13 Android Music"

    fun initialize(context: Context) {
        VyoraHttpClientFactory.media(context.applicationContext)
    }

    fun playbackFactory(context: Context): HttpDataSource.Factory {
        return createOkHttpFactory(context)
    }

    fun warmupFactory(context: Context): HttpDataSource.Factory {
        return createOkHttpFactory(context)
    }

    private fun createOkHttpFactory(context: Context): HttpDataSource.Factory {
        return OkHttpDataSource.Factory(VyoraHttpClientFactory.streaming(context.applicationContext))
            .setUserAgent(USER_AGENT)
    }
}
