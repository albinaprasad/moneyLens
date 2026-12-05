
package com.moneyManager.moneylens.ui.Settings

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

// Color Palette
val DarkHeaderBg = Color(0xFF1C1C1E)
val DarkCardBg = Color(0xFF262629)
val DarkIconButtonBg = Color(0xFF2C2C2E)
val LightContentBg = Color(0xFFFAFAFA)
val CardBorderColor = Color(0xFFEEEEEE)
val TextPrimaryDark = Color(0xFF1E293B)
val TextSecondaryLight = Color(0xFFA1A1AA)
val IconTintDark = Color(0xFF334155)
val SwitchActiveColor = Color(0xFF10B981)

data class QuickSettingToggle(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val initialState: Boolean
)

data class SettingsMenuItem(
    val title: String,
    val icon: ImageVector,
    val subtitle: String? = null,
    val onClick: () -> Unit = {}
)


@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsScreen(
    onBackClick: () -> Unit = {},
    onActionClick: () -> Unit = {},
    viewModel: SettingsViewmodal = hiltViewModel()
) {
    val offlineAiState by viewModel.offlineAiState.collectAsStateWithLifecycle()


    val bottomMenuItems = remember {
        listOf(
            SettingsMenuItem(
                "Invite Friends",
                Icons.Outlined.PersonAdd,
                "Earn $10 per referral"
            ),
            SettingsMenuItem(
                "Rate Us",
                Icons.Outlined.StarOutline,
                "Love the app? Let us know"
            ),
            SettingsMenuItem(
                "Feedback",
                Icons.Outlined.RateReview,
                "Share your thoughts"
            ),
            SettingsMenuItem(
                "FAQ",
                Icons.AutoMirrored.Outlined.HelpOutline,
                "Common questions answered"
            ),
            SettingsMenuItem(
                "About",
                Icons.Outlined.Info,
                "Version 2.4.1 (Build 108)"
            )
        )
    }

    val expressiveShapes = remember {
        listOf(
            MaterialShapes.Pentagon,
            MaterialShapes.Clover4Leaf,
            MaterialShapes.Cookie9Sided,
            MaterialShapes.SoftBurst,
            MaterialShapes.Sunny,
            MaterialShapes.Cookie4Sided,
            MaterialShapes.Clover8Leaf
        )
    }

    // Custom slow progress driver (3 seconds per shape morph = 15s full cycle)
    val infiniteTransition = rememberInfiniteTransition(label = "SlowExpressiveMorph")
    val slowProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 1000 * expressiveShapes.size,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "MorphProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LightContentBg)
    ) {

        // HEADER
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(DarkHeaderBg)
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    CircularHeaderButton(
                        icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Back",
                        onClick = onBackClick
                    )

                    Text(
                        text = "Settings",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    CircularHeaderButton(
                        icon = Icons.Outlined.Tune,
                        contentDescription = "Preferences",
                        onClick = onActionClick
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {

                    LoadingIndicator(
                        progress = { slowProgress },
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xFF0057E7),
                        polygons = expressiveShapes
                    )

                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Profile Avatar",
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "App Preferences",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Janeper01@gmail.com • Pro Plan",
                    color = TextSecondaryLight,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

            }
        }

        // SETTINGS LIST
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(
                top = 24.dp,
                bottom = 32.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // OFFLINE AI CARD

            item {
                OfflineAiCard(
                    isModelDownloaded = offlineAiState.isModelDownloaded,
                    isDownloading = offlineAiState.isDownloading,
                    downloadProgress = offlineAiState.downloadProgress,
                    onDownloadClick = viewModel::downloadModel
                )
            }

            if (offlineAiState.errorMessage != null) {
                item {
                    Text(
                        text = offlineAiState.errorMessage.orEmpty(),
                        color = Color.Red,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }



            items(bottomMenuItems) { menuItem ->
                SettingsSelectionRow(item = menuItem)
            }
        }
    }
}

// HEADER BUTTON
@Composable
private fun CircularHeaderButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(DarkIconButtonBg)
            .border(
                1.dp,
                Color.White.copy(alpha = 0.08f),
                CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

// OFFLINE AI CARD
@Composable
private fun OfflineAiCard(
    isModelDownloaded: Boolean,
    isDownloading: Boolean,
    downloadProgress: Int,
    onDownloadClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorderColor),
        shadowElevation = 0.5.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Outlined.CloudDownload,
                    contentDescription = "Offline AI",
                    tint = IconTintDark,
                    modifier = Modifier.size(26.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {

                    Text(
                        text = "Offline AI",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimaryDark
                    )

                    Text(
                        text = "Gemma 3 1B",
                        fontSize = 13.sp,
                        color = Color(0xFF94A3B8)
                    )
                }

                Text(
                    text = when {
                        isModelDownloaded -> "Ready"
                        isDownloading -> "Downloading"
                        else -> "Not installed"
                    },
                    color = when {
                        isModelDownloaded -> Color(0xFF10B981)
                        isDownloading -> Color(0xFF2563EB)
                        else -> Color(0xFF94A3B8)
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "Download the AI model once to understand and create transactions completely offline.",
                fontSize = 13.sp,
                color = Color(0xFF64748B)
            )

            if (isDownloading) {

                LinearProgressIndicator(
                    progress = { downloadProgress / 100f },
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF2563EB)
                )

                Text(
                    text = "$downloadProgress% downloaded",
                    fontSize = 12.sp,
                    color = Color(0xFF64748B)
                )
            }

            if (!isModelDownloaded) {

                Button(
                    onClick = onDownloadClick,
                    enabled = !isDownloading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1C1C1E)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {

                    if (isDownloading) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("Downloading...")

                    } else {
                        Text("Download AI Model")
                    }
                }

            } else {

                Text(
                    text = "Your AI model is ready to use offline.",
                    color = Color(0xFF10B981),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Text(
                text = "Download size: approximately 557 MB",
                fontSize = 11.sp,
                color = Color(0xFF94A3B8)
            )
        }
    }
}

// SETTINGS MENU ROW
@Composable
private fun SettingsSelectionRow(item: SettingsMenuItem) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { item.onClick() },
        shape = RoundedCornerShape(16.dp),
        color = Color.White,
        border = BorderStroke(1.dp, CardBorderColor),
        shadowElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = IconTintDark,
                modifier = Modifier.size(22.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    color = TextPrimaryDark,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                if (item.subtitle != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.subtitle,
                        color = Color(0xFF94A3B8),
                        fontSize = 12.sp
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Navigate",
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun SettingsScreenPreview() {
    MaterialTheme {
        SettingsScreen()
    }
}
