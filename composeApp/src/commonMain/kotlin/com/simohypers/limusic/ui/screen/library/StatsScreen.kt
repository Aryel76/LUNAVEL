package com.simohypers.limusic.ui.screen.library

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.simohypers.limusic.domain.data.model.browse.album.Track
import com.simohypers.limusic.domain.utils.Daypart
import com.simohypers.limusic.domain.utils.ListeningStats
import com.simohypers.limusic.domain.utils.StatsRange
import com.simohypers.limusic.domain.utils.busiest
import com.simohypers.limusic.domain.utils.change
import com.simohypers.limusic.domain.utils.dayparts
import com.simohypers.limusic.domain.utils.toSongEntity
import com.simohypers.limusic.ui.component.CenterLoadingBox
import com.simohypers.limusic.ui.component.Chip
import com.simohypers.limusic.ui.component.EndOfPage
import com.simohypers.limusic.ui.component.LibrarySectionHeader
import com.simohypers.limusic.ui.component.NowPlayingBottomSheet
import com.simohypers.limusic.ui.component.RippleIconButton
import com.simohypers.limusic.ui.component.SongFullWidthItems
import com.simohypers.limusic.ui.icon.Album
import com.simohypers.limusic.ui.icon.ArrowBackIosNew
import com.simohypers.limusic.ui.icon.CalendarToday
import com.simohypers.limusic.ui.icon.History
import com.simohypers.limusic.ui.icon.Insights
import com.simohypers.limusic.ui.icon.LibraryMusic
import com.simohypers.limusic.ui.icon.LimusicIcons
import com.simohypers.limusic.ui.icon.PeopleAlt
import com.simohypers.limusic.ui.icon.PlayCircle
import com.simohypers.limusic.ui.icon.QueueMusic
import com.simohypers.limusic.ui.navigation.destination.list.AlbumDestination
import com.simohypers.limusic.ui.navigation.destination.list.ArtistDestination
import com.simohypers.limusic.ui.screen.home.CoverCard
import com.simohypers.limusic.ui.theme.rounded
import com.simohypers.limusic.ui.theme.typo
import com.simohypers.limusic.viewModel.SharedViewModel
import com.simohypers.limusic.viewModel.StatsViewModel
import kotlinx.coroutines.flow.map
import limusic.composeapp.generated.resources.Res
import limusic.composeapp.generated.resources.artists
import limusic.composeapp.generated.resources.songs
import limusic.composeapp.generated.resources.song_info_plays
import limusic.composeapp.generated.resources.stats_activity
import limusic.composeapp.generated.resources.stats_best_streak
import limusic.composeapp.generated.resources.stats_busiest_day
import limusic.composeapp.generated.resources.stats_busiest_hour
import limusic.composeapp.generated.resources.stats_busiest_month
import limusic.composeapp.generated.resources.stats_busiest_weekday
import limusic.composeapp.generated.resources.stats_compared_month
import limusic.composeapp.generated.resources.stats_compared_week
import limusic.composeapp.generated.resources.stats_compared_year
import limusic.composeapp.generated.resources.stats_daily_average
import limusic.composeapp.generated.resources.stats_daypart_afternoon
import limusic.composeapp.generated.resources.stats_daypart_evening
import limusic.composeapp.generated.resources.stats_daypart_morning
import limusic.composeapp.generated.resources.stats_daypart_night
import limusic.composeapp.generated.resources.stats_empty
import limusic.composeapp.generated.resources.stats_empty_title
import limusic.composeapp.generated.resources.stats_hours
import limusic.composeapp.generated.resources.stats_hours_minutes
import limusic.composeapp.generated.resources.stats_listened_all
import limusic.composeapp.generated.resources.stats_listened_month
import limusic.composeapp.generated.resources.stats_listened_week
import limusic.composeapp.generated.resources.stats_listened_year
import limusic.composeapp.generated.resources.stats_minutes
import limusic.composeapp.generated.resources.stats_monthly_average
import limusic.composeapp.generated.resources.stats_new_songs
import limusic.composeapp.generated.resources.stats_nothing_in_range
import limusic.composeapp.generated.resources.stats_on_device
import limusic.composeapp.generated.resources.stats_persona_afternoon
import limusic.composeapp.generated.resources.stats_persona_evening
import limusic.composeapp.generated.resources.stats_persona_hint
import limusic.composeapp.generated.resources.stats_persona_morning
import limusic.composeapp.generated.resources.stats_persona_night
import limusic.composeapp.generated.resources.stats_range_all
import limusic.composeapp.generated.resources.stats_range_month
import limusic.composeapp.generated.resources.stats_range_week
import limusic.composeapp.generated.resources.stats_range_year
import limusic.composeapp.generated.resources.stats_streak
import limusic.composeapp.generated.resources.stats_title
import limusic.composeapp.generated.resources.stats_top_albums
import limusic.composeapp.generated.resources.stats_top_artists
import limusic.composeapp.generated.resources.stats_top_songs
import limusic.composeapp.generated.resources.stats_when
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle
import java.util.Locale

private val RANGES =
    listOf(
        StatsRange.WEEK to Res.string.stats_range_week,
        StatsRange.MONTH to Res.string.stats_range_month,
        StatsRange.YEAR to Res.string.stats_range_year,
        StatsRange.ALL to Res.string.stats_range_all,
    )

private val PARTS =
    mapOf(
        Daypart.MORNING to (Res.string.stats_daypart_morning to Res.string.stats_persona_morning),
        Daypart.AFTERNOON to (Res.string.stats_daypart_afternoon to Res.string.stats_persona_afternoon),
        Daypart.EVENING to (Res.string.stats_daypart_evening to Res.string.stats_persona_evening),
        Daypart.NIGHT to (Res.string.stats_daypart_night to Res.string.stats_persona_night),
    )

/**
 * Desktop's stats page (#396): how much, what and when, from the listening log. The Recap is
 * desktop's alone for now.
 */
@Composable
fun StatsScreen(
    innerPadding: PaddingValues,
    navController: NavController,
    viewModel: StatsViewModel = koinViewModel(),
    sharedViewModel: SharedViewModel = koinInject(),
) {
    val range by viewModel.range.collectAsStateWithLifecycle()
    val ui by viewModel.ui.collectAsStateWithLifecycle()
    val nowPlayingVideoId by viewModel.nowPlayingVideoId.collectAsStateWithLifecycle()
    val isPlaying by remember { sharedViewModel.controllerState.map { it.isPlaying } }.collectAsStateWithLifecycle(false)
    var chosen by remember { mutableStateOf<Track?>(null) }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.statusBars).height(64.dp).padding(horizontal = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RippleIconButton(LimusicIcons.ArrowBackIosNew, Modifier.size(32.dp), true, MaterialTheme.colorScheme.onSurface) {
                navController.navigateUp()
            }
            Text(
                stringResource(Res.string.stats_title),
                style = typo().titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f).padding(start = 8.dp),
            )
        }
        val current = ui
        LazyColumn(Modifier.fillMaxSize()) {
            when {
                current == null ->
                    item(key = "loading") { CenterLoadingBox(Modifier.fillMaxWidth().height(240.dp)) }
                current.stats.firstAt == null ->
                    item(key = "empty") { Empty() }
                else -> {
                    val s = current.stats
                    item(key = "ranges") {
                        Row(
                            Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RANGES.forEach { (r, label) ->
                                Chip(isSelected = range == r, text = stringResource(label)) { viewModel.setRange(r) }
                            }
                        }
                    }
                    item(key = "hero") { Hero(current.range, s) }
                    item(key = "tiles") { Tiles(s) }
                    item(key = "activity") { Column { Activity(s) } }
                    if (s.plays > 0) {
                        if (s.topArtists.isNotEmpty()) {
                            item(key = "artists-head") { Heading(LimusicIcons.PeopleAlt, Res.string.stats_top_artists) }
                            item(key = "artists") {
                                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp)) {
                                    itemsIndexed(s.topArtists, key = { i, a -> "$i:${a.name}" }) { _, a ->
                                        CoverCard(a.thumbnail, a.name, listened(a.secs), Modifier.width(136.dp), round = true) {
                                            a.id?.let { navController.navigate(ArtistDestination(it)) }
                                        }
                                    }
                                }
                            }
                        }
                        if (current.topTracks.isNotEmpty()) {
                            item(key = "songs-head") { Heading(LimusicIcons.QueueMusic, Res.string.stats_top_songs) }
                            itemsIndexed(current.topTracks, key = { _, t -> "song:${t.videoId}" }) { i, track ->
                                SongFullWidthItems(
                                    track = track,
                                    isPlaying = isPlaying && track.videoId == nowPlayingVideoId,
                                    onMoreClickListener = { chosen = track },
                                    onClickListener = { viewModel.play(current.topTracks, i) },
                                    onAddToQueue = { sharedViewModel.addListToQueue(arrayListOf(track)) },
                                    onPlayNext = { sharedViewModel.playListNext(arrayListOf(track)) },
                                    modifier = Modifier,
                                    padding = PaddingValues(start = 8.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    leadingView = {
                                        Text(
                                            "${i + 1}",
                                            style = typo().titleSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.width(28.dp),
                                        )
                                    },
                                )
                            }
                        }
                        if (s.topAlbums.isNotEmpty()) {
                            item(key = "albums-head") { Heading(LimusicIcons.Album, Res.string.stats_top_albums) }
                            item(key = "albums") {
                                LazyRow(contentPadding = PaddingValues(horizontal = 12.dp)) {
                                    itemsIndexed(s.topAlbums, key = { _, al -> al.id }) { _, al ->
                                        CoverCard(al.thumbnail, al.title, al.artist, Modifier.width(150.dp)) {
                                            navController.navigate(AlbumDestination(al.id))
                                        }
                                    }
                                }
                            }
                        }
                        item(key = "when") { Column { WhenYouListen(s) } }
                    }
                    item(key = "note") {
                        Text(
                            stringResource(Res.string.stats_on_device),
                            style = typo().bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                        )
                    }
                }
            }
            item(key = "end") { EndOfPage() }
        }
    }
    chosen?.let { track ->
        NowPlayingBottomSheet(onDismiss = { chosen = null }, navController = navController, song = track.toSongEntity())
    }
}

@Composable
private fun Heading(
    icon: ImageVector,
    title: StringResource,
) = LibrarySectionHeader(icon, stringResource(title), Modifier.padding(top = 20.dp, bottom = 4.dp))

/** "4 h 12 min", "35 min": rounded to the minute; past a hundred hours only the hours. */
@Composable
private fun listened(secs: Long): String {
    val mins = (secs + 30) / 60
    val h = (mins / 60).toInt()
    val m = (mins % 60).toInt()
    return when {
        h == 0 -> stringResource(Res.string.stats_minutes, m)
        m == 0 || h >= 100 -> stringResource(Res.string.stats_hours, h)
        else -> stringResource(Res.string.stats_hours_minutes, h, m)
    }
}

private fun num(n: Number) = "%,d".format(n.toLong())

private fun localDate(epochSecs: Long) = Instant.ofEpochSecond(epochSecs).atZone(ZoneId.systemDefault()).toLocalDate()

private fun kotlinx.datetime.LocalDate.toJava() = LocalDate.of(year, month.ordinal + 1, day)

private fun date(
    d: LocalDate,
    monthly: Boolean,
): String =
    if (monthly) {
        DateTimeFormatter.ofPattern("LLLL yyyy", Locale.getDefault()).format(d)
    } else {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).format(d)
    }

private fun hour(h: Int) = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT).format(LocalTime.of(h % 24, 0))

@Composable
private fun Hero(
    range: StatsRange,
    s: ListeningStats,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            listened(s.secs),
            style = typo().displaySmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            when (range) {
                StatsRange.WEEK -> stringResource(Res.string.stats_listened_week)
                StatsRange.MONTH -> stringResource(Res.string.stats_listened_month)
                StatsRange.YEAR -> stringResource(Res.string.stats_listened_year)
                StatsRange.ALL ->
                    stringResource(
                        Res.string.stats_listened_all,
                        DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).format(localDate(s.firstAt ?: 0)),
                    )
            },
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        val delta = change(s.secs, s.prevSecs)
        if (delta != null && range != StatsRange.ALL) {
            Row(Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    (if (delta > 0) "+" else "") + "$delta%",
                    style = typo().labelMedium,
                    color = if (delta >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier
                            .clip(rounded(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (delta >= 0) 0.14f else 0.06f))
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                )
                Text(
                    stringResource(
                        when (range) {
                            StatsRange.MONTH -> Res.string.stats_compared_month
                            StatsRange.YEAR -> Res.string.stats_compared_year
                            else -> Res.string.stats_compared_week
                        },
                    ),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun Tiles(s: ListeningStats) {
    Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(LimusicIcons.PlayCircle, stringResource(Res.string.song_info_plays), num(s.plays), null, Modifier.weight(1f))
            Tile(
                LimusicIcons.LibraryMusic,
                stringResource(Res.string.songs),
                num(s.songs),
                s.newSongs.takeIf { it > 0 }?.let { stringResource(Res.string.stats_new_songs, num(it)) },
                Modifier.weight(1f),
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Tile(LimusicIcons.PeopleAlt, stringResource(Res.string.artists), num(s.artists), null, Modifier.weight(1f))
            Tile(
                LimusicIcons.CalendarToday,
                stringResource(Res.string.stats_streak),
                num(s.streak),
                s.bestStreak.takeIf { it > s.streak }?.let { stringResource(Res.string.stats_best_streak, num(it)) },
                Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun Tile(
    icon: ImageVector,
    label: String,
    value: String,
    hint: String?,
    modifier: Modifier,
) {
    Column(modifier.clip(rounded(16.dp)).background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
            Text(
                label,
                style = typo().bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 6.dp),
            )
        }
        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.Bottom) {
            Text(value, style = typo().headlineSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.onSurface)
            if (hint != null) {
                Text(
                    hint,
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 6.dp, bottom = 3.dp),
                )
            }
        }
    }
}

@Composable
private fun Activity(s: ListeningStats) {
    Heading(LimusicIcons.Insights, Res.string.stats_activity)
    Column(Modifier.padding(horizontal = 16.dp)) {
        val peak = s.bars.maxByOrNull { it.secs }?.takeIf { it.secs > 0 }
        val bar = MaterialTheme.colorScheme.primary
        val empty = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)
        // The bars as words for a screen reader, empty periods included.
        val spoken = s.bars.map { "${date(it.date.toJava(), s.monthly)}: ${listened(it.secs)}" }.joinToString(", ")
        Canvas(Modifier.fillMaxWidth().height(120.dp).semantics { contentDescription = spoken }) {
            val n = s.bars.size.coerceAtLeast(1)
            val slot = size.width / n
            val gap = (slot * 0.25f).coerceAtMost(6.dp.toPx())
            val max = (peak?.secs ?: 1).toFloat()
            s.bars.forEachIndexed { i, b ->
                // A day with nothing is a stub, so the gaps read as gaps and not as missing bars.
                val h = if (b.secs > 0) (b.secs / max * size.height).coerceAtLeast(3.dp.toPx()) else 2.dp.toPx()
                drawRoundRect(
                    color = if (b.secs > 0) bar.copy(alpha = if (b == peak) 1f else 0.6f) else empty,
                    topLeft = Offset(i * slot + gap / 2, size.height - h),
                    size = Size(slot - gap, h),
                    cornerRadius = CornerRadius(minOf(4.dp.toPx(), (slot - gap) / 2)),
                )
            }
        }
        if (s.bars.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Text(
                    date(s.bars.first().date.toJava(), s.monthly),
                    style = typo().labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(date(s.bars.last().date.toJava(), s.monthly), style = typo().labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (s.plays == 0L) {
            Text(
                stringResource(Res.string.stats_nothing_in_range),
                style = typo().bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 12.dp),
            )
        } else {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                Fact(
                    stringResource(if (s.monthly) Res.string.stats_monthly_average else Res.string.stats_daily_average),
                    listened(s.secs / s.bars.size.coerceAtLeast(1)),
                    null,
                    Modifier.weight(1f),
                )
                if (peak != null) {
                    Fact(
                        stringResource(if (s.monthly) Res.string.stats_busiest_month else Res.string.stats_busiest_day),
                        date(peak.date.toJava(), s.monthly),
                        listened(peak.secs),
                        Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun Fact(
    label: String,
    value: String,
    detail: String?,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Text(label, style = typo().bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            value + (detail?.let { " · $it" } ?: ""),
            style = typo().bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun WhenYouListen(s: ListeningStats) {
    val parts = remember(s.hours) { dayparts(s.hours) }
    val total = parts.values.sum()
    if (total <= 0) return
    Heading(LimusicIcons.History, Res.string.stats_when)
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val top = parts.maxBy { it.value }.key
        Text(
            stringResource(PARTS.getValue(top).second),
            style = typo().titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            stringResource(Res.string.stats_persona_hint, hour(top.from), hour(top.to)),
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Daypart.entries.forEach { part ->
            val share = parts.getValue(part).toFloat() / total
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(PARTS.getValue(part).first),
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.width(88.dp),
                )
                Box(Modifier.weight(1f).height(8.dp).clip(rounded(4.dp)).background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))) {
                    Box(
                        Modifier
                            .fillMaxWidth(share)
                            .height(8.dp)
                            .clip(rounded(4.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = if (part == top) 1f else 0.6f)),
                    )
                }
                Text(
                    "${(share * 100).toInt()}%",
                    style = typo().bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(44.dp),
                )
            }
        }
        busiest(s.hours)?.let { (day, h) ->
            Row(Modifier.fillMaxWidth().padding(top = 4.dp)) {
                Fact(
                    stringResource(Res.string.stats_busiest_weekday),
                    DayOfWeek.of(if (day == 0) 7 else day).getDisplayName(TextStyle.FULL, Locale.getDefault()).replaceFirstChar { it.titlecase() },
                    null,
                    Modifier.weight(1f),
                )
                Fact(stringResource(Res.string.stats_busiest_hour), hour(h), null, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Empty() {
    Column(
        Modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(LimusicIcons.Insights, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(4.dp))
        Text(stringResource(Res.string.stats_empty_title), style = typo().titleMedium, color = MaterialTheme.colorScheme.onSurface)
        Text(
            stringResource(Res.string.stats_empty),
            style = typo().bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Text(
            stringResource(Res.string.stats_on_device),
            style = typo().bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}
