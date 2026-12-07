package com.studynotes.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.studynotes.app.R
import com.studynotes.app.data.local.entity.DocumentEntity
import com.studynotes.app.ui.components.GlassSurface
import java.text.DateFormat
import java.util.Date

/**
 * A quick look at a file before opening it: the first page, how long it is, how big it is and when it
 * was last read. Opening from here is the same as tapping the card.
 */
@Composable
fun QuickPreviewDialog(
    document: DocumentEntity,
    onDismiss: () -> Unit,
    onOpen: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        GlassSurface(shape = RoundedCornerShape(24.dp), shadowElevation = 10.dp) {
            Column(Modifier.padding(18.dp)) {
                Text(
                    text = document.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(Modifier.padding(top = 14.dp)) {
                    Box(
                        modifier = Modifier
                            .width(150.dp)
                            .height(200.dp)
                            .clip(RoundedCornerShape(10.dp))
                    ) {
                        PdfThumbnail(
                            uriString = document.uriString,
                            targetWidthPx = 480,
                            modifier = Modifier.fillMaxWidth().height(200.dp)
                        )
                    }
                    Column(
                        modifier = Modifier
                            .padding(start = 16.dp)
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PreviewLine(
                            label = stringResource(R.string.preview_pages),
                            value = if (document.pageCount > 0) document.pageCount.toString() else "—"
                        )
                        PreviewLine(
                            label = stringResource(R.string.preview_size),
                            value = formatBytes(document.fileSizeBytes)
                        )
                        PreviewLine(
                            label = stringResource(R.string.preview_last_opened),
                            value = if (document.lastOpenedAt > 0L) {
                                DateFormat.getDateInstance(DateFormat.MEDIUM)
                                    .format(Date(document.lastOpenedAt))
                            } else {
                                stringResource(R.string.preview_never)
                            }
                        )
                        if (document.lastOpenedPage > 0) {
                            PreviewLine(
                                label = stringResource(R.string.preview_resume),
                                value = stringResource(R.string.page_indicator, document.lastOpenedPage + 1, document.pageCount)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    TextButton(onClick = onOpen) { Text(stringResource(R.string.open)) }
                }
            }
        }
    }
}

@Composable
private fun PreviewLine(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyMedium)
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "—"
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1.0) "%.1f MB".format(mb) else "${(bytes / 1024).coerceAtLeast(1)} KB"
}
