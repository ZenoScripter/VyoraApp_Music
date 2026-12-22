package com.zenoscripter.vyora.domain

import org.json.JSONArray
import org.json.JSONObject

enum class HomeCompositionMode(val storageId: String) {
    Original("original"),
    Custom("custom"),
    Vyora("vyora");

    companion object {
        fun from(value: String?): HomeCompositionMode =
            entries.firstOrNull { it.storageId == value } ?: Original
    }
}

sealed interface HomeBlock {
    val storageId: String

    data class Section(val id: HomeSectionId) : HomeBlock {
        override val storageId: String get() = id.storageId
    }

    data object SkinFeed : HomeBlock {
        override val storageId: String = "skin_feed"
    }

    companion object {
        fun from(value: String?): HomeBlock? =
            if (value == SkinFeed.storageId) SkinFeed else HomeSectionId.from(value)?.let(::Section)
    }
}

object VyoraHomeCatalog {
    private val SkinsWithOwnFeed = setOf(
        VyoraSkin.AppleMusicStyle,
        VyoraSkin.YouTubeMusicStyle,
        VyoraSkin.QobuzStyle,
        VyoraSkin.Atelier,
        VyoraSkin.Mono
    )

    fun hasOwnFeed(skin: VyoraSkin): Boolean = skin in SkinsWithOwnFeed

    fun availableBlocks(skin: VyoraSkin): List<HomeBlock> = buildList {
        if (hasOwnFeed(skin)) add(HomeBlock.SkinFeed)
        addAll(vyoraBlocks(skin))
    }

    fun vyoraBlocks(skin: VyoraSkin): List<HomeBlock> =
        VyoraHomeStudioSettings.defaultLayout(HomeStyle.Original).order
            .filterNot { skin == VyoraSkin.SpotifyStyle && it == HomeSectionId.GenreChips }
            .map(HomeBlock::Section)

    fun originalBlocks(skin: VyoraSkin, studio: VyoraHomeStudioSettings): List<HomeBlock> {
        if (hasOwnFeed(skin)) return listOf(HomeBlock.SkinFeed)
        val supported = vyoraBlocks(skin).toSet()
        val layout = studio.activeLayout()
        return layout.renderOrder()
            .filterNot(layout::isHidden)
            .map(HomeBlock::Section)
            .filter { it in supported }
    }
}

data class SkinHomeComposition(
    val mode: HomeCompositionMode = HomeCompositionMode.Original,
    val customBlocks: List<HomeBlock>? = null
) {
    fun isDefault(): Boolean = mode == HomeCompositionMode.Original && customBlocks == null
}

data class VyoraHomeCompositionSettings(
    val skins: Map<VyoraSkin, SkinHomeComposition> = emptyMap()
) {
    fun forSkin(skin: VyoraSkin): SkinHomeComposition = skins[skin] ?: SkinHomeComposition()

    fun modeFor(skin: VyoraSkin): HomeCompositionMode = forSkin(skin).mode

    fun resolvedBlocks(skin: VyoraSkin, studio: VyoraHomeStudioSettings): List<HomeBlock>? {
        val composition = forSkin(skin)
        return when (composition.mode) {
            HomeCompositionMode.Original -> null
            HomeCompositionMode.Vyora -> VyoraHomeCatalog.vyoraBlocks(skin)
            HomeCompositionMode.Custom ->
                sanitize(skin, composition.customBlocks ?: VyoraHomeCatalog.originalBlocks(skin, studio))
        }
    }

    fun withMode(skin: VyoraSkin, mode: HomeCompositionMode): VyoraHomeCompositionSettings =
        updated(skin, forSkin(skin).copy(mode = mode))

    fun withCustomBlocks(skin: VyoraSkin, blocks: List<HomeBlock>): VyoraHomeCompositionSettings =
        updated(skin, SkinHomeComposition(HomeCompositionMode.Custom, sanitize(skin, blocks)))

    fun reset(skin: VyoraSkin): VyoraHomeCompositionSettings = copy(skins = skins - skin)

    fun normalized(): VyoraHomeCompositionSettings = copy(
        skins = skins
            .mapValues { (skin, value) -> value.copy(customBlocks = value.customBlocks?.let { sanitize(skin, it) }) }
            .filterValues { !it.isDefault() }
    )

    fun encode(): String = JSONObject().apply {
        put("version", STORAGE_VERSION)
        put("skins", JSONObject().apply {
            normalized().skins.forEach { (skin, value) ->
                put(skin.name, JSONObject().apply {
                    put("mode", value.mode.storageId)
                    value.customBlocks?.let { blocks -> put("blocks", JSONArray(blocks.map { it.storageId })) }
                })
            }
        })
    }.toString()

    private fun updated(skin: VyoraSkin, value: SkinHomeComposition): VyoraHomeCompositionSettings =
        copy(skins = if (value.isDefault()) skins - skin else skins + (skin to value))

    private fun sanitize(skin: VyoraSkin, blocks: List<HomeBlock>): List<HomeBlock> {
        val supported = VyoraHomeCatalog.availableBlocks(skin).toSet()
        return blocks.distinct().filter { it in supported }
    }

    companion object {
        const val STORAGE_VERSION = 1

        fun decode(raw: String?): VyoraHomeCompositionSettings {
            if (raw.isNullOrBlank()) return VyoraHomeCompositionSettings()
            return runCatching {
                val skinsJson = JSONObject(raw).optJSONObject("skins") ?: JSONObject()
                val skins = buildMap {
                    skinsJson.keys().forEach { key ->
                        val skin = VyoraSkin.entries.firstOrNull { it.name == key } ?: return@forEach
                        val json = skinsJson.optJSONObject(key) ?: return@forEach
                        val blocks = json.optJSONArray("blocks")?.let { array ->
                            (0 until array.length()).mapNotNull { HomeBlock.from(array.optString(it)) }
                        }
                        put(skin, SkinHomeComposition(HomeCompositionMode.from(json.optString("mode")), blocks))
                    }
                }
                VyoraHomeCompositionSettings(skins).normalized()
            }.getOrDefault(VyoraHomeCompositionSettings())
        }
    }
}
