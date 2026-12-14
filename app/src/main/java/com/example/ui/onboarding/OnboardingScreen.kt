package com.example.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.model.AccentPreset
import com.example.core.model.AetherThemeId
import com.example.core.model.LauncherSettings
import com.example.core.util.SystemLauncherUtils
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.themeSpecFor
import com.example.ui.theme.toColors

@Composable
fun OnboardingScreen(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit,
    onRequestDefaultLauncher: () -> Unit,
    onComplete: () -> Unit
) {
    val context = LocalContext.current
    val tokens = LocalAetherTokens.current
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 6
    val isDefault = SystemLauncherUtils.isDefaultLauncher(context)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        tokens.cardSurface,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
            .statusBarsPadding()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .padding(horizontal = 24.dp, vertical = 18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(totalSteps) { idx ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == step) 22.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx <= step) tokens.accent else MaterialTheme.colorScheme.outline
                                )
                        )
                    }
                }
                TextButton(
                    onClick = onComplete,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text("Skip")
                }
            }

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    when (currentStep) {
                        0 -> WelcomeStep()
                        1 -> FeaturesOverviewStep()
                        2 -> ThemeSelectionStep(settings, onUpdateSettings)
                        3 -> HomePreferencesStep(settings, onUpdateSettings)
                        4 -> PermissionsOverviewStep()
                        else -> DefaultLauncherStep(
                            isDefault = isDefault,
                            onRequestDefaultLauncher = onRequestDefaultLauncher
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OutlinedButton(onClick = { step-- }) {
                        Text("Back")
                    }
                } else {
                    Spacer(Modifier.width(80.dp))
                }

                Button(
                    onClick = {
                        if (step < totalSteps - 1) step++ else onComplete()
                    },
                    modifier = Modifier.testTag("onboarding_next_button")
                ) {
                    Text(if (step < totalSteps - 1) "Continue" else "Enter AETHER")
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeStep() {
    val tokens = LocalAetherTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_aether_icon_fg_1797232583581),
            contentDescription = "AETHER Launcher Emblem",
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(30.dp))
                .border(1.dp, tokens.glassBorder, RoundedCornerShape(30.dp))
        )
        Spacer(Modifier.height(24.dp))
        Text(
            text = "Welcome to AETHER",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Your Space. Your Style. Your Control.",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = tokens.accent,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = "A fast, deeply customizable native Android home launcher built with crisp glassmorphism, real Android widgets, 10 distinct themes, and private biometric app protection.",
            fontFamily = PlusJakartaSansFontFamily,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun FeaturesOverviewStep() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Designed for Speed & Control",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        FeatureRowCard(
            icon = Icons.Rounded.Widgets,
            title = "10 Stylish Widgets & Netrokona Weather",
            subtitle = "Real Android widgets alongside customizable clock styles and live Open-Meteo Netrokona weather."
        )
        FeatureRowCard(
            icon = Icons.Rounded.Apps,
            title = "Custom App List & Instant Search",
            subtitle = "Independent drawer backgrounds, customizable search bar, categories, and custom app icons."
        )
        FeatureRowCard(
            icon = Icons.Rounded.Lock,
            title = "Biometric Hidden Apps Vault",
            subtitle = "Hide sensitive apps from home & drawer behind Keystore-backed PIN or fingerprint."
        )
        FeatureRowCard(
            icon = Icons.Rounded.TouchApp,
            title = "Home & App List Gestures",
            subtitle = "Multi-finger taps, directional swipes, and global swipe-down from anywhere in the app list."
        )
    }
}

@Composable
private fun ThemeSelectionStep(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Palette, contentDescription = null, tint = LocalAetherTokens.current.accent)
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Choose Your Theme",
                fontFamily = SpaceGroteskFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text("10 Modern Themes", fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AetherThemeId.entries) { theme ->
                val spec = themeSpecFor(theme)
                FilterChip(
                    selected = settings.selectedTheme == theme,
                    onClick = { onUpdateSettings { it.copy(selectedTheme = theme) } },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(spec.primaryAccent)
                        )
                    },
                    label = { Text(theme.title) }
                )
            }
        }

        Text("Accent Color", fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(AccentPreset.entries) { preset ->
                val (c1, _) = preset.toColors()
                val selected = !settings.useCustomAccent && settings.accentPreset == preset
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(c1)
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) Color.White else Color.Transparent,
                                shape = CircleShape
                            )
                            .clickable {
                                onUpdateSettings { it.copy(useCustomAccent = false, accentPreset = preset) }
                            }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(preset.label.substringBefore(" "), fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun HomePreferencesStep(
    settings: LauncherSettings,
    onUpdateSettings: ((LauncherSettings) -> LauncherSettings) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Home Screen Layout",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text("Grid Columns: ${settings.gridColumns}", fontWeight = FontWeight.Medium)
        Slider(
            value = settings.gridColumns.toFloat(),
            onValueChange = { v -> onUpdateSettings { it.copy(gridColumns = v.toInt()) } },
            valueRange = 3f..6f,
            steps = 2
        )
        Text("Grid Rows: ${settings.gridRows}", fontWeight = FontWeight.Medium)
        Slider(
            value = settings.gridRows.toFloat(),
            onValueChange = { v -> onUpdateSettings { it.copy(gridRows = v.toInt()) } },
            valueRange = 4f..7f,
            steps = 2
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show App Labels on Home")
            Switch(
                checked = settings.showHomeLabels,
                onCheckedChange = { v -> onUpdateSettings { it.copy(showHomeLabels = v) } }
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show Clock & Netrokona Weather")
            Switch(
                checked = settings.clockEnabled,
                onCheckedChange = { v -> onUpdateSettings { it.copy(clockEnabled = v) } }
            )
        }
    }
}

@Composable
private fun PermissionsOverviewStep() {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Privacy-First Permissions",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "AETHER requests no intrusive permissions. Netrokona weather uses Open-Meteo without GPS tracking, and media selection uses the zero-permission Photo Picker.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FeatureRowCard(
            icon = Icons.Rounded.Shield,
            title = "Zero Location Tracking",
            subtitle = "Built-in Netrokona, Bangladesh weather runs directly without accessing your GPS location."
        )
        FeatureRowCard(
            icon = Icons.Rounded.TouchApp,
            title = "Accessibility Service (Optional)",
            subtitle = "Only used if you enable Double Tap to Sleep or Recent Apps gesture. Never reads screen text."
        )
    }
}

@Composable
private fun DefaultLauncherStep(
    isDefault: Boolean,
    onRequestDefaultLauncher: () -> Unit
) {
    val tokens = LocalAetherTokens.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = if (isDefault) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
            contentDescription = null,
            tint = tokens.accent,
            modifier = Modifier.size(64.dp)
        )
        Text(
            text = if (isDefault) "AETHER is Your Default Home" else "Set AETHER as Default Launcher",
            fontFamily = SpaceGroteskFontFamily,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (isDefault) {
                "Pressing the system Home button will bring you right back to your AETHER space."
            } else {
                "Open Android's Home app selector to choose AETHER Launcher. You can also do this later from Settings."
            },
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (!isDefault) {
            Button(
                onClick = onRequestDefaultLauncher,
                modifier = Modifier.testTag("onboarding_set_default_btn")
            ) {
                Text("Choose Default Home App")
            }
        }
    }
}

@Composable
private fun FeatureRowCard(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    val tokens = LocalAetherTokens.current
    Surface(
        color = tokens.cardSurface,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = tokens.accent, modifier = Modifier.size(26.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
