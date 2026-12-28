package com.machm.cctv

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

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
        shape = RoundedCornerShape(28.dp), // Full pill
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) Sage else Color.White,
            contentColor = if (isPrimary) Color.White else Sage
        ),
        border = if (!isPrimary) BorderStroke(1.dp, Mist) else null,
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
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
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        content = content
    )
}

@Composable
fun CalmSegmentedTab(
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFF0EFEA) // Slightly darker Ivory
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            options.forEach { option ->
                val isSelected = option == selectedOption
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable { onOptionSelected(option) },
                    shape = RoundedCornerShape(24.dp),
                    color = if (isSelected) Sage else Color.Transparent
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) Color.White else CalmInk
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(32.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Icons.Outlined.Home to "Home",
                Icons.Outlined.Search to "Search",
                Icons.Outlined.FavoriteBorder to "Favorites",
                Icons.Outlined.Settings to "Settings"
            )
            items.forEachIndexed { index, (icon, label) ->
                val isSelected = selectedItem == index
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.clickable { onItemSelected(index) }
                ) {
                    Icon(
                        icon,
                        contentDescription = label,
                        tint = if (isSelected) Sage else Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) Sage else Color.Gray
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

    Scaffold(
        bottomBar = { CalmBottomNav(bottomNavIndex) { bottomNavIndex = it } },
        containerColor = Ivory
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(32.dp))

            // App Title
            Text(
                text = "CALM / CCTV",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Text(
                text = "AGEN CCTV ALPHA 1.1",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = Sand
            )

            Spacer(Modifier.height(40.dp))

            // Profile Card (Ref #06)
            CalmCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Sand),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            viewModel.getUserInitials(),
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userAccount?.displayName ?: "Guest User",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = userAccount?.email ?: "Not signed in",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                    IconButton(onClick = { if (userAccount?.isSignedIn == true) viewModel.signOut() else viewModel.signInWithGoogle() }) {
                        Icon(
                            if (userAccount?.isSignedIn == true) Icons.Default.Logout else Icons.Default.Login,
                            contentDescription = null,
                            tint = Sage
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Segmented Tabs (Ref #09)
            CalmSegmentedTab(
                options = listOf("Home", "Projects", "Profile"),
                selectedOption = selectedTab,
                onOptionSelected = { selectedTab = it }
            )

            Spacer(Modifier.height(24.dp))

            // Live Stream Area (Neomorphic look)
            CalmCard(modifier = Modifier.fillMaxWidth().height(220.dp)) {
                Box(
                    modifier = Modifier.fillMaxSize().background(Mist),
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedCamera != null && viewModel.isConnected.collectAsState().value) {
                        Text("Live Stream: ${selectedCamera?.name}", style = MaterialTheme.typography.titleMedium)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Outlined.VideocamOff, null, Modifier.size(48.dp), tint = Sage)
                            Text("No Active Stream", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Progress Bar Example (Ref #07) - Cloud Sync
            Text("Cloud Sync Status", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(bottom = 8.dp))
            CalmCard(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .height(12.dp)
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFE5E5E0))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(0.72f) // 72% from image
                                .background(Sage)
                        )
                    }
                    Spacer(Modifier.width(16.dp))
                    Text("72%", style = MaterialTheme.typography.labelSmall)
                }
            }

            // Camera List
            Text("My Cameras", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(bottom = 16.dp))

            if (userCameras.isEmpty()) {
                CalmCard(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
                    Text(
                        "No cameras added yet.",
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.Gray
                    )
                }
            } else {
                userCameras.forEach { camera ->
                    CalmCard(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Outlined.CameraAlt, null, tint = Sage)
                            Spacer(Modifier.width(16.dp))
                            Text(camera.name, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            IconButton(onClick = { viewModel.connectCamera(IpCamera(camera.id, camera.name, camera.rtspUrl)) }) {
                                Icon(Icons.Outlined.PlayCircle, null, tint = Sage)
                            }
                        }
                    }
                }
            }

            // Actions (Ref #03)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CalmPillButton(
                    text = "Start Scan",
                    onClick = { viewModel.startOnvifDiscovery() },
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.ArrowForward
                )
                CalmPillButton(
                    text = "Settings",
                    onClick = { /* Navigate */ },
                    modifier = Modifier.weight(1f),
                    isPrimary = false
                )
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}