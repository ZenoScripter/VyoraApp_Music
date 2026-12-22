@file:OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.zenoscripter.vyora.ui.rewind

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zenoscripter.vyora.domain.RewindChapter
import com.zenoscripter.vyora.domain.RewindSummary
import com.zenoscripter.vyora.ui.components.VyoraMorphShape
import com.zenoscripter.vyora.ui.experiences.ExperienceArtwork
import com.zenoscripter.vyora.ui.experiences.MusicExperienceStyle
import com.zenoscripter.vyora.ui.i18n.LocalVyoraStrings
import com.zenoscripter.vyora.ui.i18n.MusicExperienceText
import com.zenoscripter.vyora.ui.i18n.musicExperience
import com.zenoscripter.vyora.ui.insights.ListeningReceiptComposer
import com.zenoscripter.vyora.ui.insights.ListeningReceiptModel
import com.zenoscripter.vyora.ui.insights.receiptLabels
import com.zenoscripter.vyora.ui.LocalAnimationsEnabled
import com.zenoscripter.vyora.ui.theme.LocalVyoraVisualCapabilities
import androidx.graphics.shapes.Morph
import java.text.NumberFormat
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import com.zenoscripter.vyora.domain.ListeningInsightsRanges

@Composable
internal fun RewindChapterContent(chapter: RewindChapter, summary: RewindSummary, style: MusicExperienceStyle, active: Boolean) {
    val strings = LocalVyoraStrings.current
    val locale = remember(strings.code) { Locale.forLanguageTag(strings.code) }
    val number = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val animated = LocalAnimationsEnabled.current && LocalVyoraVisualCapabilities.current.decorativeMotion
    val reveal = remember(chapter, summary.year) { Animatable(if (animated) 0f else 1f) }
    val motion = MaterialTheme.motionScheme.slowSpatialSpec<Float>()
    LaunchedEffect(active, animated) {
        if (active) reveal.animateTo(1f, if (animated) motion else snap())
    }
    val scroll = rememberScrollState()
    Column(
        Modifier.widthIn(max = 640.dp).fillMaxHeight().fillMaxWidth().verticalScroll(scroll).padding(horizontal = 24.dp).padding(top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        when (chapter) {
            RewindChapter.Overture -> {
                Text(summary.year.toString(), style = MaterialTheme.typography.displayLargeEmphasized, color = style.accent, fontSize = 80.sp, lineHeight = 80.sp)
                RewindOvertureArt(summary, style, reveal.value)
                Text(strings.musicExperience(MusicExperienceText.RewindSubtitle), style = MaterialTheme.typography.displaySmallEmphasized, modifier = Modifier.semantics { heading() })
                RewindCoverage(summary, style)
                Text(strings.musicExperience(MusicExperienceText.Private), style = MaterialTheme.typography.labelLarge, color = style.muted)
            }
            RewindChapter.Time -> {
                RewindEyebrow(strings.receiptMinutesListened, style)
                val minutes = summary.snapshot.metrics.listenedMs / 60_000L
                Box(Modifier.fillMaxWidth().clip(androidx.compose.foundation.shape.RoundedCornerShape(28.dp)).background(style.accent).padding(horizontal = 32.dp, vertical = 48.dp)) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            number.format((minutes * reveal.value.coerceIn(0f, 1f)).toLong()),
                            color = style.onAccent, style = MaterialTheme.typography.displayLargeEmphasized,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontWeight = FontWeight.Black, maxLines = 1,
                            autoSize = TextAutoSize.StepBased(minFontSize = 40.sp, maxFontSize = 112.sp),
                            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = "${number.format(minutes)} ${strings.receiptMinutesListened}" }
                        )
                        Text(strings.recapUnitMinutes, color = style.onAccent, style = MaterialTheme.typography.headlineLarge)
                    }
                }
                Text("${number.format(minutes / 60)} ${strings.recapUnitHours}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold, color = style.muted)
                RewindStatLine(number.format(summary.snapshot.metrics.countedPlays), strings.statPlays, style)
                RewindStatLine(number.format(summary.activeDays), strings.musicExperience(MusicExperienceText.ActiveDays), style)
                RewindStatLine(number.format(summary.snapshot.metrics.distinctTracks), strings.statTracks, style)
            }
            RewindChapter.Artists -> RewindArtists(summary, style, number, reveal.value)
            RewindChapter.Tracks -> RewindTracks(summary, style, number, reveal.value)
            RewindChapter.Albums -> RewindAlbums(summary, style, number)
            RewindChapter.Rhythm -> RewindRhythm(summary, style, locale, number, reveal.value)
            RewindChapter.Timeline -> RewindTimeline(summary, style, locale, number, reveal.value)
            RewindChapter.Poster -> {
                RewindEyebrow("Vyora Rewind / ${summary.year}", style)
                Text(strings.wrappedYearInMusic, style = MaterialTheme.typography.displaySmallEmphasized)
                val content = remember(summary, strings) {
                    val now = System.currentTimeMillis()
                    val zone = ZoneId.systemDefault()
                    ListeningReceiptModel.content(
                        summary.snapshot, receiptLabels(strings, "Vyora Rewind", summary.year.toString(), locale),
                        locale, now, zone, ListeningInsightsRanges.year(summary.year, now, zone)
                    )
                }
                ListeningReceiptComposer(content, false, style.accent, style.text, style.muted, previewMaxHeight = 440.dp)
                RewindCoverage(summary, style)
            }
        }
    }
}

@Composable
private fun ColumnScope.RewindOvertureArt(summary: RewindSummary, style: MusicExperienceStyle, reveal: Float) {
    val tracks = summary.snapshot.topTracks.take(3)
    if (tracks.isEmpty()) return
    val frame = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
    Row(
        Modifier.widthIn(max = 420.dp).fillMaxWidth().align(Alignment.CenterHorizontally)
            .graphicsLayer { alpha = reveal.coerceIn(0f, 1f); translationY = (1f - reveal.coerceIn(0f, 1f)) * 24f },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        tracks.getOrNull(1)?.let { ExperienceArtwork(it.artworkUrl, it.title, style, Modifier.weight(0.75f).aspectRatio(1f), frame) }
        ExperienceArtwork(tracks.first().artworkUrl, tracks.first().title, style, Modifier.weight(1.3f).aspectRatio(1f), frame)
        tracks.getOrNull(2)?.let { ExperienceArtwork(it.artworkUrl, it.title, style, Modifier.weight(0.75f).aspectRatio(1f), frame) }
    }
}

@Composable
internal fun RewindEyebrow(text: String, style: MusicExperienceStyle) {
    Text(text, color = style.accent, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
}

@Composable
internal fun RewindStatLine(value: String, label: String, style: MusicExperienceStyle) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(value, color = style.accent, style = MaterialTheme.typography.headlineLargeEmphasized, modifier = Modifier.weight(1f))
        Text(label, color = style.muted, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    }
    HorizontalDivider(color = style.text.copy(alpha = 0.12f))
}

@Composable
internal fun RewindCoverage(summary: RewindSummary, style: MusicExperienceStyle) {
    val strings = LocalVyoraStrings.current
    val formatter = remember(strings.code) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(Locale.forLanguageTag(strings.code)) }
    val range = listOfNotNull(summary.firstDay, summary.lastDay).distinct().joinToString(" – ") { it.format(formatter) }
    if (range.isNotEmpty()) Text(strings.musicExperience(MusicExperienceText.Coverage).replace("%s", range), color = style.muted, style = MaterialTheme.typography.bodySmall)
}
