package com.zenoscripter.vyora.desktop.app.state

import com.zenoscripter.vyora.data.apple.AppleMusicEditorialRepository
import com.zenoscripter.vyora.data.apple.AppleStorefronts
import com.zenoscripter.vyora.data.appleArtistBiography
import com.zenoscripter.vyora.data.lore.ArtistLoreRepository
import com.zenoscripter.vyora.data.shouldReplaceArtistBiography
import com.zenoscripter.vyora.domain.ArtistBiography
import com.zenoscripter.vyora.domain.ChartsCatalog
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.firstOrNull

class ArtistBiographyService(
    private val lore: ArtistLoreRepository,
    private val apple: AppleMusicEditorialRepository
) {
    suspend fun biography(artistName: String, browseId: String, languageCode: String): ArtistBiography? = coroutineScope {
        val name = artistName.trim()
        if (name.length < 2) return@coroutineScope null
        val wikipedia = async { quietly { lore.observe(name, browseId.trim(), languageCode).firstOrNull() } }
        val appleBiography = async { quietly { appleBiography(name, languageCode) } }
        listOfNotNull(appleBiography.await(), wikipedia.await())
            .fold(null as ArtistBiography?) { best, candidate ->
                if (shouldReplaceArtistBiography(best, candidate, languageCode)) candidate else best
            }
    }

    private suspend fun appleBiography(name: String, languageCode: String): ArtistBiography? {
        val storefront = AppleStorefronts.normalize(ChartsCatalog.defaultRegionForLanguage(languageCode).country)
        return linkedSetOf(AppleStorefronts.language(languageCode), "en").firstNotNullOfOrNull { language ->
            apple.artistHeader(storefront, name, language)?.let { appleArtistBiography(it, storefront, language) }
        }
    }

    private suspend fun <T> quietly(block: suspend () -> T?): T? = try {
        block()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }
}
