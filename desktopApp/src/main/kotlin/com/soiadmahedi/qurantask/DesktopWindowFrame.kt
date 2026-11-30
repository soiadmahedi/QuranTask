package com.soiadmahedi.qurantask

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.rememberWindowState
import com.soiadmahedi.qurantask.ui.theme.QuranTaskPalette
import org.jetbrains.compose.resources.painterResource
import qurantask.shared.generated.resources.Res
import qurantask.shared.generated.resources.app_icon
import java.awt.Dimension
import java.awt.Frame
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent

/**
 * Custom undecorated desktop window frame with theme-aware title bar,
 * draggable header, taskbar-safe maximize/restore, double-click zoom,
 * and hover-animated window control buttons.
 */
@Composable
fun ApplicationScope.QuranTaskDesktopWindow(
    isDarkTheme: Boolean,
    onCloseRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        width = 1140.dp,
        height = 760.dp,
    )

    var isMaximized by remember { mutableStateOf(false) }
    var normalBounds by remember { mutableStateOf<Rectangle?>(null) }

    val cornerRadius = if (isMaximized) 0.dp else 12.dp
    val windowPadding = if (isMaximized) 0.dp else 10.dp
    val elevation = if (isMaximized) 0.dp else 4.dp

    val frameBgColor by animateColorAsState(
        targetValue = if (isDarkTheme) QuranTaskPalette.BackgroundDark else QuranTaskPalette.SurfaceLight,
        animationSpec = tween(durationMillis = 220),
    )
    val titleBarBgColor by animateColorAsState(
        targetValue = if (isDarkTheme) QuranTaskPalette.BackgroundDark else QuranTaskPalette.SurfaceVariantLight,
        animationSpec = tween(durationMillis = 220),
    )
    val borderColor = if (isDarkTheme) {
        Color(0x1FFFFFFF)
    } else {
        QuranTaskPalette.OutlineLight
    }
    val dividerColor = if (isDarkTheme) {
        Color(0x14FFFFFF)
    } else {
        QuranTaskPalette.OutlineLight
    }
    val primaryTitleColor = if (isDarkTheme) QuranTaskPalette.TextPrimaryDark else QuranTaskPalette.TextPrimaryLight
    val secondaryTitleColor = if (isDarkTheme) QuranTaskPalette.TextSecondaryDark else QuranTaskPalette.TextSecondaryLight

    Window(
        onCloseRequest = onCloseRequest,
        state = windowState,
        title = "Quran Task",
        icon = painterResource(Res.drawable.app_icon),
        undecorated = true,
        transparent = true,
    ) {
        LaunchedEffect(window) {
            window.minimumSize = Dimension(720, 500)
        }

        fun toggleMaximize() {
            if (!isMaximized) {
                normalBounds = window.bounds
                val gc = window.graphicsConfiguration
                val insets = Toolkit.getDefaultToolkit().getScreenInsets(gc)
                val screenBounds = gc.bounds
                val usableBounds = Rectangle(
                    screenBounds.x + insets.left,
                    screenBounds.y + insets.top,
                    screenBounds.width - insets.left - insets.right,
                    screenBounds.height - insets.top - insets.bottom,
                )
                window.bounds = usableBounds
                isMaximized = true
            } else {
                val saved = normalBounds
                if (saved != null) {
                    window.bounds = saved
                } else {
                    window.setSize(1140, 760)
                    window.setLocationRelativeTo(null)
                }
                isMaximized = false
            }
        }

        DisposableEffect(window) {
            val mouseListener = object : MouseAdapter() {
                override fun mouseClicked(e: MouseEvent) {
                    if (e.clickCount == 2 && e.button == MouseEvent.BUTTON1 && e.y <= 50) {
                        toggleMaximize()
                    }
                }
            }
            window.addMouseListener(mouseListener)
            onDispose {
                window.removeMouseListener(mouseListener)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(windowPadding)
                .shadow(
                    elevation = elevation,
                    shape = RoundedCornerShape(cornerRadius),
                    ambientColor = Color.Black.copy(alpha = 0.25f),
                    spotColor = Color.Black.copy(alpha = 0.30f),
                )
                .clip(RoundedCornerShape(cornerRadius))
                .background(frameBgColor)
                .border(
                    width = if (isMaximized) 0.dp else 1.dp,
                    color = borderColor,
                    shape = RoundedCornerShape(cornerRadius),
                ),
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Title Bar Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(38.dp)
                        .background(titleBarBgColor),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    this@Window.WindowDraggableArea(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(start = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Image(
                                painter = painterResource(Res.drawable.app_icon),
                                contentDescription = "Quran Task Logo",
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                            )

                            BasicText(
                                text = "Quran Task",
                                style = TextStyle(
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = primaryTitleColor,
                                ),
                            )

                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    // Window Controls pinned to the far right edge
                    Row(
                        modifier = Modifier.fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        WindowControlButton(
                            onClick = { window.extendedState = Frame.ICONIFIED },
                            isDarkTheme = isDarkTheme,
                            defaultIconColor = secondaryTitleColor,
                            hoverIconColor = primaryTitleColor,
                        ) { iconColor ->
                            Canvas(modifier = Modifier.size(10.dp)) {
                                val stroke = 1.2.dp.toPx()
                                drawLine(
                                    color = iconColor,
                                    start = Offset(0f, size.height / 2),
                                    end = Offset(size.width, size.height / 2),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round,
                                )
                            }
                        }

                        WindowControlButton(
                            onClick = { toggleMaximize() },
                            isDarkTheme = isDarkTheme,
                            defaultIconColor = secondaryTitleColor,
                            hoverIconColor = primaryTitleColor,
                        ) { iconColor ->
                            Canvas(modifier = Modifier.size(10.dp)) {
                                val stroke = 1.2.dp.toPx()
                                if (isMaximized) {
                                    val offset = 2.dp.toPx()
                                    val boxSize = size.width - offset
                                    drawRect(
                                        color = iconColor,
                                        topLeft = Offset(offset, 0f),
                                        size = Size(boxSize, boxSize),
                                        style = Stroke(width = stroke),
                                    )
                                    drawRect(
                                        color = iconColor,
                                        topLeft = Offset(0f, offset),
                                        size = Size(boxSize, boxSize),
                                        style = Stroke(width = stroke),
                                    )
                                } else {
                                    drawRect(
                                        color = iconColor,
                                        topLeft = Offset.Zero,
                                        size = size,
                                        style = Stroke(width = stroke),
                                    )
                                }
                            }
                        }

                        WindowControlButton(
                            onClick = onCloseRequest,
                            isClose = true,
                            isDarkTheme = isDarkTheme,
                            defaultIconColor = secondaryTitleColor,
                            hoverIconColor = Color.White,
                        ) { iconColor ->
                            Canvas(modifier = Modifier.size(10.dp)) {
                                val stroke = 1.3.dp.toPx()
                                drawLine(
                                    color = iconColor,
                                    start = Offset(0f, 0f),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round,
                                )
                                drawLine(
                                    color = iconColor,
                                    start = Offset(size.width, 0f),
                                    end = Offset(0f, size.height),
                                    strokeWidth = stroke,
                                    cap = StrokeCap.Round,
                                )
                            }
                        }
                    }
                }

                // 1px subtle divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(dividerColor),
                )

                // Main App Content
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun WindowControlButton(
    onClick: () -> Unit,
    isClose: Boolean = false,
    isDarkTheme: Boolean,
    defaultIconColor: Color,
    hoverIconColor: Color,
    content: @Composable (iconColor: Color) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()

    val targetBgColor = when {
        isHovered && isClose -> Color(0xFFE81123)
        isHovered && isDarkTheme -> Color(0x1FFFFFFF)
        isHovered -> Color(0x14000000)
        else -> Color.Transparent
    }
    val bgColor by animateColorAsState(targetBgColor, animationSpec = tween(120))

    val iconColor = when {
        isHovered && isClose -> Color.White
        isHovered -> hoverIconColor
        else -> defaultIconColor
    }

    Box(
        modifier = Modifier
            .width(46.dp)
            .fillMaxHeight()
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        content(iconColor)
    }
}
