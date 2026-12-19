package app.temposhift.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.temposhift.R
import app.temposhift.player.PlayerState

/**
 * Replaces the library's top bar while songs are marked: a close button, "N selected" and a menu with
 * Share, Add to playlist, Delete from device and Select all. It reaches up behind the status bar.
 */
@Composable
fun SelectionBar(state: PlayerState, host: SongMenuHost, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var menu by remember { mutableStateOf(false) }
    // keeps the last number while the bar slides away, so it never flashes "0 selected"
    val shown = remember { mutableIntStateOf(0) }
    if (state.selectedIds.isNotEmpty()) shown.intValue = state.selectedIds.size

    Row(
        modifier
            .fillMaxWidth()
            .background(lerp(BG, ACCENT, 0.2f))
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(56.dp)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { state.clearSelection() }) {
            Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.cd_clear_selection))
        }
        Text(
            stringResource(R.string.selected_count, shown.intValue),
            fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 8.dp)
        )
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(Icons.Filled.MoreVert, contentDescription = stringResource(R.string.cd_more))
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_share_selected)) },
                    onClick = { menu = false; shareSongs(ctx, state.selectedSongs()); state.clearSelection() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_add_playlist)) },
                    onClick = { menu = false; host.playlistForMany = state.selectedSongs() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_delete)) },
                    onClick = { menu = false; host.deleteForMany = state.selectedSongs() }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_select_all)) },
                    onClick = { menu = false; state.selectAll() }
                )
            }
        }
    }
}
