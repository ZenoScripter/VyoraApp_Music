package com.zenoscripter.vyora.feature.cast

import android.content.Context

object RemotePlaybackBackendProvider {
    fun create(context: Context): RemotePlaybackBackend = GoogleCastBackend(context.applicationContext)
}
