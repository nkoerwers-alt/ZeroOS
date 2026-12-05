package com.zeroos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ink = Color(0xFF090A0C)
private val surface = Color(0xFF141619)
private val raised = Color(0xFF1B1E22)
private val line = Color(0xFF292D32)
private val paper = Color(0xFFF2F1EE)
private val secondary = Color(0xFF92979E)
private val accentDefault = Color(0xFFE7AFC5)

private data class AppEntry(val name: String, val symbol: String, val detail: String)
private val appEntries = listOf(
    AppEntry("Messages", "✉", "Conversations"),
    AppEntry("Browser", "◉", "Explore the web"),
    AppEntry("Photos", "▧", "Your library"),
    AppEntry("Music", "♫", "Your sound"),
    AppEntry("Files", "▤", "Documents"),
    AppEntry("Notes", "≡", "Quick thoughts"),
    AppEntry("Calculator", "＋", "Everyday tools"),
    AppEntry("Terminal", ">_", "System shell"),
    AppEntry("Settings", "⚙", "Personalise")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 10, 12)
        window.navigationBarColor = android.graphics.Color.rgb(9, 10, 12)
        setContent { FemboyOS() }
    }
}

@Composable
private fun FemboyOS() {
    var page by rememberSaveable { mutableStateOf("Home") }
    var query by rememberSaveable { mutableStateOf("") }
    var time by remember { mutableStateOf(Date()) }
    var accentIndex by rememberSaveable { mutableIntStateOf(0) }
    var wifi by rememberSaveable { mutableStateOf(true) }
    var bluetooth by rememberSaveable { mutableStateOf(false) }
    var airplane by rememberSaveable { mutableStateOf(false) }
    val accents = listOf(accentDefault, Color(0xFFB7B8F4), Color(0xFFA8D4C1), Color(0xFFE5C18E))
    val accent = accents[accentIndex]

    LaunchedEffect(Unit) {
        while (true) {
            time = Date()
            delay(1000)
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = accent, onPrimary = ink, background = ink,
        surface = surface, onSurface = paper
    )) {
        Column(
            Modifier.fillMaxSize().background(ink).padding(horizontal = 22.dp)
        ) {
            StatusBar(time, accent) { page = "Control Center" }
            AnimatedContent(
                targetState = page,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "os-screen"
            ) { screen ->
                when (screen) {
                    "Home" -> HomeScreen(time, accent, openApp = { page = it }, openDrawer = { page = "Apps" })
                    "Apps" -> AppDrawer(accent, query, { query = it }) { page = it }
                    "Settings" -> SettingsScreen(accent, accentIndex) { accentIndex = it }
                    "Control Center" -> ControlCenter(accent, wifi, { wifi = it; if (it) airplane = false },
                        bluetooth, { bluetooth = it }, airplane, { airplane = it; if (it) wifi = false })
                    else -> AppScreen(screen, accent) { page = "Home" }
                }
            }
            if (page == "Home") BottomDock(accent, openDrawer = { page = "Apps" }, openSettings = { page = "Settings" })
            else BottomBack(accent) { page = "Home" }
        }
    }
}

@Composable
private fun StatusBar(time: Date, accent: Color, openControls: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(48.dp).clickable { openControls() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("femboyOS", color = paper, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .3.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            Text("◈  ▮", color = secondary, fontSize = 11.sp)
            Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(time), color = paper, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
        }
    }
}

@Composable
private fun HomeScreen(time: Date, accent: Color, openApp: (String) -> Unit, openDrawer: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 28.dp, bottom = 16.dp)) {
        Text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(time).uppercase(),
            color = secondary, fontSize = 10.sp, letterSpacing = 1.8.sp)
        Spacer(Modifier.height(8.dp))
        Text(SimpleDateFormat("HH:mm", Locale.getDefault()).format(time),
            color = paper, fontSize = 68.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
        Spacer(Modifier.height(5.dp))
        Text("Your space. Your pace.", color = secondary, fontSize = 13.sp)
        Spacer(Modifier.height(34.dp))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("FAVOURITES", color = secondary, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("ALL APPS  ↗", color = accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { openDrawer() })
        }
        Spacer(Modifier.height(16.dp))
        val favourites = appEntries.filter { it.name in listOf("Messages", "Browser", "Photos", "Music", "Files", "Notes") }
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            items(favourites) { app -> AppTile(app, accent) { openApp(app.name) } }
        }
        Row(Modifier.fillMaxWidth().padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(3.dp).height(28.dp).clip(CircleShape).background(accent))
            Spacer(Modifier.width(12.dp))
            Column {
                Text("FEMBOYOS PREVIEW", color = paper, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = .8.sp)
                Text("A small Android concept, built to feel like its own thing.", color = secondary, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun AppTile(app: AppEntry, accent: Color, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(58.dp).clip(RoundedCornerShape(19.dp)).background(raised),
            contentAlignment = Alignment.Center
        ) {
            Text(app.symbol, color = paper, fontSize = 24.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(9.dp))
        Text(app.name, color = paper, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun BottomDock(accent: Color, openDrawer: () -> Unit, openSettings: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 16.dp).clip(RoundedCornerShape(22.dp))
            .background(surface).padding(horizontal = 22.dp, vertical = 13.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        DockItem("⌂", "Home", accent) {}
        DockItem("⠿", "Apps", accent, openDrawer)
        DockItem("⚙", "Settings", accent, openSettings)
        DockItem("◉", "Control", accent) { openDrawer() }
    }
}

@Composable
private fun DockItem(symbol: String, label: String, accent: Color, onClick: () -> Unit) {
    Column(Modifier.clickable { onClick() }.padding(horizontal = 7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(symbol, color = if (label == "Home") accent else paper, fontSize = 20.sp)
        Text(label, color = secondary, fontSize = 9.sp)
    }
}

@Composable
private fun BottomBack(accent: Color, back: () -> Unit) {
    Text("←   HOME", color = accent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.fillMaxWidth().clickable { back() }.padding(vertical = 20.dp),
        textAlign = TextAlign.Center)
}

@Composable
private fun AppDrawer(accent: Color, query: String, onQuery: (String) -> Unit, open: (String) -> Unit) {
    val filtered = appEntries.filter { it.name.contains(query, ignoreCase = true) }
    Column(Modifier.fillMaxSize().padding(top = 26.dp)) {
        Text("Applications", color = paper, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        Text("The tools on this device.", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(13.dp)).background(surface).padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("⌕", color = secondary, fontSize = 19.sp)
            Spacer(Modifier.width(10.dp))
            BasicTextField(value = query, onValueChange = onQuery, singleLine = true,
                textStyle = TextStyle(color = paper, fontSize = 13.sp),
                decorationBox = { inner -> if (query.isEmpty()) Text("Search apps", color = secondary, fontSize = 13.sp); inner() })
        }
        Spacer(Modifier.height(20.dp))
        LazyVerticalGrid(columns = GridCells.Fixed(3), horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)) {
            items(filtered) { AppTile(it, accent) { open(it.name) } }
        }
    }
}

@Composable
private fun AppScreen(name: String, accent: Color, back: () -> Unit) {
    val app = appEntries.firstOrNull { it.name == name }
    Column(Modifier.fillMaxSize().padding(top = 34.dp), horizontalAlignment = Alignment.Start) {
        Text("APPLICATION", color = secondary, fontSize = 10.sp, letterSpacing = 1.6.sp)
        Spacer(Modifier.height(22.dp))
        Text(app?.symbol ?: "•", color = accent, fontSize = 34.sp)
        Spacer(Modifier.height(12.dp))
        Text(name, color = paper, fontSize = 34.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(8.dp))
        Text(app?.detail ?: "System application", color = secondary, fontSize = 13.sp)
        Spacer(Modifier.height(26.dp))
        Box(Modifier.fillMaxWidth().height(1.dp).background(line))
        Spacer(Modifier.height(20.dp))
        Text(when (name) {
            "Terminal" -> "femboy@device:~$\n\nThis is a simulated shell.\nType 'help' to see available commands."
            "Settings" -> "Personalise the interface and system preferences."
            else -> "This app is part of the FemboyOS concept.\nMore functionality is planned."
        }, color = secondary, fontSize = 12.sp, lineHeight = 20.sp)
        Spacer(Modifier.weight(1f))
        Text("This is a concept interface. It does not replace Android or provide real system services.",
            color = secondary, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun SettingsScreen(accent: Color, selected: Int, choose: (Int) -> Unit) {
    val colors = listOf(accentDefault, Color(0xFFB7B8F4), Color(0xFFA8D4C1), Color(0xFFE5C18E))
    Column(Modifier.fillMaxSize().padding(top = 28.dp)) {
        Text("Settings", color = paper, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        Text("Make it feel like yours.", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(28.dp))
        Text("APPEARANCE", color = secondary, fontSize = 10.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(15.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(surface).padding(18.dp)) {
            Text("Accent colour", color = paper, fontSize = 13.sp)
            Spacer(Modifier.height(17.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(17.dp)) {
                colors.forEachIndexed { index, color ->
                    Box(Modifier.size(31.dp).clip(CircleShape).background(color).clickable { choose(index) },
                        contentAlignment = Alignment.Center) {
                        if (selected == index) Text("✓", color = ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(surface).padding(18.dp)) {
            Text("ABOUT", color = secondary, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(14.dp))
            SettingLine("System", "FemboyOS")
            SettingLine("Version", "0.3 preview")
            SettingLine("Platform", "Android concept")
        }
    }
}

@Composable
private fun SettingLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 7.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = secondary, fontSize = 12.sp)
        Text(value, color = paper, fontSize = 12.sp)
    }
}

@Composable
private fun ControlCenter(accent: Color, wifi: Boolean, setWifi: (Boolean) -> Unit,
    bluetooth: Boolean, setBluetooth: (Boolean) -> Unit, airplane: Boolean, setAirplane: (Boolean) -> Unit) {
    Column(Modifier.fillMaxSize().padding(top = 28.dp)) {
        Text("Control center", color = paper, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        Text("Quick settings", color = secondary, fontSize = 12.sp)
        Spacer(Modifier.height(24.dp))
        SystemToggle("Wi-Fi", "◈", wifi, accent) { setWifi(it); if (it) setAirplane(false) }
        SystemToggle("Bluetooth", "ᛒ", bluetooth, accent, setBluetooth)
        SystemToggle("Airplane mode", "✈", airplane, accent) { setAirplane(it); if (it) setWifi(false) }
        Spacer(Modifier.height(18.dp))
        Text("These controls are visual simulations and do not change Android system settings.",
            color = secondary, fontSize = 10.sp, lineHeight = 15.sp)
    }
}

@Composable
private fun SystemToggle(label: String, symbol: String, checked: Boolean, accent: Color, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp).clip(RoundedCornerShape(15.dp))
        .background(if (checked) accent.copy(alpha = .12f) else surface)
        .clickable { change(!checked) }.padding(horizontal = 16.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(symbol, color = if (checked) accent else secondary, fontSize = 18.sp)
        Spacer(Modifier.width(14.dp))
        Text(label, color = paper, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = change,
            colors = SwitchDefaults.colors(checkedThumbColor = accent, checkedTrackColor = accent.copy(alpha = .35f)))
    }
}
