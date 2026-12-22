package com.zenoscripter.vyora.ui

internal fun shouldShowArtistError(hasError: Boolean, hasProfile: Boolean): Boolean {
    return hasError || !hasProfile
}
