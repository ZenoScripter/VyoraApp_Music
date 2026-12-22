package com.zenoscripter.vyora.feature.radio

import android.content.Context
import coil3.ImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import coil3.request.crossfade
import com.zenoscripter.vyora.data.network.VyoraHttpClientFactory
import java.io.IOException
import okhttp3.OkHttpClient

internal object LiveRadioArtworkLoader {
    @Volatile
    private var instance: ImageLoader? = null

    val client: OkHttpClient by lazy {
        VyoraHttpClientFactory.externalIntegrations().newBuilder()
            .connectTimeout(3, java.util.concurrent.TimeUnit.SECONDS)
            .callTimeout(5, java.util.concurrent.TimeUnit.SECONDS)
            .dns(RadioUrlPolicy.publicDns)
            .followRedirects(false)
            .followSslRedirects(false)
            .addInterceptor(RadioRedirectInterceptor())
            .addNetworkInterceptor { chain ->
                if (!RadioUrlPolicy.isAllowed(chain.request().url.toString())) {
                    throw IOException("Blocked unsafe live radio artwork URL")
                }
                chain.proceed(chain.request())
            }
            .build()
    }

    fun get(context: Context): ImageLoader {
        return instance ?: synchronized(this) {
            instance ?: build(context.applicationContext).also { instance = it }
        }
    }

    private fun build(context: Context): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory(client))
            }
            .crossfade(true)
            .build()
    }
}
