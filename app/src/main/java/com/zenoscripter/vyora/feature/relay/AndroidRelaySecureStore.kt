package com.zenoscripter.vyora.feature.relay

import android.content.Context
import com.zenoscripter.vyora.data.security.AndroidKeystoreCredentialStore

class AndroidRelaySecureStore(context: Context) : RelaySecureStore {
    private val credentials = AndroidKeystoreCredentialStore(context)

    override fun read(name: String): String? = credentials.read(name)

    override fun write(name: String, value: String) = credentials.write(name, value)

    override fun clear(name: String) = credentials.clear(name)
}
