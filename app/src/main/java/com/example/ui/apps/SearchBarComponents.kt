package com.example.ui.apps

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.LauncherSettings
import com.example.core.model.SearchBarPosition
import com.example.core.model.SearchIconStyle
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.computeContrastMutedTextColor
import com.example.ui.theme.computeContrastTextColor

@Composable
fun LauncherSearchBar(
    settings: LauncherSettings,
    query: String,
    readOnly: Boolean = false,
    focusRequester: FocusRequester? = null,
    onQueryChange: (String) -> Unit = {},
    onSubmitSearch: () -> Unit = {},
    onReadOnlyClick: () -> Unit = {},
    trailingContent: @Composable (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val tokens = LocalAetherTokens.current
    val baseBgColor = if (settings.searchBarUseThemeBg) {
        tokens.cardElevated
    } else {
        Color(settings.searchBarBgColorHex)
    }
    val alpha = settings.searchBarAlpha.coerceIn(0.12f, 0.98f)
    val effectiveBg = baseBgColor.copy(alpha = alpha)

    val textColor = if (settings.searchUseAutoTextColor) {
        computeContrastTextColor(baseBgColor)
    } else {
        Color(settings.searchTextColorHex)
    }
    val mutedColor = if (settings.searchUseAutoTextColor) {
        computeContrastMutedTextColor(baseBgColor)
    } else {
        textColor.copy(alpha = 0.65f)
    }

    val cornerDp = settings.searchBarCornerRadiusDp.coerceIn(4, 36).dp
    val shape = RoundedCornerShape(cornerDp)
    val barHeight = settings.searchBarHeightDp.coerceIn(40, 68).dp
    val widthFrac = settings.searchBarWidthFraction.coerceIn(0.65f, 1.0f)
    val floatingPad = if (settings.searchBarPosition == SearchBarPosition.FLOATING) 10.dp else 0.dp

    val blurActive = settings.searchBarBlurDp >= 2f &&
        !settings.glassLowPowerFallback &&
        !settings.reducedMotion &&
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = floatingPad)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(widthFrac)
                .height(barHeight)
                .clip(shape)
                .then(if (readOnly) Modifier.clickable(onClick = onReadOnlyClick) else Modifier)
        ) {
            // Dedicated backdrop layer so blur never blurs text
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(effectiveBg)
                    .then(
                        if (blurActive) {
                            Modifier.blur((settings.searchBarBlurDp * 0.35f).coerceIn(1f, 8f).dp)
                        } else {
                            Modifier
                        }
                    )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border(1.dp, tokens.glassBorder, shape)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp)
            ) {
                when (settings.searchIconStyle) {
                    SearchIconStyle.SEARCH -> {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search apps",
                            tint = textColor.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    SearchIconStyle.SPARKLE -> {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Search apps",
                            tint = tokens.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    SearchIconStyle.TUNE -> {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Filter apps",
                            tint = tokens.accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    SearchIconStyle.MINIMAL -> {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(tokens.accent)
                        )
                        Spacer(Modifier.width(10.dp))
                    }
                    SearchIconStyle.NONE -> Unit
                }

                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier.weight(1f)
                ) {
                    val placeholder = settings.searchPlaceholderText.ifBlank { "Search apps…" }
                    if (query.isEmpty()) {
                        Text(
                            text = placeholder,
                            fontFamily = PlusJakartaSansFontFamily,
                            fontSize = settings.searchTextSizeSp.coerceIn(12, 22).sp,
                            color = mutedColor,
                            maxLines = 1
                        )
                    }
                    if (!readOnly) {
                        val fieldMod = Modifier
                            .fillMaxWidth()
                            .let { m -> if (focusRequester != null) m.focusRequester(focusRequester) else m }
                            .testTag("drawer_search_input")
                        BasicTextField(
                            value = query,
                            onValueChange = onQueryChange,
                            singleLine = true,
                            cursorBrush = SolidColor(tokens.accent),
                            textStyle = TextStyle(
                                fontFamily = PlusJakartaSansFontFamily,
                                fontSize = settings.searchTextSizeSp.coerceIn(12, 22).sp,
                                color = textColor
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
                            modifier = fieldMod
                        )
                    }
                }

                if (!readOnly && settings.searchShowClearButton && query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") },
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("clear_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = mutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (trailingContent != null) {
                    trailingContent()
                }
            }
        }
    }
}
