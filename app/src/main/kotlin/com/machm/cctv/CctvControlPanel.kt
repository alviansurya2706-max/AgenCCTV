package com.machm.cctv

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntOffset

data class CctvControlIcon(
    val icon: androidx.compose.ui.graphics.Bitmap,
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
        horizontalArrangement = Arrangement.spaceBetween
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
                imageVector = androidx.compose.material.icons.Filled.Folder,
                contentDescription = "Gallery"
            )
        }
    }
}