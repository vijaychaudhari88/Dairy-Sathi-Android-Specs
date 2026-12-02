package com.example.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.app.domain.format.IndianFormatters
import com.example.app.ui.theme.BarnThemeMode
import com.example.app.ui.theme.DairySathiTheme
import com.example.app.ui.theme.LocalBarnTokens
import java.time.LocalDate

enum class HomeSection(val label: String) {
    HERD("Herd (પશુધન)"),
    MILK_LOG("Milk Log (દૂધ નોંધ)"),
}

@Composable
fun HomeScreen(
    themeMode: BarnThemeMode,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
    today: LocalDate = LocalDate.now(),
) {
    val tokens = LocalBarnTokens.current
    val formattedDate = remember(today) { IndianFormatters.formatDate(today) }
    var selectedSection by remember { mutableStateOf<HomeSection?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        // Upper 60%: Title, formatted DD/MM/YYYY date, and flat status surface
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Dairy Sathi — ડેરી સાથી",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = tokens.zeroElevation,
                shadowElevation = tokens.zeroElevation,
                border = BorderStroke(tokens.borderWidth, tokens.borderColor),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "આજની તારીખ • Today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formattedDate,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.heightIn(min = tokens.minTouchTarget),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(tokens.borderWidth, tokens.borderColor),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    ) {
                        Text(
                            text = if (themeMode == BarnThemeMode.SUNLIGHT_FLAT) {
                                "4 AM Dark"
                            } else {
                                "Sunlight"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = tokens.zeroElevation,
                shadowElevation = tokens.zeroElevation,
                border = BorderStroke(tokens.borderWidth, tokens.borderColor),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = selectedSection?.label ?: "Offline Barn Ready • ઓફલાઇન તૈયાર",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = when (selectedSection) {
                            HomeSection.HERD -> "Herd registry workspace (પશુધન) will open here."
                            HomeSection.MILK_LOG -> "Sold-first milk ledger (દૂધ નોંધ) will open here."
                            null -> "Tap a bottom action with your thumb to begin."
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Bottom 40%: Dominant thumb reach zone with >= 60dp actions & +30% horizontal buffer
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Button(
                onClick = { selectedSection = HomeSection.HERD },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = tokens.zeroElevation,
                    pressedElevation = tokens.zeroElevation,
                    focusedElevation = tokens.zeroElevation,
                    hoveredElevation = tokens.zeroElevation,
                    disabledElevation = tokens.zeroElevation,
                ),
                border = BorderStroke(tokens.borderWidth, tokens.borderColor),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 18.dp),
            ) {
                Text(
                    text = "Herd  •  પશુધન",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { selectedSection = HomeSection.MILK_LOG },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 68.dp),
                shape = MaterialTheme.shapes.medium,
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = tokens.zeroElevation,
                    pressedElevation = tokens.zeroElevation,
                    focusedElevation = tokens.zeroElevation,
                    hoveredElevation = tokens.zeroElevation,
                    disabledElevation = tokens.zeroElevation,
                ),
                border = BorderStroke(tokens.borderWidth, tokens.borderColor),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onSecondary,
                ),
                contentPadding = PaddingValues(horizontal = 32.dp, vertical = 18.dp),
            ) {
                Text(
                    text = "Milk Log  •  દૂધ નોંધ",
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenSunlightPreview() {
    DairySathiTheme(mode = BarnThemeMode.SUNLIGHT_FLAT) {
        HomeScreen(
            themeMode = BarnThemeMode.SUNLIGHT_FLAT,
            onToggleTheme = {},
            today = LocalDate.of(2026, 12, 3),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenNightVisionPreview() {
    DairySathiTheme(mode = BarnThemeMode.NIGHT_VISION_4AM) {
        HomeScreen(
            themeMode = BarnThemeMode.NIGHT_VISION_4AM,
            onToggleTheme = {},
            today = LocalDate.of(2026, 12, 3),
        )
    }
}
