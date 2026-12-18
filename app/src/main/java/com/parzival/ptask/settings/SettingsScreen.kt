package com.parzival.ptask.settings

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.parzival.ptask.R
import com.parzival.ptask.presentation.widgets.TaskWidgetReceiver

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settings: AppSettings,
    onChange: ((AppSettings) -> AppSettings) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var showWidgetHelp by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Settings")
                        },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_24dp),
                            contentDescription = "Back"
                        )
                    }
        })
    }) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text("Appearance", style = MaterialTheme.typography.titleLarge)

            SettingGroup(
                "Theme",
                AppTheme.entries,
                settings.theme,
                {
                    it.name.lowercase().replaceFirstChar { c -> c.titlecase() }
                }) { onChange { old -> old.copy(theme = it) } }

            ColorSetting(settings.color)
            {
                onChange {
                    old -> old.copy(color = it)
                }
            }

            Text(
                text = "Tasks",
                style = MaterialTheme.typography.titleLarge
            )

            SettingGroup(
                title = "Deadline highlighting",
                options = DeadlineHighlightMode.entries,
                selected = settings.highlight,
                label = ::highlightLabel
            ) {
                onChange {
                    old -> old.copy(highlight = it)
                }
            }

            Text(
                text = "Home screen widget",
                style = MaterialTheme.typography.titleLarge
            )

            Button(
                onClick = { if (!pinWidget(context)) showWidgetHelp = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Add widget")
            }

            SettingGroup(
                title = "Widget deadline highlighting",
                options = DeadlineHighlightMode.entries,
                selected = settings.widgetHighlight,
                label = ::highlightLabel
            ) {
                onChange {
                    old -> old.copy(widgetHighlight = it)
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "About",
                style = MaterialTheme.typography.titleLarge
            )

            Surface(
                onClick = {
                    uriHandler.openUri(
                        "https://github.com/parzival-2077/PTask"
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.info_24dp),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurface
                    )

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "PTask",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            text = "About application",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Icon(
                        painter = painterResource(
                            R.drawable.chevron_right_24dp
                        ),
                        contentDescription = "Open GitHub",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }

    if (showWidgetHelp) AlertDialog(
        onDismissRequest = { showWidgetHelp = false },
        title = {
            Text("Add PTask widget")
                },
        text = {
            Text("Touch and hold an empty space on your home screen, open Widgets, then select PTask.")
               },
        confirmButton = { TextButton(onClick = { showWidgetHelp = false }) { Text("OK") } })
}

private fun highlightLabel(mode: DeadlineHighlightMode) = when (mode) {
    DeadlineHighlightMode.NONE -> "Disabled"
    DeadlineHighlightMode.DATE_ONLY -> "Date only"
    DeadlineHighlightMode.FULL_CARD -> "Entire task card"
}

@Composable
private fun <T> SettingGroup(
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Column(Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .selectableGroup()) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            options.forEach { option ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .selectable(
                            selected == option,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) }),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = selected == option,
                        onClick = null
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(label(option))
                }
            }
        }
    }
}

private fun pinWidget(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    return runCatching {
        manager.requestPinAppWidget(
            ComponentName(
                context,
                TaskWidgetReceiver::class.java
            ), null, null
        )
    }.getOrDefault(false)
}


private fun colorLabel(color: AppColor) =
    if (color == AppColor.DYNAMIC) "Material You" else color.name.lowercase()
        .replaceFirstChar { it.titlecase() }

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun ColorSetting(selected: AppColor, onSelect: (AppColor) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val dark = LocalAppDarkTheme.current
    val dynamicPreview = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context).primary else dynamicLightColorScheme(context).primary
    } else if (dark) Color(0xFFD0BCFF) else Color(0xFF6750A4)
    Surface(shape = RoundedCornerShape(24.dp), color = colors.surfaceContainerHigh) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "App colors",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                colorLabel(selected),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppColor.entries.forEach { color ->
                    val preview = when (color) {
                        AppColor.DYNAMIC -> dynamicPreview
                        AppColor.PURPLE -> Color(0xFF6750A4)
                        AppColor.BLUE -> Color(0xFF315DA8)
                        AppColor.GREEN -> Color(0xFF386A3B)
                        AppColor.ORANGE -> Color(0xFF9B421D)
                        AppColor.PINK -> Color(0xFF93476B)
                        AppColor.MONOCHROME -> Color(0xFF555555)
                    }

                    val isSelected = selected == color

                    val cornerRadius by animateDpAsState(
                        targetValue = if (isSelected) 8.dp else 50.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "ColorShape"
                    )

                    val shape = RoundedCornerShape(cornerRadius)

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .border(
                                width = if (isSelected) 2.dp else 0.dp,
                                color = if (isSelected) {
                                    colors.onSurface
                                } else {
                                    Color.Transparent
                                },
                                shape = shape
                            )
                            .clip(shape)
                            .selectable(
                                selected = isSelected,
                                role = Role.RadioButton,
                                onClick = { onSelect(color) }
                            )
                            .semantics {
                                contentDescription = colorLabel(color)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(preview, shape)
                        )
                    }
                }
            }
        }
    }
}
