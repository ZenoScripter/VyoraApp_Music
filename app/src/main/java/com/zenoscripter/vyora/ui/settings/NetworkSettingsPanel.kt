package com.zenoscripter.vyora.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.data.network.byedpi.ByeDpiSupervisor
import com.zenoscripter.vyora.domain.VyoraDnsMode
import com.zenoscripter.vyora.domain.VyoraNetworkSettings
import com.zenoscripter.vyora.domain.VyoraNetworkSettingsError
import com.zenoscripter.vyora.domain.VyoraNetworkTestOutcome
import com.zenoscripter.vyora.domain.VyoraProxyMode
import com.zenoscripter.vyora.ui.i18n.VyoraStrings
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.theme.VyoraCyan
import com.zenoscripter.vyora.ui.theme.VyoraMuted
import com.zenoscripter.vyora.ui.theme.VyoraOnAccent
import com.zenoscripter.vyora.ui.theme.VyoraPanel
import com.zenoscripter.vyora.ui.theme.VyoraText

private val DnsModes = listOf(
    VyoraDnsMode.System,
    VyoraDnsMode.Cloudflare,
    VyoraDnsMode.Google,
    VyoraDnsMode.AdGuard,
    VyoraDnsMode.Quad9,
    VyoraDnsMode.Custom
)

private val ProxyModes = listOf(
    VyoraProxyMode.Disabled,
    VyoraProxyMode.Http,
    VyoraProxyMode.Socks
)

@Composable
internal fun NetworkSettingsPanel(
    settings: VyoraNetworkSettings,
    proxyPasswordSet: Boolean,
    testing: Boolean,
    testOutcome: VyoraNetworkTestOutcome?,
    errors: List<VyoraNetworkSettingsError>,
    onApply: (VyoraNetworkSettings, String?) -> Unit,
    onTest: (VyoraNetworkSettings, String?) -> Unit
) {
    val strings = LocalVyoraStrings.current
    var dnsMode by rememberSaveable(settings.dnsMode) { mutableStateOf(settings.dnsMode.id) }
    var customDohUrl by rememberSaveable(settings.customDohUrl) { mutableStateOf(settings.customDohUrl) }
    var proxyMode by rememberSaveable(settings.proxyMode) { mutableStateOf(settings.proxyMode.id) }
    var proxyHost by rememberSaveable(settings.proxyHost) { mutableStateOf(settings.proxyHost) }
    var proxyPort by rememberSaveable(settings.proxyPort) { mutableStateOf(settings.proxyPort.toString()) }
    var proxyAuth by rememberSaveable(settings.proxyAuthenticationEnabled) {
        mutableStateOf(settings.proxyAuthenticationEnabled)
    }
    var proxyUsername by rememberSaveable(settings.proxyUsername) { mutableStateOf(settings.proxyUsername) }
    var proxyPassword by remember { mutableStateOf("") }
    var bypassStreams by rememberSaveable(settings.bypassProxyForStreams) {
        mutableStateOf(settings.bypassProxyForStreams)
    }
    var byeDpiEnabled by rememberSaveable(settings.byeDpiEnabled) {
        mutableStateOf(settings.byeDpiEnabled)
    }
    var youtubeRegionProfileEnabled by rememberSaveable(settings.youtubeRegionProfileEnabled) {
        mutableStateOf(settings.youtubeRegionProfileEnabled)
    }

    val edited = VyoraNetworkSettings(
        dnsMode = VyoraDnsMode.fromId(dnsMode),
        customDohUrl = customDohUrl,
        proxyMode = VyoraProxyMode.fromId(proxyMode),
        proxyHost = proxyHost,
        proxyPort = proxyPort.toIntOrNull() ?: 0,
        proxyUsername = proxyUsername,
        proxyAuthenticationEnabled = proxyAuth,
        bypassProxyForStreams = bypassStreams,
        byeDpiEnabled = byeDpiEnabled,
        youtubeRegionProfileEnabled = youtubeRegionProfileEnabled
    )
    val passwordArgument: String? = when {
        proxyPassword.isNotEmpty() -> proxyPassword
        !proxyAuth -> ""
        else -> null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        DnsSettingsCard(
            dnsMode = dnsMode,
            customDohUrl = customDohUrl,
            errors = errors,
            strings = strings,
            onDnsModeChange = { dnsMode = it },
            onCustomDohUrlChange = { customDohUrl = it }
        )

        ProxySettingsCard(
            proxyMode = proxyMode,
            proxyHost = proxyHost,
            proxyPort = proxyPort,
            proxyAuth = proxyAuth,
            proxyUsername = proxyUsername,
            proxyPassword = proxyPassword,
            proxyPasswordSet = proxyPasswordSet,
            bypassStreams = bypassStreams,
            errors = errors,
            strings = strings,
            onProxyModeChange = { proxyMode = it },
            onProxyHostChange = { proxyHost = it },
            onProxyPortChange = { proxyPort = it },
            onProxyAuthChange = { proxyAuth = it },
            onProxyUsernameChange = { proxyUsername = it },
            onProxyPasswordChange = { proxyPassword = it },
            onBypassStreamsChange = { bypassStreams = it }
        )

        RestrictedCompatibilityCard(
            byeDpiEnabled = byeDpiEnabled,
            onByeDpiChange = { byeDpiEnabled = it },
            youtubeRegionProfileEnabled = youtubeRegionProfileEnabled,
            onYoutubeRegionProfileChange = { youtubeRegionProfileEnabled = it },
            strings = strings
        )

        ValidationErrorsCard(errors = errors, strings = strings)

        testOutcome?.let { outcome ->
            NetworkCard {
                Text(
                    networkTestText(outcome, strings),
                    color = if (outcome == VyoraNetworkTestOutcome.Success) VyoraCyan else VyoraText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Button(
            onClick = { onApply(edited, passwordArgument) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = VyoraCyan, contentColor = VyoraOnAccent)
        ) {
            Text(strings.save, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick = { onTest(edited, proxyPassword.takeIf { it.isNotEmpty() }) },
            enabled = !testing,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = VyoraPanel, contentColor = VyoraText)
        ) {
            Text(if (testing) strings.checking else strings.networkTest, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun DnsSettingsCard(
    dnsMode: String,
    customDohUrl: String,
    errors: List<VyoraNetworkSettingsError>,
    strings: VyoraStrings,
    onDnsModeChange: (String) -> Unit,
    onCustomDohUrlChange: (String) -> Unit
) {
    NetworkCard {
        Text(strings.networkDns, color = VyoraText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(strings.networkSubtitle, color = VyoraMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        DnsModes.forEach { mode ->
            NetworkOptionRow(
                label = dnsModeLabel(mode, strings),
                selected = mode.id == dnsMode,
                onClick = { onDnsModeChange(mode.id) }
            )
        }
        if (VyoraDnsMode.fromId(dnsMode) == VyoraDnsMode.Custom) {
            OutlinedTextField(
                value = customDohUrl,
                onValueChange = { onCustomDohUrlChange(it.take(VyoraNetworkSettings.MAX_URL_LENGTH)) },
                singleLine = true,
                label = { Text(strings.networkCustomDohUrl) },
                isError = errors.any { it.name.startsWith("CustomDohUrl") },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun ProxySettingsCard(
    proxyMode: String,
    proxyHost: String,
    proxyPort: String,
    proxyAuth: Boolean,
    proxyUsername: String,
    proxyPassword: String,
    proxyPasswordSet: Boolean,
    bypassStreams: Boolean,
    errors: List<VyoraNetworkSettingsError>,
    strings: VyoraStrings,
    onProxyModeChange: (String) -> Unit,
    onProxyHostChange: (String) -> Unit,
    onProxyPortChange: (String) -> Unit,
    onProxyAuthChange: (Boolean) -> Unit,
    onProxyUsernameChange: (String) -> Unit,
    onProxyPasswordChange: (String) -> Unit,
    onBypassStreamsChange: (Boolean) -> Unit
) {
    NetworkCard {
        Text(strings.networkProxy, color = VyoraText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        ProxyModes.forEach { mode ->
            NetworkOptionRow(
                label = proxyModeLabel(mode, strings),
                selected = mode.id == proxyMode,
                onClick = { onProxyModeChange(mode.id) }
            )
        }
        if (VyoraProxyMode.fromId(proxyMode) != VyoraProxyMode.Disabled) {
            OutlinedTextField(
                value = proxyHost,
                onValueChange = { onProxyHostChange(it.take(VyoraNetworkSettings.MAX_HOST_LENGTH)) },
                singleLine = true,
                label = { Text(strings.networkProxyHost) },
                isError = errors.contains(VyoraNetworkSettingsError.ProxyHostMissing) ||
                    errors.contains(VyoraNetworkSettingsError.ProxyHostInvalid),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = proxyPort,
                onValueChange = { value -> onProxyPortChange(value.filter(Char::isDigit).take(5)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                label = { Text(strings.networkProxyPort) },
                isError = errors.contains(VyoraNetworkSettingsError.ProxyPortOutOfRange),
                modifier = Modifier.fillMaxWidth()
            )
            NetworkToggleRow(
                label = strings.networkProxyAuthentication,
                checked = proxyAuth,
                onCheckedChange = onProxyAuthChange
            )
            if (proxyAuth) {
                OutlinedTextField(
                    value = proxyUsername,
                    onValueChange = { onProxyUsernameChange(it.take(VyoraNetworkSettings.MAX_CREDENTIAL_LENGTH)) },
                    singleLine = true,
                    label = { Text(strings.networkProxyUsername) },
                    isError = errors.contains(VyoraNetworkSettingsError.ProxyUsernameMissing),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = proxyPassword,
                    onValueChange = { onProxyPasswordChange(it.take(VyoraNetworkSettings.MAX_CREDENTIAL_LENGTH)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    label = { Text(strings.networkProxyPassword) },
                    isError = errors.contains(VyoraNetworkSettingsError.ProxyPasswordMissing),
                    modifier = Modifier.fillMaxWidth()
                )
                if (proxyPasswordSet && proxyPassword.isEmpty()) {
                    Text(strings.saved, color = VyoraMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            NetworkToggleRow(
                label = strings.networkBypassStreams,
                checked = bypassStreams,
                onCheckedChange = onBypassStreamsChange,
                subtitle = strings.networkBypassStreamsSubtitle
            )
        }
    }
}

@Composable
private fun RestrictedCompatibilityCard(
    byeDpiEnabled: Boolean,
    onByeDpiChange: (Boolean) -> Unit,
    youtubeRegionProfileEnabled: Boolean,
    onYoutubeRegionProfileChange: (Boolean) -> Unit,
    strings: VyoraStrings
) {
    NetworkCard {
        Text(strings.networkRestrictedCompatibility, color = VyoraText, fontSize = 15.sp, fontWeight = FontWeight.Bold)
        Text(strings.networkRestrictedCompatibilitySubtitle, color = VyoraMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        val byeDpiAvailable = remember { ByeDpiSupervisor.isAvailable() }
        NetworkToggleRow(
            label = strings.networkByeDpi,
            checked = byeDpiEnabled,
            onCheckedChange = { enabled -> if (byeDpiAvailable || !enabled) onByeDpiChange(enabled) },
            subtitle = strings.networkByeDpiSubtitle,
            enabled = byeDpiAvailable || byeDpiEnabled
        )
        NetworkToggleRow(
            label = strings.networkYoutubeRegionProfile,
            checked = youtubeRegionProfileEnabled,
            onCheckedChange = onYoutubeRegionProfileChange,
            subtitle = strings.networkYoutubeRegionProfileSubtitle
        )
    }
}

@Composable
private fun ValidationErrorsCard(errors: List<VyoraNetworkSettingsError>, strings: VyoraStrings) {
    if (errors.isEmpty()) return
    NetworkCard {
        errors.distinct().forEach { error ->
            Text(
                networkErrorText(error, strings),
                color = VyoraText,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun NetworkCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(VyoraPanel)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Composable
private fun NetworkOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            )
    ) {
        Text(
            label,
            color = if (selected) VyoraCyan else VyoraMuted,
            fontSize = 14.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun NetworkToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    enabled: Boolean = true
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = if (enabled) VyoraText else VyoraMuted, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            subtitle?.let {
                Text(it, color = VyoraMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

private fun dnsModeLabel(mode: VyoraDnsMode, strings: VyoraStrings): String = when (mode) {
    VyoraDnsMode.System -> strings.networkDnsSystem
    VyoraDnsMode.Cloudflare -> "Cloudflare"
    VyoraDnsMode.Google -> "Google"
    VyoraDnsMode.AdGuard -> "AdGuard"
    VyoraDnsMode.Quad9 -> "Quad9"
    VyoraDnsMode.Custom -> strings.networkDnsCustom
}

private fun proxyModeLabel(mode: VyoraProxyMode, strings: VyoraStrings): String = when (mode) {
    VyoraProxyMode.Disabled -> strings.networkProxyDisabled
    VyoraProxyMode.Http -> "HTTP"
    VyoraProxyMode.Socks -> "SOCKS"
}

private fun networkErrorText(error: VyoraNetworkSettingsError, strings: VyoraStrings): String = when (error) {
    VyoraNetworkSettingsError.ProxyHostMissing,
    VyoraNetworkSettingsError.ProxyHostInvalid -> strings.networkErrorProxyHost
    VyoraNetworkSettingsError.ProxyPortOutOfRange -> strings.networkErrorProxyPort
    VyoraNetworkSettingsError.ProxyUsernameMissing,
    VyoraNetworkSettingsError.ProxyPasswordMissing -> strings.networkErrorProxyCredentials
    VyoraNetworkSettingsError.CustomDohUrlMissing,
    VyoraNetworkSettingsError.CustomDohUrlNotHttps,
    VyoraNetworkSettingsError.CustomDohUrlInvalid -> strings.networkErrorDohUrl
}

private fun networkTestText(outcome: VyoraNetworkTestOutcome, strings: VyoraStrings): String = when (outcome) {
    VyoraNetworkTestOutcome.Success -> strings.networkTestSuccess
    VyoraNetworkTestOutcome.InvalidConfiguration -> strings.networkTestInvalid
    VyoraNetworkTestOutcome.DnsResolutionFailed -> strings.networkTestDnsFailed
    VyoraNetworkTestOutcome.ProxyAuthenticationFailed -> strings.networkTestProxyAuthFailed
    VyoraNetworkTestOutcome.Timeout -> strings.networkTestTimeout
    VyoraNetworkTestOutcome.ConnectionRefused -> strings.networkTestRefused
    VyoraNetworkTestOutcome.TlsFailure -> strings.networkTestTls
    VyoraNetworkTestOutcome.UnknownError -> strings.networkTestUnknown
}
