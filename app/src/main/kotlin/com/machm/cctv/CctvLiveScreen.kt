package com.machm.cctv

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth

// ==== Calm Kit Reusable Components ====

@Composable
fun CalmPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = true,
    icon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(56.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp), // Full pill
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) androidx.compose.ui.graphics.Color(0xFF6B7F6E) else androidx.compose.ui.Color(0xFFFFFFFF),
            contentColor = if (isPrimary) androidx.compose.ui.Color(0xFFFFFFFF) else androidx.compose.ui.graphics.Color(0xFF6B7F6E)
        ),
        elevation = androidx.compose.material3.ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = text, style = MaterialTheme.typography.labelLarge)
            if (icon != null) {
                Spacer(Modifier.width(8.dp))
                Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun CalmCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    androidx.compose.material3.Card(
        modifier = modifier,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
        colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = androidx.compose.ui.Color(0xFFFFF2EE)),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp),
        content = content
    )
}

@Composable
fun CalmSegmentedTab(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        color = androidx.compose.ui.Color(0xFFF0EFEA) // Slightly darker Ivory
    ) {
        androidx.compose.foundation.layout.Row(modifier = Modifier.padding(4.dp)) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                androidx.compose.material3.Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOptionSelected(option) },
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(24.dp),
                    color = if (isSelected) androidx.compose.ui.Color(0xFF6B7F6E) else androidx.compose.ui.Color.Transparent
                ) {
                    androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
                        androidx.compose.material3.Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) androidx.compose.ui.Color(0xFFFFFFFF) else androidx.compose.ui.graphics.Color(0xFF748678)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalmBottomNav(
    selectedItem: Int,
    onItemSelected: (Int) -> Unit
) {
    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(32.dp),
        color = androidx.compose.ui.Color.White,
        shadowElevation = 8.dp
    ) {
        androidx.compose.foundation.layout.Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                androidx.compose.material.icons.Icons.Outlined.Home to "Home",
                androidx.compose.material.icons.Icons.Outlined.Search to "Search",
                androidx.compose.material.icons.Icons.Outlined.FavoriteBorder to "Favorites",
                androidx.compose.material.icons.Icons.Outlined.Settings to "Settings"
            )
            items.forEachIndexed { index, (icon, label) ->
                val isSelected = selectedItem == index
                androidx.compose.foundation.layout.Column(
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onItemSelected(index) }
                ) {
                    androidx.compose.material3.Icon(
                        icon,
                        contentDescription = label,
                        tint = if (isSelected) androidx.compose.ui.graphics.Color(0xFF6B7F6E) else androidx.compose.ui.Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    androidx.compose.material3.Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) androidx.compose.ui.graphics.Color(0xFF6B7F6E) else androidx.compose.ui.Color.Gray
                    )
                }
            }
        }
    }
}

// ==== Main Screen Implementation ====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CctvLiveScreen(viewModel: CctvViewModel = viewModel()) {
    val userAccount by viewModel.userAccount.collectAsState()
    val cameraState by viewModel.cameraState.collectAsState()
    val selectedCamera by viewModel.selectedCamera.collectAsState()
    val userCameras by remember { derivedStateOf { viewModel.getCamerasForCurrentUser() } }

    var selectedTab by remember { mutableStateOf("Home") }
    var bottomNavIndex by remember { mutableStateOf(0) }

    androidx.compose.material3.Scaffold(
        bottomBar = { CalmBottomNav(bottomNavIndex) { bottomNavIndex = it } },
        containerColor = androidx.compose.ui.Color(0xFFF4F2EE) // Ivory
    ) { padding ->
        androidx.compose.foundation.layout.Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            androidx.compose.foundation.layout.Spacer(Modifier.height(32.dp))

            // App Title
            androidx.compose.material3.Text(
                text = "CALM / CCTV",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            androidx.compose.material3.Text(
                text = "AGEN CCTV ALPHA 1.1",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = androidx.compose.ui.Color(0xFFC9BDAF) // Sand
            )

            androidx.compose.foundation.layout.Spacer(Modifier.height(40.dp))

            // Profile Card (Ref #06)
            CalmCard(modifier = Modifier.fillMaxWidth()) {
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(androidx.compose.ui.Color(0xFFC9BDAF)), // Sand
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Text(
                            text = userAccount?.getUserInitials(),
                            color = androidx.compose.ui.Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.width(16.dp))
                    androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
                        androidx.compose.material3.Text(
                            text = userAccount?.displayName ?: "Guest User",
                            style = MaterialTheme.typography.titleMedium
                        )
                        androidx.compose.material3.Text(
                            text = userAccount?.email ?: "Not signed in",
                            style = MaterialTheme.typography.bodySmall,
                            color = androidx.compose.ui.Color.Gray
                        )
                    }
                    androidx.compose.material3.IconButton(onClick = { if (userAccount?.isSignedIn == true) viewModel.signOut() else viewModel.signInWithGoogle() }) {
                        androidx.compose.material3.Icon(
                            if (userAccount?.isSignedIn == true) androidx.compose.material.icons.Icons.Default.Logout else androidx.compose.material.icons.Icons.Default.Login,
                            contentDescription = null,
                            tint = androidx.compose.ui.graphics.Color(0xFF6B7F6E) // Sage
                        )
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))

            // Segmented Tabs (Ref #09)
            CalmSegmentedTab(
                options = listOf("Home", "Projects", "Profile"),
                selectedOption = selectedTab,
                onOptionSelected = { selectedTab = it }
            )

            androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))

            // Live Stream Area (Neomorphic look)
            CalmCard(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxSize().background(androidx.compose.ui.Color(0xFFD9E1D9)), // Mist
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedCamera != null && viewModel.isConnected.collectAsState().value) {
                        androidx.compose.material3.Text("Live Stream: ${selectedCamera?.name}", style = MaterialTheme.typography.titleMedium)
                    } else {
                        androidx.compose.foundation.layout.Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
                            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Outlined.VideocamOff, null, Modifier.size(48.dp), tint = androidx.compose.ui.graphics.Color(0xFF6B7F6E)) // Sage
                            androidx.compose.material3.Text("No Active Stream", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            androidx.compose.foundation.layout.Spacer(Modifier.height(24.dp))

            // Progress Bar Example (Ref #07) - Cloud Sync
            androidx.compose.material3.Text("Cloud Sync Status", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
            CalmCard(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                androidx.compose.foundation.layout.Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    androidx.compose.foundation.layout.Box(
                        modifier = Modifier
                            .height(12.dp)
                            .weight(1f)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                            .background(androidx.compose.ui.Color(0xFFE5E5E0))
                    ) {
                        androidx.compose.foundation.layout.Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.72f) // 72% from image
                                .background(androidx.compose.ui.graphics.Color(0xFF6B7F6E)) // Sage
                        )
                    }
                    androidx.compose.foundation.layout.Spacer(Modifier.width(16.dp))
                    androidx.compose.material3.Text("72%", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Camera List
            androidx.compose.material3.Text("My Cameras", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 16.dp))

            if (userCameras.isEmpty()) {
                CalmCard(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                    androidx.compose.material3.Text(
                        "No cameras added yet.",
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = androidx.compose.ui.Color.Gray
                    )
                }
            } else {
                userCameras.forEach { camera ->
                    CalmCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        androidx.compose.foundation.layout.Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Outlined.CameraAlt, null, tint = androidx.compose.ui.graphics.Color(0xFF6B7F6E)) // Sage
                            androidx.compose.foundation.layout.Spacer(Modifier.width(16.dp))
                            androidx.compose.material3.Text(camera.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            androidx.compose.material3.IconButton(onClick = { viewModel.connectCamera(androidx.compose.runtime.cctv.IpCamera(camera.id, camera.name, camera.rtspUrl)) }) {
                                androidx.compose.material3.Icon(androidx.compose.material.icons.Icons.Outlined.PlayCircle, null, tint = androidx.compose.ui.graphics.Color(0xFF6B7F6E)) // Sage
                            }
                        }
                    }
                }
            }

            // Actions (Ref #03)
            androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)) {
                CalmPillButton(
                    text = "Start Scan",
                    onClick = { viewModel.startOnvifDiscovery() },
                    modifier = Modifier.weight(1f),
                    icon = androidx.compose.material3.Icons.Default.ArrowForward
                )
                CalmPillButton(
                    text = "Settings",
                    onClick = { /* Navigate */ },
                    modifier = Modifier.weight(1f),
                    isPrimary = false
                )
            }

            androidx.compose.foundation.layout.Spacer(Modifier.height(32.dp))
        }
    }
}