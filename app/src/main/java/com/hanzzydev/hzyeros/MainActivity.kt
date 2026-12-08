@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package com.hanzzydev.hzyeros

import android.app.ActivityOptions
import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Rect
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.StatFs
import android.provider.Settings
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Minimize
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val Blue = Color(0xFF0078D7)
private val Taskbar = Color(0xF21B1B1B)
private val WindowWhite = Color(0xFFF4F4F4)
private val TextDark = Color(0xFF202020)
private val Muted = Color(0xFF6F6F6F)

class MainActivity : ComponentActivity() {
    @Suppress("DEPRECATION")
    private fun immersiveDesktop() {
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
                android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or
                android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
                android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        immersiveDesktop()
        setContent {
            MaterialTheme {
                WindowsDesktop()
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) immersiveDesktop()
    }
}

private data class InstalledApp(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable
)

private enum class WindowKind(val title: String) {
    BROWSER("Microsoft Edge"),
    FILES("File Explorer"),
    THIS_PC("This PC"),
    APPS("All apps"),
    SETTINGS("Settings"),
    RECYCLE("Recycle Bin"),
    ABOUT("About HZYEROS")
}

private data class DesktopWindow(
    val id: Int,
    val kind: WindowKind,
    val title: String = kind.title,
    val x: Float = 78f,
    val y: Float = 30f,
    val width: Float = 620f,
    val height: Float = 350f,
    val maximized: Boolean = false,
    val minimized: Boolean = false
)

private fun queryApps(context: Context): List<InstalledApp> {
    val pm = context.packageManager
    val queryIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(queryIntent, PackageManager.MATCH_DEFAULT_ONLY)
        .mapNotNull { resolve ->
            val info = resolve.activityInfo ?: return@mapNotNull null
            if (info.packageName == context.packageName) return@mapNotNull null
            runCatching {
                InstalledApp(
                    label = resolve.loadLabel(pm)?.toString()?.ifBlank { info.packageName } ?: info.packageName,
                    packageName = info.packageName,
                    activityName = info.name,
                    icon = resolve.loadIcon(pm)
                )
            }.getOrNull()
        }
        .distinctBy { it.packageName }
        .sortedBy { it.label.lowercase(Locale.getDefault()) }
}

private fun launchExternal(context: Context, app: InstalledApp) {
    val intent = Intent(Intent.ACTION_MAIN).apply {
        component = ComponentName(app.packageName, app.activityName)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        val pm = context.packageManager
        if (pm.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)) {
            val options = ActivityOptions.makeBasic()
                .setLaunchBounds(Rect(48, 72, 1180, 760))
            context.startActivity(intent, options.toBundle())
        } else {
            context.startActivity(intent)
        }
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Aplikasi tidak ditemukan.", Toast.LENGTH_SHORT).show()
    } catch (_: SecurityException) {
        Toast.makeText(context, "Android tidak mengizinkan aplikasi dibuka.", Toast.LENGTH_SHORT).show()
    } catch (_: Exception) {
        runCatching { context.startActivity(intent) }
            .onFailure { Toast.makeText(context, "Tidak dapat membuka aplikasi.", Toast.LENGTH_SHORT).show() }
    }
}

private fun launchBrowser(context: Context, packageName: String, displayName: String) {
    val launch = context.packageManager.getLaunchIntentForPackage(packageName)
    if (launch != null) {
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            if (context.packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)) {
                val bounds = ActivityOptions.makeBasic().setLaunchBounds(Rect(48, 72, 1180, 760))
                context.startActivity(launch, bounds.toBundle())
            } else context.startActivity(launch)
        } catch (_: Exception) {
            runCatching { context.startActivity(launch) }
        }
    } else {
        Toast.makeText(context, "$displayName belum terpasang. Browser internal tetap tersedia.", Toast.LENGTH_LONG).show()
    }
}

private fun openDocumentPicker(context: Context) {
    val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
        addCategory(Intent.CATEGORY_OPENABLE)
        type = "*/*"
    }
    runCatching { context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        .onFailure { Toast.makeText(context, "Pemilih file tidak tersedia.", Toast.LENGTH_SHORT).show() }
}

private fun readBattery(context: Context): Int {
    val battery = context.registerReceiver(null, android.content.IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
    val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
    return if (level >= 0 && scale > 0) (level * 100) / scale else 0
}

@Composable
private fun WindowsDesktop() {
    val context = LocalContext.current
    var apps by remember { mutableStateOf(emptyList<InstalledApp>()) }
    var startOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var clock by remember { mutableStateOf("00:00") }
    var date by remember { mutableStateOf("08/12/2026") }
    var battery by remember { mutableIntStateOf(0) }
    var nextId by remember { mutableIntStateOf(1) }
    var windows by remember { mutableStateOf(listOf<DesktopWindow>()) }

    LaunchedEffect(Unit) {
        apps = withContext(Dispatchers.IO) { queryApps(context) }
        while (true) {
            val now = Date()
            clock = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
            date = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(now)
            battery = readBattery(context)
            delay(1000)
        }
    }

    fun openWindow(kind: WindowKind) {
        val existing = if (kind == WindowKind.BROWSER || kind == WindowKind.FILES) null
            else windows.lastOrNull { it.kind == kind && it.minimized.not() }
        if (existing != null) {
            windows = windows.map { if (it.id == existing.id) it.copy(minimized = false) else it }
                .sortedBy { if (it.id == existing.id) 1 else 0 }
            startOpen = false
            searchOpen = false
            return
        }
        val id = nextId++
        val fresh = DesktopWindow(
            id = id,
            kind = kind,
            x = if (kind == WindowKind.FILES) 70f else 110f + ((id % 3) * 22f),
            y = 28f + ((id % 3) * 18f),
            width = if (kind == WindowKind.BROWSER) 680f else 580f,
            height = if (kind == WindowKind.BROWSER) 390f else 330f
        )
        windows = windows + fresh
        startOpen = false
        searchOpen = false
    }

    fun focusWindow(id: Int) {
        val selected = windows.firstOrNull { it.id == id } ?: return
        windows = windows.filterNot { it.id == id } + selected.copy(minimized = false)
    }

    BackHandler(startOpen || searchOpen || windows.isNotEmpty()) {
        when {
            searchOpen -> searchOpen = false
            startOpen -> startOpen = false
            windows.isNotEmpty() -> windows = windows.dropLast(1)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF064A91))) {
        WindowsWallpaper()

        // Desktop shortcuts, intentionally sized for landscape touch screens.
        Column(
            modifier = Modifier.align(Alignment.TopStart).padding(start = 12.dp, top = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            DesktopShortcut("This PC", Icons.Rounded.Computer, Color(0xFFB9DAF5)) { openWindow(WindowKind.THIS_PC) }
            DesktopShortcut("Recycle Bin", Icons.Rounded.Delete, Color(0xFFD7E6F5)) { openWindow(WindowKind.RECYCLE) }
            DesktopShortcut("File Explorer", Icons.Rounded.Folder, Color(0xFFFFD45E)) { openWindow(WindowKind.FILES) }
            DesktopShortcut("Microsoft Edge", Icons.Rounded.Language, Color(0xFF39B6B0)) {
                launchBrowser(context, "com.microsoft.emmx", "Microsoft Edge")
            }
            DesktopShortcut("Chrome", Icons.Rounded.Language, Color(0xFF67B67D)) {
                launchBrowser(context, "com.android.chrome", "Google Chrome")
            }
            DesktopShortcut("Firefox", Icons.Rounded.Language, Color(0xFFF28B38)) {
                launchBrowser(context, "org.mozilla.firefox", "Firefox")
            }
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(bottom = 44.dp)
        ) {
            val maxW = maxWidth.value
            val maxH = maxHeight.value
            windows.forEachIndexed { index, item ->
                if (!item.minimized) {
                    val actualWidth = if (item.maximized) maxW else item.width.coerceIn(330f, (maxW - 12f).coerceAtLeast(330f))
                    val actualHeight = if (item.maximized) maxH else item.height.coerceIn(205f, (maxH - 8f).coerceAtLeast(205f))
                    FloatingDesktopWindow(
                        item = item,
                        width = actualWidth,
                        height = actualHeight,
                        z = index,
                        onFocus = { focusWindow(item.id) },
                        onMove = { dx, dy ->
                            windows = windows.map { w ->
                                if (w.id == item.id && !w.maximized) {
                                    w.copy(
                                        x = (w.x + dx).coerceIn(0f, (maxW - actualWidth).coerceAtLeast(0f)),
                                        y = (w.y + dy).coerceIn(0f, (maxH - 54f).coerceAtLeast(0f))
                                    )
                                } else w
                            }
                        },
                        onResize = { dx, dy ->
                            windows = windows.map { w ->
                                if (w.id == item.id && !w.maximized) {
                                    w.copy(
                                        width = (w.width + dx).coerceIn(330f, (maxW - w.x.coerceAtLeast(0f)).coerceAtLeast(330f)),
                                        height = (w.height + dy).coerceIn(205f, (maxH - w.y.coerceAtLeast(0f)).coerceAtLeast(205f))
                                    )
                                } else w
                            }
                        },
                        onMinimize = { windows = windows.map { if (it.id == item.id) it.copy(minimized = true) else it } },
                        onMaximize = { windows = windows.map { if (it.id == item.id) it.copy(maximized = !it.maximized) else it } },
                        onClose = { windows = windows.filterNot { it.id == item.id } },
                        apps = apps,
                        onOpenWindow = ::openWindow,
                        onOpenExternal = { app -> launchExternal(context, app) }
                    )
                }
            }
        }

        if (startOpen) {
            StartMenu(
                modifier = Modifier.align(Alignment.BottomStart).padding(bottom = 44.dp),
                apps = apps,
                onClose = { startOpen = false },
                onOpenWindow = ::openWindow,
                onOpenExternal = { app -> launchExternal(context, app) },
                onBrowser = { openWindow(WindowKind.BROWSER) }
            )
        }

        if (searchOpen) {
            SearchPanel(
                modifier = Modifier.align(Alignment.BottomStart).padding(start = 48.dp, bottom = 44.dp),
                query = searchText,
                onQuery = { searchText = it },
                apps = apps,
                onClose = { searchOpen = false },
                onOpenWindow = ::openWindow,
                onOpenExternal = { app -> launchExternal(context, app) }
            )
        }

        Taskbar(
            windows = windows,
            clock = clock,
            date = date,
            battery = battery,
            startOpen = startOpen,
            searchOpen = searchOpen,
            onStart = { startOpen = !startOpen; searchOpen = false },
            onSearch = { searchOpen = !searchOpen; startOpen = false },
            onOpenWindow = ::openWindow,
            onFocusWindow = ::focusWindow
        )
    }
}

@Composable
private fun WindowsWallpaper() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(brush = Brush.linearGradient(listOf(Color(0xFF001C4A), Color(0xFF0067B8), Color(0xFF002D69))))
        val w = size.width
        val h = size.height
        drawCircle(
            brush = Brush.radialGradient(listOf(Color(0xFF47BFFF).copy(alpha = 0.68f), Color.Transparent)),
            radius = w * 0.62f,
            center = androidx.compose.ui.geometry.Offset(w * 0.73f, h * 0.47f)
        )
        // A clean abstract light beam inspired by the Windows blue desktop aesthetic.
        drawRect(
            brush = Brush.linearGradient(listOf(Color.Transparent, Color(0xFF8BCFFF).copy(alpha = 0.17f), Color.Transparent)),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.49f, 0f),
            size = androidx.compose.ui.geometry.Size(w * 0.18f, h)
        )
        drawRect(
            brush = Brush.linearGradient(listOf(Color.Transparent, Color(0xFF9DDCFF).copy(alpha = 0.13f), Color.Transparent)),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.58f, 0f),
            size = androidx.compose.ui.geometry.Size(w * 0.09f, h)
        )
    }
}

@Composable
private fun DesktopShortcut(label: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(76.dp).clip(RoundedCornerShape(5.dp)).clickable(onClick = onClick).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(38.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(31.dp))
        }
        Text(
            label,
            color = Color.White,
            fontSize = 10.sp,
            lineHeight = 12.sp,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun Taskbar(
    windows: List<DesktopWindow>,
    clock: String,
    date: String,
    battery: Int,
    startOpen: Boolean,
    searchOpen: Boolean,
    onStart: () -> Unit,
    onSearch: () -> Unit,
    onOpenWindow: (WindowKind) -> Unit,
    onFocusWindow: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(44.dp).background(Taskbar),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(48.dp).fillMaxHeight()
                .background(if (startOpen) Color(0xFF303030) else Color.Transparent)
                .clickable(onClick = onStart),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Apps, "Start", tint = Color.White, modifier = Modifier.size(24.dp))
        }
        Box(
            modifier = Modifier.width(42.dp).fillMaxHeight()
                .background(if (searchOpen) Color(0xFF303030) else Color.Transparent)
                .clickable(onClick = onSearch),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Search, "Search", tint = Color.White, modifier = Modifier.size(21.dp)) }
        Box(
            modifier = Modifier.width(42.dp).fillMaxHeight().clickable { onOpenWindow(WindowKind.FILES) },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Folder, "File Explorer", tint = Color(0xFFFFD45E), modifier = Modifier.size(22.dp)) }
        Box(
            modifier = Modifier.width(42.dp).fillMaxHeight().clickable { onOpenWindow(WindowKind.BROWSER) },
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Rounded.Language, "Edge", tint = Color(0xFF62D6CF), modifier = Modifier.size(22.dp)) }

        windows.takeLast(5).forEach { item ->
            val selected = !item.minimized
            Row(
                modifier = Modifier.widthIn(min = 58.dp, max = 145.dp).fillMaxHeight()
                    .background(if (selected) Color(0xFF343434) else Color.Transparent)
                    .clickable { onFocusWindow(item.id) }
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(iconFor(item.kind), null, tint = Color(0xFFE5E5E5), modifier = Modifier.size(17.dp))
                Spacer(Modifier.width(6.dp))
                Text(item.title, color = Color.White, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.weight(1f))
        Row(
            modifier = Modifier.fillMaxHeight().padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Wifi, null, tint = Color.White, modifier = Modifier.size(15.dp))
            Icon(Icons.Rounded.BatteryFull, null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text("$battery%", color = Color.White, fontSize = 9.sp)
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
                Text(clock, color = Color.White, fontSize = 11.sp, lineHeight = 12.sp)
                Text(date, color = Color.White, fontSize = 8.sp, lineHeight = 9.sp)
            }
            Box(Modifier.width(3.dp).fillMaxHeight().background(Color.White.copy(alpha = 0.65f)))
        }
    }
}

private fun iconFor(kind: WindowKind): ImageVector = when (kind) {
    WindowKind.BROWSER -> Icons.Rounded.Language
    WindowKind.FILES -> Icons.Rounded.Folder
    WindowKind.THIS_PC -> Icons.Rounded.Computer
    WindowKind.APPS -> Icons.Rounded.Apps
    WindowKind.SETTINGS -> Icons.Rounded.Settings
    WindowKind.RECYCLE -> Icons.Rounded.Delete
    WindowKind.ABOUT -> Icons.Rounded.Apps
}

@Composable
private fun StartMenu(
    modifier: Modifier = Modifier,
    apps: List<InstalledApp>,
    onClose: () -> Unit,
    onOpenWindow: (WindowKind) -> Unit,
    onOpenExternal: (InstalledApp) -> Unit,
    onBrowser: () -> Unit
) {
    Row(
        modifier = modifier
            .width(420.dp)
            .height(300.dp)
            .shadow(22.dp, RoundedCornerShape(topEnd = 8.dp))
            .background(Color(0xF2232323))
    ) {
        Column(
            modifier = Modifier.width(48.dp).fillMaxHeight().background(Color(0xFF171717)).padding(vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Icon(Icons.Rounded.Menu, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Icon(Icons.Rounded.AccountCircle, null, tint = Color.White, modifier = Modifier.size(21.dp))
            }
            Icon(Icons.Rounded.PowerSettingsNew, "Power", tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(12.dp)) {
            Text("Pinned", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StartTile("Web Browser", Icons.Rounded.Language, Color(0xFF39B8B3)) { onBrowser(); onClose() }
                StartTile("File Explorer", Icons.Rounded.Folder, Color(0xFFFFD45E)) { onOpenWindow(WindowKind.FILES) }
                StartTile("Settings", Icons.Rounded.Settings, Color(0xFF8EA0B2)) { onOpenWindow(WindowKind.SETTINGS) }
                StartTile("This PC", Icons.Rounded.Computer, Color(0xFF73B9E8)) { onOpenWindow(WindowKind.THIS_PC) }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Recommended", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { onOpenWindow(WindowKind.APPS) }, contentPadding = PaddingValues(2.dp)) {
                    Text("All apps  ›", color = Color(0xFFB8D8F5), fontSize = 10.sp)
                }
            }
            apps.take(4).forEach { app ->
                Row(
                    Modifier.fillMaxWidth().height(36.dp).clip(RoundedCornerShape(4.dp))
                        .clickable { onOpenExternal(app); onClose() }.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppGlyph(app.icon, Modifier.size(22.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(app.label, color = Color.White, fontSize = 10.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun StartTile(label: String, icon: ImageVector, tint: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(72.dp).height(70.dp).clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF343A40)).clickable(onClick = onClick).padding(7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(26.dp))
        Spacer(Modifier.height(5.dp))
        Text(label, color = Color.White, fontSize = 8.sp, textAlign = TextAlign.Center, maxLines = 1)
    }
}

@Composable
private fun SearchPanel(
    modifier: Modifier = Modifier,
    query: String,
    onQuery: (String) -> Unit,
    apps: List<InstalledApp>,
    onClose: () -> Unit,
    onOpenWindow: (WindowKind) -> Unit,
    onOpenExternal: (InstalledApp) -> Unit
) {
    Column(
        modifier = modifier
            .width(320.dp).height(282.dp).shadow(18.dp, RoundedCornerShape(5.dp))
            .background(Color(0xF2232323)).padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth().height(36.dp).background(Color.White).padding(horizontal = 9.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Search, null, tint = Muted, modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(7.dp))
            BasicTextField(
                value = query,
                onValueChange = onQuery,
                singleLine = true,
                textStyle = TextStyle(color = TextDark, fontSize = 12.sp),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner -> if (query.isEmpty()) Text("Search apps and desktop", color = Muted, fontSize = 11.sp); inner() }
            )
        }
        Spacer(Modifier.height(10.dp))
        Text("Best match", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        val q = query.trim().lowercase(Locale.getDefault())
        val matches = apps.filter { q.isEmpty() || it.label.lowercase(Locale.getDefault()).contains(q) }.take(5)
        if (q.isEmpty() || "edge" in q || "browser" in q) {
            SearchResult("Microsoft Edge", Icons.Rounded.Language) { onOpenWindow(WindowKind.BROWSER); onClose() }
        }
        SearchResult("File Explorer", Icons.Rounded.Folder) { onOpenWindow(WindowKind.FILES); onClose() }
        SearchResult("Settings", Icons.Rounded.Settings) { onOpenWindow(WindowKind.SETTINGS); onClose() }
        matches.take(3).forEach { app -> SearchResult(app.label, null) { onOpenExternal(app); onClose() } }
    }
}

@Composable
private fun SearchResult(label: String, icon: ImageVector?, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(4.dp)).clickable(onClick = onClick).padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) Icon(icon, null, tint = Color(0xFF78BFEF), modifier = Modifier.size(20.dp))
        else Icon(Icons.Rounded.Apps, null, tint = Color(0xFFE0E0E0), modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(9.dp))
        Text(label, color = Color.White, fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun FloatingDesktopWindow(
    item: DesktopWindow,
    width: Float,
    height: Float,
    z: Int,
    onFocus: () -> Unit,
    onMove: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    onMinimize: () -> Unit,
    onMaximize: () -> Unit,
    onClose: () -> Unit,
    apps: List<InstalledApp>,
    onOpenWindow: (WindowKind) -> Unit,
    onOpenExternal: (InstalledApp) -> Unit
) {
    val density = LocalDensity.current
    val context = LocalContext.current
    val windowX = if (item.maximized) 0.dp else item.x.dp
    val windowY = if (item.maximized) 0.dp else item.y.dp
    Column(
        modifier = Modifier.offset(x = windowX, y = windowY)
            .width(width.dp).height(height.dp)
            .zIndex(z.toFloat())
            .shadow(if (item.maximized) 0.dp else 20.dp, RoundedCornerShape(5.dp))
            .border(1.dp, Color(0xFFB6B6B6), RoundedCornerShape(5.dp))
            .clip(RoundedCornerShape(5.dp))
            .background(WindowWhite)
            .clickable { onFocus() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().height(34.dp).background(Color(0xFFF4F4F4))
                .pointerInput(item.id, item.maximized) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        if (!item.maximized) onMove(drag.x / density.density, drag.y / density.density)
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(iconFor(item.kind), null, tint = Color(0xFF3476A8), modifier = Modifier.padding(start = 10.dp).size(15.dp))
            Text(item.title, color = Color(0xFF303030), fontSize = 10.sp, modifier = Modifier.weight(1f).padding(start = 7.dp), maxLines = 1)
            IconButton(onClick = onMinimize, modifier = Modifier.size(width = 34.dp, height = 34.dp)) {
                Icon(Icons.Rounded.Minimize, "Minimize", tint = Color(0xFF333333), modifier = Modifier.size(15.dp))
            }
            IconButton(onClick = onMaximize, modifier = Modifier.size(width = 34.dp, height = 34.dp)) {
                Icon(Icons.Rounded.Check, "Maximize or restore", tint = Color(0xFF333333), modifier = Modifier.size(14.dp))
            }
            IconButton(onClick = onClose, modifier = Modifier.size(width = 38.dp, height = 34.dp)) {
                Icon(Icons.Rounded.Close, "Close", tint = Color(0xFF333333), modifier = Modifier.size(17.dp))
            }
        }
        Box(Modifier.fillMaxSize()) {
            when (item.kind) {
                WindowKind.BROWSER -> BrowserWindowContent()
                WindowKind.FILES -> ExplorerContent(onOpenDocument = { openDocumentPicker(context) })
                WindowKind.THIS_PC -> ThisPcContent()
                WindowKind.APPS -> AppsWindowContent(apps, onOpenExternal)
                WindowKind.SETTINGS -> SettingsWindowContent(onOpenAndroidSettings = {
                    runCatching { context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                })
                WindowKind.RECYCLE -> RecycleBinContent()
                WindowKind.ABOUT -> AboutContent()
            }
            if (!item.maximized) {
                Box(
                    Modifier.align(Alignment.BottomEnd).size(20.dp)
                        .pointerInput(item.id) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                onResize(drag.x / density.density, drag.y / density.density)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text("◢", fontSize = 11.sp, color = Color(0xFF7A7A7A))
                }
            }
        }
    }
}

@Composable
private fun BrowserWindowContent() {
    val context = LocalContext.current
    var address by remember { mutableStateOf("https://www.google.com") }
    var pendingUrl by remember { mutableStateOf("https://www.google.com") }
    var webView by remember { mutableStateOf<WebView?>(null) }
    Column(Modifier.fillMaxSize().background(Color.White)) {
        Row(
            Modifier.fillMaxWidth().height(40.dp).background(Color(0xFFF0F0F0)).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { webView?.let { if (it.canGoBack()) it.goBack() } }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.ArrowBack, "Back", tint = TextDark, modifier = Modifier.size(17.dp))
            }
            IconButton(onClick = { webView?.let { if (it.canGoForward()) it.goForward() } }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.ArrowForward, "Forward", tint = TextDark, modifier = Modifier.size(17.dp))
            }
            IconButton(onClick = { webView?.reload() }, modifier = Modifier.size(28.dp)) {
                Icon(Icons.Rounded.Refresh, "Refresh", tint = TextDark, modifier = Modifier.size(16.dp))
            }
            Row(
                Modifier.weight(1f).height(29.dp).clip(RoundedCornerShape(14.dp)).background(Color.White)
                    .border(1.dp, Color(0xFFD5D5D5), RoundedCornerShape(14.dp)).padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Lock, null, tint = Color(0xFF5A9B71), modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(6.dp))
                BasicTextField(
                    value = address,
                    onValueChange = { address = it },
                    singleLine = true,
                    textStyle = TextStyle(color = TextDark, fontSize = 10.sp),
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { pendingUrl = normalizeUrl(address) })
                )
                IconButton(onClick = { pendingUrl = normalizeUrl(address) }, modifier = Modifier.size(22.dp)) {
                    Icon(Icons.Rounded.ArrowForward, "Go", tint = Blue, modifier = Modifier.size(14.dp))
                }
            }
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadsImagesAutomatically = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            url?.let { address = it }
                        }
                    }
                    webChromeClient = WebChromeClient()
                    loadUrl("https://www.google.com")
                    webView = this
                }
            },
            update = { view ->
                if (pendingUrl != view.url && pendingUrl.isNotBlank()) {
                    view.loadUrl(pendingUrl)
                    address = pendingUrl
                }
                webView = view
            }
        )
    }
}

private fun normalizeUrl(value: String): String {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return "https://www.google.com"
    return if (trimmed.contains(".") && !trimmed.contains(" ") && !trimmed.startsWith("http")) "https://$trimmed"
    else if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) trimmed
    else "https://www.google.com/search?q=${Uri.encode(trimmed)}"
}

@Composable
private fun ExplorerContent(onOpenDocument: () -> Unit) {
    Row(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.width(125.dp).fillMaxHeight().background(Color(0xFFF1F4F8)).padding(9.dp)) {
            Text("Quick access", color = TextDark, fontWeight = FontWeight.SemiBold, fontSize = 10.sp)
            Spacer(Modifier.height(10.dp))
            ExplorerSideItem("Desktop", Icons.Rounded.Computer)
            ExplorerSideItem("Documents", Icons.Rounded.Description)
            ExplorerSideItem("Downloads", Icons.Rounded.Folder)
            ExplorerSideItem("Pictures", Icons.Rounded.Image)
            ExplorerSideItem("This PC", Icons.Rounded.Storage)
        }
        Column(Modifier.weight(1f).fillMaxHeight().padding(13.dp)) {
            Text("Quick access", color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text("Frequent folders", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp, bottom = 10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ExplorerFolder("Desktop", "Desktop files", Color(0xFF6AA7D8))
                ExplorerFolder("Downloads", "Downloaded files", Color(0xFF76A9DE))
                ExplorerFolder("Documents", "Your documents", Color(0xFF6E9ECA))
                ExplorerFolder("Pictures", "Images", Color(0xFF7A9ECA))
            }
            Spacer(Modifier.height(13.dp))
            Divider(color = Color(0xFFE1E1E1))
            Spacer(Modifier.height(10.dp))
            Text("Open a file", color = TextDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("Choose a file using Android's secure document picker.", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
            Button(onClick = onOpenDocument, colors = ButtonDefaults.buttonColors(containerColor = Blue), modifier = Modifier.padding(top = 9.dp).height(34.dp)) {
                Icon(Icons.Rounded.Folder, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(6.dp))
                Text("Browse files", fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun ExplorerSideItem(label: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().height(27.dp).padding(horizontal = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Color(0xFF527B9D), modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(7.dp))
        Text(label, color = TextDark, fontSize = 9.sp)
    }
}

@Composable
private fun ExplorerFolder(name: String, subtitle: String, tint: Color) {
    Column(
        Modifier.width(85.dp).clip(RoundedCornerShape(4.dp)).background(Color(0xFFF6F8FA)).border(1.dp, Color(0xFFE1E5E9), RoundedCornerShape(4.dp)).padding(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Icon(Icons.Rounded.Folder, null, tint = tint, modifier = Modifier.size(27.dp))
        Spacer(Modifier.height(6.dp))
        Text(name, color = TextDark, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        Text(subtitle, color = Muted, fontSize = 7.sp, maxLines = 1)
    }
}

@Composable
private fun ThisPcContent() {
    val context = LocalContext.current
    val battery = remember { readBattery(context) }
    val storage = remember {
        runCatching {
            val stat = StatFs(android.os.Environment.getDataDirectory().path)
            val total = stat.totalBytes / (1024L * 1024L * 1024L)
            val free = stat.availableBytes / (1024L * 1024L * 1024L)
            "$free GB free of $total GB"
        }.getOrDefault("Storage information unavailable")
    }
    Column(Modifier.fillMaxSize().background(Color.White).padding(16.dp)) {
        Text("Devices and drives", color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(15.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PcDriveCard("Internal storage", storage, Icons.Rounded.Storage)
            PcDriveCard("Android device", "Battery $battery%", Icons.Rounded.Computer)
        }
        Spacer(Modifier.height(16.dp))
        Text("System", color = TextDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text("Android ${android.os.Build.VERSION.RELEASE} • ${android.os.Build.MODEL}", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun PcDriveCard(title: String, detail: String, icon: ImageVector) {
    Row(
        Modifier.width(210.dp).clip(RoundedCornerShape(5.dp)).border(1.dp, Color(0xFFD9DDE2), RoundedCornerShape(5.dp)).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = Color(0xFF5A95C5), modifier = Modifier.size(33.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = TextDark, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 8.sp, maxLines = 2)
        }
    }
}

@Composable
private fun AppsWindowContent(apps: List<InstalledApp>, onOpenExternal: (InstalledApp) -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White).padding(10.dp)) {
        Text("Installed apps", color = TextDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text("Select an app to launch it in Android.", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 3.dp, bottom = 8.dp))
        LazyVerticalGrid(columns = GridCells.Adaptive(105.dp), contentPadding = PaddingValues(2.dp), horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            items(apps) { app ->
                Row(
                    Modifier.fillMaxWidth().height(45.dp).clip(RoundedCornerShape(4.dp)).clickable { onOpenExternal(app) }.padding(horizontal = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppGlyph(app.icon, Modifier.size(25.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(app.label, color = TextDark, fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun SettingsWindowContent(onOpenAndroidSettings: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.White).padding(16.dp)) {
        Text("HZYEROS settings", color = TextDark, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(7.dp))
        Text("Customize the desktop experience and open Android system settings.", color = Muted, fontSize = 9.sp)
        Spacer(Modifier.height(14.dp))
        SettingsLine("Desktop mode", "Landscape desktop layout is enabled", Icons.Rounded.Computer)
        SettingsLine("Taskbar", "Start menu, search, open windows and system tray", Icons.Rounded.Apps)
        SettingsLine("Built-in browser", "WebView-based browser window inside the desktop", Icons.Rounded.Language)
        Button(onClick = onOpenAndroidSettings, colors = ButtonDefaults.buttonColors(containerColor = Blue), modifier = Modifier.padding(top = 12.dp).height(34.dp)) {
            Icon(Icons.Rounded.Settings, null, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(6.dp))
            Text("Open Android Settings", fontSize = 10.sp)
        }
    }
}

@Composable
private fun SettingsLine(title: String, detail: String, icon: ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = Blue, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = TextDark, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 8.sp)
        }
    }
}

@Composable
private fun RecycleBinContent() {
    Column(Modifier.fillMaxSize().background(Color.White), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Rounded.Delete, null, tint = Color(0xFF9AA8B5), modifier = Modifier.size(52.dp))
        Spacer(Modifier.height(9.dp))
        Text("Recycle Bin is empty", color = TextDark, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text("Android files are managed by the system and are not moved here.", color = Muted, fontSize = 9.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun AboutContent() {
    Column(Modifier.fillMaxSize().background(Color.White).padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Apps, null, tint = Blue, modifier = Modifier.size(42.dp))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("HZYEROS", color = TextDark, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Hanzzy Dev • Android desktop launcher", color = Muted, fontSize = 9.sp)
            }
        }
        Spacer(Modifier.height(17.dp))
        Text("Version 1.0.0", color = TextDark, fontSize = 10.sp)
        Text("Designed to bring a familiar desktop workflow to Android devices.", color = Muted, fontSize = 9.sp, modifier = Modifier.padding(top = 5.dp))
    }
}

@Composable
private fun AppGlyph(icon: Drawable, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx -> android.widget.ImageView(ctx).apply { scaleType = android.widget.ImageView.ScaleType.FIT_CENTER } },
        update = { it.setImageDrawable(icon) }
    )
}

