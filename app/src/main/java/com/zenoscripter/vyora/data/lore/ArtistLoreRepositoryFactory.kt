package com.zenoscripter.vyora.data.lore

import android.content.Context
import com.zenoscripter.vyora.BuildConfig
import com.zenoscripter.vyora.data.local.VyoraDatabase
import com.zenoscripter.vyora.data.network.VyoraHttpClientFactory

fun ArtistLoreRepository(context: Context?): ArtistLoreRepository {
    val appContext = context?.applicationContext
    return ArtistLoreRepository(
        dao = appContext?.let { VyoraDatabase.get(it).artistLoreDao() },
        baseClient = VyoraHttpClientFactory.media(appContext),
        userAgent = "Vyora/${BuildConfig.VERSION_NAME} (https://github.com/ZenoScripter/Vyora) Android"
    )
}
