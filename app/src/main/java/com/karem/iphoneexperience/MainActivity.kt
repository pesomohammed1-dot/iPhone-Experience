package com.karem.iphoneexperience

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Ink = Color(0xFF101522)
private val Glass = Color(0x66FFFFFF)
private val Blue = Color(0xFF69B7FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        setContent { ExperienceApp() }
    }
}

data class AppTile(val name: String, val icon: ImageVector, val tint: Color, val pkg: String? = null)

@Composable
fun ExperienceApp() {
    val context = LocalContext.current
    var controlOpen by remember { mutableStateOf(false) }
    var searchOpen by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }

    val apps = listOf(
        AppTile("الهاتف", Icons.Default.Call, Color(0xFF38C878), "com.google.android.dialer"),
        AppTile("الرسائل", Icons.Default.ChatBubble, Color(0xFF42C879)),
        AppTile("الكاميرا", Icons.Default.PhotoCamera, Color(0xFF555B66)),
        AppTile("الصور", Icons.Default.Photo, Color(0xFFFF7A8A)),
        AppTile("الإعدادات", Icons.Default.Settings, Color(0xFF8D98A8)),
        AppTile("فيسبوك", Icons.Default.Facebook, Color(0xFF1877F2), "com.facebook.katana"),
        AppTile("يوتيوب", Icons.Default.PlayArrow, Color(0xFFFF3030), "com.google.android.youtube"),
        AppTile("واتساب", Icons.Default.Chat, Color(0xFF25D366), "com.whatsapp"),
        AppTile("إنستجرام", Icons.Default.PhotoCamera, Color(0xFFE85D9E), "com.instagram.android"),
        AppTile("المتصفح", Icons.Default.Language, Color(0xFF348CFA)),
        AppTile("التقويم", Icons.Default.CalendarMonth, Color(0xFFE95A63)),
        AppTile("الساعة", Icons.Default.AccessTime, Color(0xFF4D5564)),
        AppTile("الملفات", Icons.Default.Folder, Color(0xFFFFC04D)),
        AppTile("المتجر", Icons.Default.ShoppingBag, Color(0xFF4A9EF5), "com.android.vending"),
        AppTile("الخرائط", Icons.Default.Map, Color(0xFF42A66C), "com.google.android.apps.maps"),
        AppTile("جهات الاتصال", Icons.Default.Contacts, Color(0xFF4285F4))
    )
    val visibleApps = if (search.isBlank()) apps else apps.filter { it.name.contains(search.trim(), ignoreCase = true) }

    BackHandler(enabled = controlOpen || searchOpen) {
        controlOpen = false
        searchOpen = false
    }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF09152D), Color(0xFF245A9A), Color(0xFF6E9DD2), Color(0xFF101B3A))))
            .pointerInput(Unit) {
                var total = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> total += amount },
                    onDragEnd = { if (total > 35f) controlOpen = true; total = 0f }
                )
            }
    ) {
        // Soft atmospheric wallpaper shapes
        Box(Modifier.align(Alignment.TopEnd).offset(x = 90.dp, y = 130.dp).size(260.dp).blur(55.dp).background(Color(0x668ED7FF), CircleShape))
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-65).dp, y = (-90).dp).size(280.dp).blur(60.dp).background(Color(0x665D70FF), CircleShape))

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SignalCellularAlt, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.Wifi, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.BatteryFull, null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date()), color = Color.White.copy(.82f), fontSize = 17.sp)
            Text(SimpleDateFormat("h:mm", Locale.getDefault()).format(Date()), color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(24.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مكتبة التطبيقات", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                IconButton(onClick = { searchOpen = true }) { Icon(Icons.Default.Search, null, tint = Color.White) }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(13.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(top = 10.dp, bottom = 18.dp)
            ) {
                items(visibleApps) { app ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable {
                        openApp(context, app)
                    }) {
                        Box(Modifier.size(58.dp).clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(app.tint, app.tint.copy(.72f)))), contentAlignment = Alignment.Center) {
                            Icon(app.icon, null, tint = Color.White, modifier = Modifier.size(29.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(app.name, color = Color.White, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(Brush.horizontalGradient(listOf(Color(0x66FFFFFF), Color(0x33FFFFFF))))
                    .padding(vertical = 12.dp, horizontal = 15.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(Icons.Default.Call, Icons.Default.Language, Icons.Default.Chat, Icons.Default.MusicNote).forEachIndexed { index, icon ->
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(15.dp)).background(Color.White.copy(.18f)).clickable {
                        if (index == 0) context.startActivity(Intent(Intent.ACTION_DIAL))
                        else if (index == 1) context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")))
                        else Toast.makeText(context, "افتح التطبيق من هاتفك", Toast.LENGTH_SHORT).show()
                    }, contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(25.dp)) }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("اسحب لأسفل لفتح مركز التحكم", color = Color.White.copy(.65f), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 5.dp))
        }

        AnimatedVisibility(visible = controlOpen) {
            ControlCenter(onClose = { controlOpen = false })
        }

        if (searchOpen) {
            AlertDialog(
                onDismissRequest = { searchOpen = false },
                title = { Text("بحث") },
                text = { OutlinedTextField(value = search, onValueChange = { search = it }, placeholder = { Text("ابحث عن تطبيق") }, singleLine = true) },
                confirmButton = { TextButton(onClick = { searchOpen = false }) { Text("تم") } }
            )
        }
    }
}

private fun openApp(context: android.content.Context, app: AppTile) {
    try {
        val intent = when (app.name) {
            "الإعدادات" -> Intent(Settings.ACTION_SETTINGS)
            "الهاتف" -> Intent(Intent.ACTION_DIAL)
            "الرسائل" -> Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:"))
            "الكاميرا" -> Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE)
            "الصور" -> Intent(Intent.ACTION_VIEW).setType("image/*")
            "المتصفح" -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))
            "التقويم" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
            "الساعة" -> Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CLOCK)
            "الملفات" -> Intent(Intent.ACTION_GET_CONTENT).setType("*/*")
            "جهات الاتصال" -> Intent(Intent.ACTION_VIEW, android.net.Uri.parse("content://contacts/people"))
            else -> null
        }
        val launchIntent = app.pkg?.let { context.packageManager.getLaunchIntentForPackage(it) } ?: intent
        if (launchIntent == null) {
            Toast.makeText(context, "التطبيق غير مثبت على الهاتف", Toast.LENGTH_SHORT).show()
            return
        }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launchIntent)
    } catch (_: Exception) {
        Toast.makeText(context, "تعذر فتح التطبيق على هذا الهاتف", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun ControlCenter(onClose: () -> Unit) {
    var wifi by remember { mutableStateOf(true) }
    var bluetooth by remember { mutableStateOf(true) }
    var airplane by remember { mutableStateOf(false) }
    var dark by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize().background(Color(0xCC071326)).clickable { onClose() }, contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 42.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Brush.linearGradient(listOf(Color(0xDDE9F4FF), Color(0xBBD0E1F4))))
                .clickable(enabled = false) {}.padding(18.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مركز التحكم", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = Ink) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToggleTile("Wi-Fi", Icons.Default.Wifi, wifi) { wifi = !wifi }
                ToggleTile("Bluetooth", Icons.Default.Bluetooth, bluetooth) { bluetooth = !bluetooth }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToggleTile("وضع الطيران", Icons.Default.Flight, airplane) { airplane = !airplane }
                ToggleTile("الوضع الداكن", Icons.Default.DarkMode, dark) { dark = !dark }
            }
            Spacer(Modifier.height(14.dp))
            Text("السطوع", color = Ink, fontWeight = FontWeight.SemiBold)
            var brightness by remember { mutableFloatStateOf(.7f) }
            Slider(value = brightness, onValueChange = { brightness = it })
            Text("الصوت", color = Ink, fontWeight = FontWeight.SemiBold)
            var volume by remember { mutableFloatStateOf(.55f) }
            Slider(value = volume, onValueChange = { volume = it })
            Text("ملاحظة: هذه أزرار واجهة تجريبية ولا تغيّر إعدادات النظام الفعلية بعد.", color = Ink.copy(.7f), fontSize = 11.sp)
        }
    }
}

@Composable
fun ToggleTile(label: String, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.width(145.dp).height(92.dp).clip(RoundedCornerShape(22.dp))
            .background(if (enabled) Color(0xFF287BEA) else Color(0x55717D8D))
            .clickable { onClick() }.padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, tint = Color.White, modifier = Modifier.size(25.dp))
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
