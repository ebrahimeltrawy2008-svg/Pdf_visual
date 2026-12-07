package com.studynotes.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.studynotes.app.data.local.entity.DocumentEntity
import com.studynotes.app.data.model.LibraryGroup
import com.studynotes.app.data.model.LibrarySort
import com.studynotes.app.data.model.ViewMode
import java.util.Calendar

/** One heading in the library and the documents under it. A library with no grouping has one section. */
data class LibrarySection(val title: String?, val documents: List<DocumentEntity>)

/** The words the sections are called, resolved from resources before the grouping runs. */
data class LibraryLabels(
    val today: String,
    val yesterday: String,
    val thisWeek: String,
    val thisMonth: String,
    val older: String,
    val pdf: String,
    val note: String
)

/**
 * The documents in the order the library shows them: sorted by the chosen key, then cut into sections
 * by the chosen grouping. Everything is done here rather than in the list so the five views share one
 * order and cannot drift apart.
 */
fun librarySections(
    documents: List<DocumentEntity>,
    group: LibraryGroup,
    sort: LibrarySort,
    descending: Boolean,
    labels: LibraryLabels,
    now: Long = System.currentTimeMillis()
): List<LibrarySection> {
    if (documents.isEmpty()) return emptyList()
    val sorted = documents.sortedWith(comparator(sort, descending))
    if (group == LibraryGroup.NONE) return listOf(LibrarySection(null, sorted))

    val buckets = LinkedHashMap<String, MutableList<DocumentEntity>>()
    val order = ArrayList<String>()
    sorted.forEach { document ->
        val key = when (group) {
            LibraryGroup.DATE -> dateBucket(document, labels, now)
            LibraryGroup.TYPE -> if (document.isNote()) labels.note else labels.pdf
            LibraryGroup.NONE -> ""
        }
        if (buckets[key] == null) {
            buckets[key] = ArrayList()
            order.add(key)
        }
        buckets.getValue(key).add(document)
    }
    val sections = order.map { LibrarySection(it, buckets.getValue(it)) }
    // The date buckets read newest first whatever the sort is; the sort only orders inside a bucket.
    return if (group == LibraryGroup.DATE) {
        val rank = listOf(labels.today, labels.yesterday, labels.thisWeek, labels.thisMonth, labels.older)
        sections.sortedBy { rank.indexOf(it.title).let { index -> if (index < 0) rank.size else index } }
    } else {
        sections
    }
}

private fun comparator(sort: LibrarySort, descending: Boolean): Comparator<DocumentEntity> {
    val base = when (sort) {
        LibrarySort.NAME -> compareBy<DocumentEntity> { it.title.lowercase() }
        LibrarySort.DATE -> compareBy { if (it.lastOpenedAt > 0) it.lastOpenedAt else it.createdAt }
        LibrarySort.SIZE -> compareBy { it.fileSizeBytes }
        LibrarySort.PAGES -> compareBy { it.pageCount }
    }
    return if (descending) base.reversed() else base
}

private fun dateBucket(document: DocumentEntity, labels: LibraryLabels, now: Long): String {
    val time = if (document.lastOpenedAt > 0) document.lastOpenedAt else document.createdAt
    val then = Calendar.getInstance().apply { timeInMillis = time }
    val today = Calendar.getInstance().apply { timeInMillis = now }
    val sameDay = then.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        then.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    if (sameDay) return labels.today
    today.add(Calendar.DAY_OF_YEAR, -1)
    val yesterday = then.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        then.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    if (yesterday) return labels.yesterday
    val days = (now - time) / (24L * 60L * 60L * 1000L)
    return when {
        days <= 7 -> labels.thisWeek
        days <= 31 -> labels.thisMonth
        else -> labels.older
    }
}

/** True for a note the app made itself, which lives in its own folder rather than being an imported PDF. */
fun DocumentEntity.isNote(): Boolean = uriString.contains("/notes/")

/**
 * The five library views, as the grid they are drawn in: a grid of cards, a gallery of large cards,
 * one column of rows, narrow columns, or a timeline of rows with a rail down the side.
 */
fun libraryColumns(mode: ViewMode): GridCells = when (mode) {
    ViewMode.GRID -> GridCells.Adaptive(168.dp)
    ViewMode.GALLERY -> GridCells.Fixed(2)
    ViewMode.LIST -> GridCells.Fixed(1)
    ViewMode.COLUMNS -> GridCells.Fixed(3)
    ViewMode.TIMELINE -> GridCells.Fixed(1)
}

/** True when the mode draws documents as cards rather than as rows. */
fun ViewMode.usesCards(): Boolean = this == ViewMode.GRID || this == ViewMode.GALLERY || this == ViewMode.COLUMNS

/**
 * One entry of the timeline: a dot on the rail and the row itself. The rail is drawn here so a row
 * stays the row it always was, with the date running down the side of the whole list.
 */
@Composable
fun TimelineRow(
    first: Boolean,
    last: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(96.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(6.dp)
                        .background(if (first) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.outlineVariant)
                )
                Box(
                    modifier = Modifier
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .background(if (last) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.outlineVariant)
                )
            }
        }
        Box(Modifier.weight(1f).padding(start = 4.dp, bottom = 8.dp)) { content() }
    }
}

/** Which icon stands for a view mode, in the toolbar button and in its own menu row. */
fun viewModeIcon(mode: ViewMode) = when (mode) {
    ViewMode.GRID -> Icons.Rounded.GridView
    ViewMode.GALLERY -> Icons.Rounded.PhotoLibrary
    ViewMode.LIST -> Icons.AutoMirrored.Rounded.ViewList
    ViewMode.COLUMNS -> Icons.Rounded.ViewColumn
    ViewMode.TIMELINE -> Icons.Rounded.DateRange
}

fun viewModeLabel(mode: ViewMode): Int = when (mode) {
    ViewMode.GRID -> com.studynotes.app.R.string.view_grid
    ViewMode.GALLERY -> com.studynotes.app.R.string.view_gallery
    ViewMode.LIST -> com.studynotes.app.R.string.view_list
    ViewMode.COLUMNS -> com.studynotes.app.R.string.view_columns
    ViewMode.TIMELINE -> com.studynotes.app.R.string.view_timeline
}

fun groupLabel(group: LibraryGroup): Int = when (group) {
    LibraryGroup.NONE -> com.studynotes.app.R.string.group_none
    LibraryGroup.DATE -> com.studynotes.app.R.string.group_date
    LibraryGroup.TYPE -> com.studynotes.app.R.string.group_type
}

fun sortLabel(sort: LibrarySort): Int = when (sort) {
    LibrarySort.NAME -> com.studynotes.app.R.string.sort_name
    LibrarySort.DATE -> com.studynotes.app.R.string.sort_date
    LibrarySort.SIZE -> com.studynotes.app.R.string.sort_size
    LibrarySort.PAGES -> com.studynotes.app.R.string.sort_pages
}

/** The library's view button: the five views, how they are grouped, and what they are sorted by. */
@Composable
fun LibraryViewMenu(
    mode: ViewMode,
    group: LibraryGroup,
    sort: LibrarySort,
    descending: Boolean,
    onMode: (ViewMode) -> Unit,
    onGroup: (LibraryGroup) -> Unit,
    onSort: (LibrarySort) -> Unit,
    onToggleDirection: () -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(
                imageVector = viewModeIcon(mode),
                contentDescription = stringResource(com.studynotes.app.R.string.library_view)
            )
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            ViewMode.entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(stringResource(viewModeLabel(entry))) },
                    leadingIcon = { Icon(viewModeIcon(entry), contentDescription = null) },
                    trailingIcon = {
                        if (entry == mode) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    },
                    onClick = {
                        onMode(entry)
                        open = false
                    }
                )
            }
            HorizontalDivider()
            Text(
                text = stringResource(com.studynotes.app.R.string.library_group),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 2.dp)
            )
            LibraryGroup.entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(stringResource(groupLabel(entry))) },
                    trailingIcon = {
                        if (entry == group) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    },
                    onClick = {
                        onGroup(entry)
                        open = false
                    }
                )
            }
            HorizontalDivider()
            Text(
                text = stringResource(com.studynotes.app.R.string.library_sort),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 2.dp)
            )
            LibrarySort.entries.forEach { entry ->
                DropdownMenuItem(
                    text = { Text(stringResource(sortLabel(entry))) },
                    trailingIcon = {
                        if (entry == sort) {
                            Icon(Icons.Rounded.Check, contentDescription = null)
                        }
                    },
                    onClick = {
                        onSort(entry)
                        open = false
                    }
                )
            }
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(
                            if (descending) {
                                com.studynotes.app.R.string.sort_descending
                            } else {
                                com.studynotes.app.R.string.sort_ascending
                            }
                        )
                    )
                },
                onClick = {
                    onToggleDirection()
                    open = false
                }
            )
        }
    }
}
