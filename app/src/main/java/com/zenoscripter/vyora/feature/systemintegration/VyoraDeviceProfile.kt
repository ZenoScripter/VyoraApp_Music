package com.zenoscripter.vyora.feature.systemintegration

import android.content.Context
import android.os.Build
import android.provider.Settings
import java.lang.reflect.Method
import java.util.Locale

internal const val OPLUS_ROM_VERSION_PROPERTY = "ro.build.version.oplusrom"
private const val HYPER_OS_VERSION_CODE_PROPERTY = "ro.mi.os.version.code"
private const val HYPER_OS_VERSION_NAME_PROPERTY = "ro.mi.os.version.name"
private const val MIUI_VERSION_NAME_PROPERTY = "ro.miui.ui.version.name"
private const val VIVO_OS_NAME_PROPERTY = "ro.vivo.os.name"
private const val VIVO_OS_VERSION_PROPERTY = "ro.vivo.os.version"
private const val VIVO_OS_DISPLAY_PROPERTY = "ro.vivo.os.build.display.id"
private const val ONE_UI_VERSION_PROPERTY = "ro.build.version.oneui"
private const val MAGIC_OS_VERSION_PROPERTY = "ro.build.version.magic"
private const val HYPER_OS_FOCUS_PROTOCOL_SETTING = "notification_focus_protocol"
private const val HYPER_OS_SUPER_ISLAND_PROTOCOL = 3
private const val ATOMIC_ISLAND_MIN_SDK = 34
private const val NOW_BAR_MIN_ONE_UI = 70_000

internal enum class VyoraDeviceFamily {
    XIAOMI,
    VIVO,
    OPLUS,
    SAMSUNG,
    HONOR,
    GOOGLE,
    GENERIC
}

internal enum class VyoraDeviceFeature {
    SUPER_ISLAND,
    ATOMIC_ISLAND,
    OPLUS_TIMED_LYRICS,
    NOW_BAR
}

internal data class VyoraDeviceSignals(
    val manufacturer: String,
    val brand: String,
    val sdkInt: Int,
    val androidRelease: String,
    val hyperOsVersionCode: String = "",
    val hyperOsVersionName: String = "",
    val miuiVersionName: String = "",
    val focusProtocol: Int = 0,
    val vivoOsName: String = "",
    val vivoOsVersion: String = "",
    val vivoOsDisplay: String = "",
    val oneUiVersion: String = "",
    val oplusRomVersion: String = "",
    val magicOsVersion: String = ""
)

internal data class VyoraDeviceProfile(
    val family: VyoraDeviceFamily,
    val manufacturer: String,
    val systemName: String,
    val features: Set<VyoraDeviceFeature>
) {
    fun supports(feature: VyoraDeviceFeature): Boolean = feature in features
}

internal fun resolveVyoraDeviceProfile(signals: VyoraDeviceSignals): VyoraDeviceProfile {
    val identity = "${signals.manufacturer} ${signals.brand}".lowercase(Locale.ROOT)
    val hyperOsVersion = hyperOsMajorVersion(signals)
    val oneUi = signals.oneUiVersion.trim().toIntOrNull()?.takeIf { it > 0 }
    val vivoOs = "${signals.vivoOsName} ${signals.vivoOsDisplay}".lowercase(Locale.ROOT)
    val family = when {
        isOplusIdentity(identity) || signals.oplusRomVersion.isNotBlank() -> VyoraDeviceFamily.OPLUS
        hyperOsVersion != null || listOf("xiaomi", "redmi", "poco").any(identity::contains) -> VyoraDeviceFamily.XIAOMI
        listOf("vivo", "iqoo").any(identity::contains) -> VyoraDeviceFamily.VIVO
        identity.contains("samsung") || oneUi != null -> VyoraDeviceFamily.SAMSUNG
        listOf("honor", "huawei").any(identity::contains) || signals.magicOsVersion.isNotBlank() -> VyoraDeviceFamily.HONOR
        identity.contains("google") -> VyoraDeviceFamily.GOOGLE
        else -> VyoraDeviceFamily.GENERIC
    }
    val features = buildSet {
        if (
            family == VyoraDeviceFamily.XIAOMI &&
            signals.sdkInt >= Build.VERSION_CODES.O_MR1 &&
            signals.focusProtocol >= HYPER_OS_SUPER_ISLAND_PROTOCOL
        ) {
            add(VyoraDeviceFeature.SUPER_ISLAND)
        }
        if (
            family == VyoraDeviceFamily.VIVO &&
            signals.sdkInt >= ATOMIC_ISLAND_MIN_SDK &&
            isOriginOs(vivoOs)
        ) {
            add(VyoraDeviceFeature.ATOMIC_ISLAND)
        }
        if (family == VyoraDeviceFamily.OPLUS) add(VyoraDeviceFeature.OPLUS_TIMED_LYRICS)
        if (family == VyoraDeviceFamily.SAMSUNG && oneUi != null && oneUi >= NOW_BAR_MIN_ONE_UI) {
            add(VyoraDeviceFeature.NOW_BAR)
        }
    }
    return VyoraDeviceProfile(
        family = family,
        manufacturer = signals.manufacturer.trim().ifBlank { signals.brand.trim() },
        systemName = systemName(family, identity, signals, hyperOsVersion, oneUi, vivoOs),
        features = features
    )
}

internal fun isOplusIdentity(identity: String): Boolean =
    listOf("oppo", "oneplus", "realme").any(identity.lowercase(Locale.ROOT)::contains)

internal object VyoraDeviceProfiles {
    @Volatile
    private var cached: VyoraDeviceProfile? = null

    fun current(context: Context): VyoraDeviceProfile =
        cached ?: resolveVyoraDeviceProfile(readVyoraDeviceSignals(context.applicationContext)).also { cached = it }
}

internal fun readVyoraDeviceSignals(context: Context): VyoraDeviceSignals = VyoraDeviceSignals(
    manufacturer = Build.MANUFACTURER.orEmpty(),
    brand = Build.BRAND.orEmpty(),
    sdkInt = Build.VERSION.SDK_INT,
    androidRelease = Build.VERSION.RELEASE.orEmpty(),
    hyperOsVersionCode = vyoraSystemProperty(HYPER_OS_VERSION_CODE_PROPERTY),
    hyperOsVersionName = vyoraSystemProperty(HYPER_OS_VERSION_NAME_PROPERTY),
    miuiVersionName = vyoraSystemProperty(MIUI_VERSION_NAME_PROPERTY),
    focusProtocol = runCatching {
        Settings.System.getInt(context.contentResolver, HYPER_OS_FOCUS_PROTOCOL_SETTING, 0)
    }.getOrDefault(0),
    vivoOsName = vyoraSystemProperty(VIVO_OS_NAME_PROPERTY),
    vivoOsVersion = vyoraSystemProperty(VIVO_OS_VERSION_PROPERTY),
    vivoOsDisplay = vyoraSystemProperty(VIVO_OS_DISPLAY_PROPERTY),
    oneUiVersion = vyoraSystemProperty(ONE_UI_VERSION_PROPERTY),
    oplusRomVersion = vyoraSystemProperty(OPLUS_ROM_VERSION_PROPERTY),
    magicOsVersion = vyoraSystemProperty(MAGIC_OS_VERSION_PROPERTY)
)

private val systemPropertyGetter: Method? by lazy {
    runCatching {
        Class.forName("android.os.SystemProperties").getMethod("get", String::class.java)
    }.getOrNull()
}

internal fun vyoraSystemProperty(name: String): String =
    runCatching { systemPropertyGetter?.invoke(null, name) as? String }.getOrNull().orEmpty().trim()

private fun hyperOsMajorVersion(signals: VyoraDeviceSignals): Int? =
    signals.hyperOsVersionCode.toIntOrNull()?.takeIf { it > 0 }
        ?: HYPER_OS_NAME_PATTERN.find(signals.hyperOsVersionName)?.groupValues?.get(1)?.toIntOrNull()

private fun isOriginOs(vivoOs: String): Boolean =
    !vivoOs.contains("funtouch") && (vivoOs.contains("origin") || vivoOs.contains("vos"))

private fun systemName(
    family: VyoraDeviceFamily,
    identity: String,
    signals: VyoraDeviceSignals,
    hyperOsVersion: Int?,
    oneUi: Int?,
    vivoOs: String
): String = when (family) {
    VyoraDeviceFamily.XIAOMI -> when {
        hyperOsVersion != null -> "HyperOS $hyperOsVersion"
        signals.miuiVersionName.isNotBlank() -> "MIUI ${signals.miuiVersionName.removePrefix("V")}"
        else -> androidName(signals)
    }
    VyoraDeviceFamily.VIVO -> when {
        isOriginOs(vivoOs) -> listOf("OriginOS", leadingMajor(signals.vivoOsVersion)).filter(String::isNotBlank).joinToString(" ")
        vivoOs.contains("funtouch") -> "Funtouch OS"
        else -> androidName(signals)
    }
    VyoraDeviceFamily.OPLUS -> when {
        identity.contains("realme") -> "realme UI"
        identity.contains("oneplus") -> listOf("OxygenOS", leadingMajor(signals.oplusRomVersion)).filter(String::isNotBlank).joinToString(" ")
        else -> listOf("ColorOS", leadingMajor(signals.oplusRomVersion)).filter(String::isNotBlank).joinToString(" ")
    }
    VyoraDeviceFamily.SAMSUNG -> oneUi?.let { "One UI ${it / 10_000}.${it / 100 % 100}" } ?: androidName(signals)
    VyoraDeviceFamily.HONOR -> MAGIC_OS_PATTERN.find(signals.magicOsVersion)?.groupValues?.get(1)
        ?.let { "MagicOS $it" }
        ?: androidName(signals)
    VyoraDeviceFamily.GOOGLE,
    VyoraDeviceFamily.GENERIC -> androidName(signals)
}

private fun androidName(signals: VyoraDeviceSignals): String =
    listOf("Android", signals.androidRelease.trim()).filter(String::isNotBlank).joinToString(" ")

private fun leadingMajor(version: String): String =
    LEADING_MAJOR_PATTERN.find(version)?.groupValues?.get(1).orEmpty()

private val HYPER_OS_NAME_PATTERN = Regex("""OS(\d+)""")
private val MAGIC_OS_PATTERN = Regex("""(\d+(?:\.\d+)?)""")
private val LEADING_MAJOR_PATTERN = Regex("""^[Vv]?(\d+)""")
