package com.machm.cctv

// Data class untuk informasi video kamera
data class CctvVideo(
    val id: String,
    val name: String,
    val rtspUrl: String,
    val thumbnailUrl: String? = null
)

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder

data class CctvControlIcon(
    val icon: ImageBitmap,
    val contentDescription: String,
    val onClick: () -> Unit,
    val enabled: Boolean = true
)

@Composable
fun CctvControlPanel(
    cameras: List<CctvVideo>,
    onDelete: (videoId: String) -> Unit,
    onShare: (videoId: String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Video count
        Text(
            text = "${cameras.size} videos",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Center: Status
        Box(
            modifier = Modifier
                .width(80.dp)
                .height(32.dp)
                .background(
                    if (cameras.isEmpty())
                        MaterialTheme.colorScheme.surface
                    else
                        MaterialTheme.colorScheme.primary
                ),
            content = {
                if (cameras.isEmpty()) {
                    Text(
                        "0",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Text(
                        "${cameras.size}",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        )

        // Right: Actions
        OutlinedButton(
            onClick = { /* Open gallery */ },
            modifier = Modifier.size(32.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Folder,
                contentDescription = "Gallery"
            )
        }
    }
}