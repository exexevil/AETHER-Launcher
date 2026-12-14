package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.core.model.IconShapeOption
import com.example.core.model.InstalledApp
import com.example.ui.theme.LocalAetherTokens
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.toComposeShape

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppIconTile(
    app: InstalledApp,
    iconSize: Dp,
    labelSizeSp: Int,
    showLabel: Boolean,
    iconShape: IconShapeOption,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier,
    labelColor: Color = Color.White,
    isSelectedForMove: Boolean = false,
    itemHeightDp: Int = 0,
    itemPaddingDp: Int = 4,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onLongClickWithBounds: ((Rect?) -> Unit)? = null
) {
    val tokens = LocalAetherTokens.current
    var boundsInRoot by remember { mutableStateOf<Rect?>(null) }

    val interactionSource = remember { MutableInteractionSource() }
    val scale = if (reducedMotion) {
        if (isSelectedForMove) 1.06f else 1f
    } else {
        val isPressed by interactionSource.collectIsPressedAsState()
        val animated by animateFloatAsState(
            targetValue = when {
                isPressed -> 0.90f
                isSelectedForMove -> 1.08f
                else -> 1f
            },
            animationSpec = spring(dampingRatio = 0.68f, stiffness = 520f),
            label = "app_icon_press_scale"
        )
        animated
    }

    val shape = remember(iconShape) { iconShape.toComposeShape() }
    val imageBitmap = app.iconImageBitmap ?: remember(app.iconBitmap) { app.iconBitmap?.asImageBitmap() }
    val labelStyle = remember(labelSizeSp, labelColor) {
        TextStyle(
            fontFamily = PlusJakartaSansFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = labelSizeSp.sp,
            color = labelColor,
            shadow = Shadow(
                color = Color(0x99000000),
                offset = Offset(0f, 1.5f),
                blurRadius = 4f
            )
        )
    }

    val vPad = itemPaddingDp.coerceIn(0, 16).dp
    val hPad = itemPaddingDp.coerceIn(0, 12).dp

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .then(
                if (itemHeightDp > 0) Modifier.heightIn(min = itemHeightDp.dp) else Modifier
            )
            .onGloballyPositioned { coords ->
                boundsInRoot = coords.boundsInRoot()
            }
            .testTag("app_tile_${app.packageName}")
            .graphicsLayer {
                if (scale != 1f) {
                    scaleX = scale
                    scaleY = scale
                }
            }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    if (onLongClickWithBounds != null) {
                        onLongClickWithBounds(boundsInRoot)
                    } else {
                        onLongClick()
                    }
                }
            )
            .padding(horizontal = hPad, vertical = vPad)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(iconSize)
                .then(
                    if (!reducedMotion && !tokens.glassLowPowerFallback) {
                        Modifier.shadow(elevation = if (isSelectedForMove) 10.dp else 3.dp, shape = shape, clip = false)
                    } else Modifier
                )
                .clip(shape)
                .background(Color(0x22FFFFFF))
                .then(
                    if (isSelectedForMove) {
                        Modifier.border(2.dp, tokens.accent, shape)
                    } else {
                        Modifier
                    }
                )
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = app.displayLabel,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            if (app.customIconPath != null) {
                                scaleX = app.customIconScale
                                scaleY = app.customIconScale
                                translationX = app.customIconOffsetX * size.width * 0.4f
                                translationY = app.customIconOffsetY * size.height * 0.4f
                            }
                        }
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = app.displayLabel,
                    tint = Color.White,
                    modifier = Modifier.size(iconSize * 0.55f)
                )
            }
        }

        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = app.displayLabel,
                style = labelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
