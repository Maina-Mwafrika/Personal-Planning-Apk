package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.bounceOnClick
import com.example.util.bounceOnPress
import com.example.util.pulseAnimation
import com.example.util.wiggleOnTap

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AndyCodedHeader(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    isSyncing: Boolean,
    lastSyncTimeFormatted: String,
    onForceSyncClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var headerWiggleTrigger by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(DarkBackground)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Dual-Color Branding Wordmark: "Andy" (#FF6B4A) + "Cided" (#4A6BFF)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .wiggleOnTap(trigger = headerWiggleTrigger) {
                        headerWiggleTrigger = !headerWiggleTrigger
                    }
                    .bounceOnClick {
                        headerWiggleTrigger = !headerWiggleTrigger
                    }
                    .testTag("app_brand_title")
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                color = AndyPrimary, // Coral Orange #FF6B4A
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp
                            )
                        ) {
                            append("Andy")
                        }
                        withStyle(
                            style = SpanStyle(
                                color = CodedPrimary, // Electric Blue #4A6BFF
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp
                            )
                        ) {
                            append("Cided")
                        }
                    }
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = CodedPrimary.copy(alpha = 0.18f),
                    shape = CircleShape
                ) {
                    Text(
                        text = "⚡ Real-time",
                        color = CodedPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Real-time Device Sync Status Pill (Pulsing dot)
            Surface(
                color = DarkSurface,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .bounceOnClick { onForceSyncClicked() }
                    .testTag("sync_status_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isSyncing) StatusAtRisk else StatusOnTrack)
                            .then(if (isSyncing) Modifier.pulseAnimation() else Modifier)
                    )

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = if (isSyncing) "Syncing..." else lastSyncTimeFormatted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.width(4.dp))

                    Icon(
                        imageVector = Icons.Default.Sync,
                        contentDescription = "Force Sync",
                        tint = CodedPrimary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            placeholder = { Text("Search coding tasks, guitar solos & notes...", fontSize = 13.sp, color = TextSecondary) },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = TextSecondary
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = CodedPrimary,
                unfocusedBorderColor = DarkSurfaceElevated,
                focusedContainerColor = DarkSurface,
                unfocusedContainerColor = DarkSurface,
                focusedTextColor = TextPrimary,
                unfocusedTextColor = TextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_input")
        )
    }
}
