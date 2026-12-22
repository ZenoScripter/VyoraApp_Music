package com.zenoscripter.vyora.ui

import com.zenoscripter.vyora.ui.i18n.VyoraStrings

internal val VyoraStrings.preloadNextTrack: String
    get() = if (code == "it") "Precarica il brano successivo" else "Preload next track"

internal val VyoraStrings.preloadNextTrackSubtitle: String
    get() = if (code == "it") {
        "Prepara in anticipo il brano successivo per passaggi più rapidi. " +
            "Disattiva per ridurre l'attività di rete in background."
    } else {
        "Prepare the next track in advance for faster transitions. " +
            "Disable to reduce background network activity."
    }
