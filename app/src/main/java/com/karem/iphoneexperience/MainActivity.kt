package com.karem.iphoneexperience

import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.AudioManager
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val White = Color.White
private val Dark = Color(0xFF101522)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        window.decorView.systemUiVisibility =
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        setContent { MaterialTheme { IPhoneLauncher() } }
    }
}

private data class InstalledApp(val label: String, val packageName: String, val icon: Bitmap)

private suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    @Suppress("DEPRECATION")
    val matches: List<ResolveInfo> = pm.queryIntentActivities(intent, 0)
    matches.mapNotNull { info ->
        try {
            val drawable = info.loadIcon(pm)
            val w = (if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96).coerceAtMost(192)
            val h = (if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96).coerceAtMost(192)
            val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, canvas.width, canvas.height)
            drawable.draw(canvas)
            InstalledApp(info.loadLabel(pm).toString(), info.activityInfo.packageName, bitmap)
        } catch (_: Exception) { null }
    }.distinctBy { it.packageName }.sortedBy { it.label.lowercase(Locale.getDefault()) }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun IPhoneLauncher() {
    val context = LocalContext.current
    var apps by remember { mutableStateOf<List<InstalledApp>>(emptyList()) }
    var drawerOpen by remember { mutableStateOf(false) }
    var controlOpen by remember { mutableStateOf(false) }
    var notificationsOpen by remember { mutableStateOf(false) }
    var lockScreen by remember { mutableStateOf(false) }
    var settingsOpen by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }
    var clock by remember { mutableStateOf(currentTime()) }

    LaunchedEffect(Unit) {
        apps = loadInstalledApps(context)
        while (true) {
            kotlinx.coroutines.delay(1000)
            clock = currentTime()
        }
    }
    BackHandler(drawerOpen || controlOpen || settingsOpen || notificationsOpen) {
        when { notificationsOpen -> notificationsOpen = false; controlOpen -> controlOpen = false; drawerOpen -> drawerOpen = false; settingsOpen -> settingsOpen = false }
    }
    val pages = (apps.size + 15) / 16
    val filtered = apps.filter { it.label.contains(search.trim(), true) }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.linearGradient(listOf(Color(0xFF07152B), Color(0xFF245D91), Color(0xFF83B4D8), Color(0xFF142344))))
            .pointerInput(drawerOpen, controlOpen, page, pages) {
                var total = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { _, amount -> total += amount },
                    onDragEnd = {
                        if (!drawerOpen && !controlOpen) {
                            if (total < -45f && page < pages - 1) page++
                            if (total > 45f && page > 0) page--
                        }
                        total = 0f
                    }
                )
            }
            .pointerInput(drawerOpen, controlOpen) {
                var total = 0f
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> total += amount },
                    onDragEnd = {
                        if (total < -55f) drawerOpen = true
                        if (total > 55f) controlOpen = true
                        total = 0f
                    }
                )
            }
    ) {
        Box(Modifier.align(Alignment.TopEnd).offset(x = 95.dp, y = 125.dp).size(260.dp).blur(55.dp).background(Color(0x668ED7FF), CircleShape))
        Box(Modifier.align(Alignment.BottomStart).offset(x = (-70).dp, y = (-80).dp).size(290.dp).blur(65.dp).background(Color(0x665D70FF), CircleShape))

        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp, vertical = 8.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(clock, color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.SignalCellularAlt, null, tint = White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.Wifi, null, tint = White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.BatteryFull, null, tint = White, modifier = Modifier.size(19.dp))
                }
            }
            Spacer(Modifier.height(28.dp))
            Text(SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date()), color = White.copy(.85f), fontSize = 17.sp)
            Text(clock, color = White, fontSize = 58.sp, fontWeight = FontWeight.Light)
            Spacer(Modifier.height(18.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("التطبيقات", color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { notificationsOpen = true }) { Icon(Icons.Default.Notifications, null, tint = White) }
                    IconButton(onClick = { controlOpen = true }) { Icon(Icons.Default.Tune, null, tint = White) }
                    IconButton(onClick = { settingsOpen = true }) { Icon(Icons.Default.Settings, null, tint = White) }
                    IconButton(onClick = { drawerOpen = true }) { Icon(Icons.Default.Search, null, tint = White) }
                }
            }
            AnimatedContent(targetState = page, label = "home-page") { selectedPage ->
                val itemsOnPage = apps.drop(selectedPage * 16).take(16)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp)
                ) {
                    items(itemsOnPage, key = { it.packageName }) { app -> AppIcon(app) { launchApp(context, app.packageName) } }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                repeat(pages.coerceAtLeast(1)) { index ->
                    Box(Modifier.padding(horizontal = 3.dp).size(if (index == page) 7.dp else 5.dp).clip(CircleShape).background(if (index == page) White else White.copy(.4f)))
                }
            }
            Spacer(Modifier.height(13.dp))
            val dockApps = listOf("com.google.android.dialer", "com.android.chrome", "com.google.android.apps.messaging", "com.android.camera")
                .mapNotNull { pkg -> apps.firstOrNull { it.packageName == pkg } }.ifEmpty { apps.take(4) }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0x66FFFFFF), Color(0x33FFFFFF))))
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                dockApps.take(4).forEach { app -> AppIcon(app, compact = true) { launchApp(context, app.packageName) } }
            }
            Spacer(Modifier.height(8.dp))
            Text("اسحب لأعلى لعرض كل التطبيقات • اسحب لأسفل لمركز الاختصارات", color = White.copy(.7f), fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        if (drawerOpen) {
            AppDrawer(apps = filtered, search = search, onSearch = { search = it }, onLaunch = {
                launchApp(context, it.packageName); drawerOpen = false
            }, onClose = { drawerOpen = false })
        }
        if (controlOpen) RealControlPanel(onClose = { controlOpen = false })
        if (notificationsOpen) IPhoneNotificationPanel(onClose = { notificationsOpen = false })
        if (settingsOpen) IPhoneSettingsHub(onClose = { settingsOpen = false })
        if (lockScreen) IPhoneLockScreen(clock = clock, onUnlock = { lockScreen = false })
    }
}



private data class IOSNotice(val key: String, val packageName: String, val app: String, val title: String, val body: String, val time: Long)

class IOSNotificationListener : android.service.notification.NotificationListenerService() {
    companion object { @Volatile var current: IOSNotificationListener? = null }

    override fun onListenerConnected() {
        super.onListenerConnected()
        current = this
        activeNotifications?.forEach { onNotificationPosted(it) }
    }

    override fun onDestroy() {
        if (current === this) current = null
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: android.service.notification.StatusBarNotification) {
        val n = sbn.notification
        val title = n.extras.getCharSequence(android.app.Notification.EXTRA_TITLE)?.toString().orEmpty()
        val body = n.extras.getCharSequence(android.app.Notification.EXTRA_TEXT)?.toString().orEmpty()
        if (title.isBlank() && body.isBlank()) return
        val app = try { packageManager.getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0)).toString() } catch (_: Exception) { sbn.packageName }
        val item = IOSNotice(sbn.key, sbn.packageName, app, title, body, sbn.postTime)
        android.os.Handler(mainLooper).post {
            IOSNoticeStore.items.removeAll { it.key == item.key }
            IOSNoticeStore.items.add(0, item)
            while (IOSNoticeStore.items.size > 40) IOSNoticeStore.items.removeAt(IOSNoticeStore.items.lastIndex)
        }
    }
    override fun onNotificationRemoved(sbn: android.service.notification.StatusBarNotification) {
        android.os.Handler(mainLooper).post { IOSNoticeStore.items.removeAll { it.key == sbn.key } }
    }
}
private object IOSNoticeStore {
    val items = androidx.compose.runtime.mutableStateListOf<IOSNotice>()
}

@Composable
private fun IPhoneNotificationPanel(onClose: () -> Unit) {
    val context = LocalContext.current
    val notices = IOSNoticeStore.items
    val enabled = remember {
        android.provider.Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners")
            ?.contains(context.packageName) == true
    }
    Column(Modifier.fillMaxSize().background(Color(0xFFF2F2F7)).statusBarsPadding()
        .navigationBarsPadding().padding(horizontal = 16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("مسح الكل", color = Color(0xFF287BEA), modifier = Modifier.clickable { IOSNotificationListener.current?.cancelAllNotifications(); notices.clear() }.padding(8.dp))
            Text("الإشعارات", color = Color.Black, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("تم", color = Color(0xFF287BEA), modifier = Modifier.clickable { onClose() }.padding(8.dp))
        }
        if (!enabled) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White).padding(18.dp)) {
                Text("فعّل الوصول للإشعارات", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Spacer(Modifier.height(6.dp))
                Text("اسمح للتطبيق بقراءة الإشعارات لعرضها هنا بتصميم iOS. لن يتم تفعيل ذلك إلا بموافقتك من إعدادات أندرويد.", color = Color.Gray, fontSize = 13.sp)
                Spacer(Modifier.height(12.dp))
                Button(onClick = { context.startActivity(Intent("android.settings.NOTIFICATION_LISTENER_SETTINGS")) }) { Text("فتح إعدادات الوصول") }
            }
        } else if (notices.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("لا توجد إشعارات جديدة", color = Color.Gray, fontSize = 16.sp)
            }
        } else {
            androidx.compose.foundation.lazy.LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                items(notices, key = { it.key }) { notice ->
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White).clickable { launchApp(context, notice.packageName) }.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(notice.app, color = Color.Gray, fontSize = 12.sp)
                            Text(java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(notice.time)), color = Color.Gray, fontSize = 11.sp)
                        }
                        if (notice.title.isNotBlank()) Text(notice.title, color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        if (notice.body.isNotBlank()) Text(notice.body, color = Color.DarkGray, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun IPhoneSettingsHub(onClose: () -> Unit) {
    val context = LocalContext.current
    val sections = listOf(
        Triple("Wi-Fi", Icons.Default.Wifi, Settings.ACTION_WIFI_SETTINGS),
        Triple("Bluetooth", Icons.Default.Bluetooth, Settings.ACTION_BLUETOOTH_SETTINGS),
        Triple("الشبكة والإنترنت", Icons.Default.SignalCellularAlt, Settings.ACTION_WIRELESS_SETTINGS),
        Triple("الشاشة والسطوع", Icons.Default.Brightness6, Settings.ACTION_DISPLAY_SETTINGS),
        Triple("الصوت والاهتزاز", Icons.Default.VolumeUp, Settings.ACTION_SOUND_SETTINGS),
        Triple("البطارية", Icons.Default.BatteryFull, Intent.ACTION_POWER_USAGE_SUMMARY),
        Triple("التطبيقات", Icons.Default.Apps, Settings.ACTION_APPLICATION_SETTINGS),
        Triple("الإشعارات", Icons.Default.Notifications, "android.settings.NOTIFICATION_LISTENER_SETTINGS"),
        Triple("تعيين الشاشة الرئيسية الافتراضية", Icons.Default.Home, Settings.ACTION_HOME_SETTINGS),
        Triple("إعدادات الهاتف الأصلية", Icons.Default.Settings, Settings.ACTION_SETTINGS)
    )
    var query by remember { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().background(Color(0xFFF2F2F7)).statusBarsPadding()
            .navigationBarsPadding().padding(horizontal = 18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text("إغلاق", color = Color(0xFF287BEA), modifier = Modifier.clickable { onClose() }.padding(8.dp))
            Text("الإعدادات", color = Color.Black, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(48.dp))
        }
        Spacer(Modifier.height(14.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFFE5E5EA)).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Search, null, tint = Color.Gray)
            Spacer(Modifier.width(8.dp))
            BasicTextField(value = query, onValueChange = { query = it },
                modifier = Modifier.weight(1f), singleLine = true,
                textStyle = TextStyle(color = Color.Black, fontSize = 16.sp),
                decorationBox = { inner -> if (query.isEmpty()) Text("بحث", color = Color.Gray); inner() })
        }
        Spacer(Modifier.height(18.dp))
        Text("الاتصال والنظام", color = Color.Gray, fontSize = 13.sp)
        Spacer(Modifier.height(8.dp))
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White)) {
            sections.filter { it.first.contains(query, true) || query.isBlank() }.forEachIndexed { index, item ->
                Row(Modifier.fillMaxWidth().clickable {
                    try { context.startActivity(Intent(item.third)) } catch (_: Exception) {
                        context.startActivity(Intent(Settings.ACTION_SETTINGS))
                    }
                }.padding(horizontal = 14.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(Color(0xFF3155E7)),
                        contentAlignment = Alignment.Center) {
                        Icon(item.second, null, tint = White, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(13.dp))
                    Text(item.first, color = Color(0xFF171717), fontSize = 16.sp, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ChevronRight, null, tint = Color.LightGray)
                }
                if (index != sections.lastIndex) Divider(color = Color(0xFFE8E8ED), modifier = Modifier.padding(start = 60.dp))
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("اجعل iPhone Experience الشاشة الرئيسية الافتراضية من الخيار أعلاه. الإعدادات التفصيلية تفتح صفحات أندرويد الأصلية، بينما الإشعارات تظهر هنا بعد منح إذن الوصول.",
            color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
private fun IPhoneLockScreen(clock: String, onUnlock: () -> Unit) {
    var dragDistance by remember { mutableFloatStateOf(0f) }
    val date = remember {
        SimpleDateFormat("EEEE، d MMMM", Locale("ar")).format(Date())
    }
    Box(
        Modifier.fillMaxSize()
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF07152B), Color(0xFF245D91), Color(0xFF83B4D8), Color(0xFF142344))
                )
            )
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onVerticalDrag = { _, amount -> dragDistance += amount },
                    onDragEnd = {
                        if (dragDistance < -65f) onUnlock()
                        dragDistance = 0f
                    }
                )
            }
    ) {
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 95.dp, y = 125.dp)
                .size(260.dp).blur(55.dp)
                .background(Color(0x668ED7FF), CircleShape)
        )
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()
                .padding(top = 72.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(date, color = White.copy(.92f), fontSize = 20.sp)
            Spacer(Modifier.height(8.dp))
            Text(clock, color = White, fontSize = 82.sp, fontWeight = FontWeight.ExtraLight)
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth().padding(horizontal = 42.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                LockShortcut(Icons.Default.FlashOn, "الكشاف")
                LockShortcut(Icons.Default.CameraAlt, "الكاميرا")
            }
            Spacer(Modifier.height(34.dp))
            Text("اسحب لأعلى لفتح القفل", color = White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.width(132.dp).height(5.dp).clip(CircleShape)
                    .background(White.copy(.85f))
            )
            Spacer(Modifier.height(8.dp))
            Text("شاشة قفل تجريبية داخل التطبيق", color = White.copy(.55f), fontSize = 10.sp)
        }
    }
}

@Composable
private fun LockShortcut(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.size(48.dp).clip(CircleShape)
                .background(Color.White.copy(.20f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = White, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = White.copy(.8f), fontSize = 10.sp)
    }
}

@Composable
private fun AppIcon(app: InstalledApp, compact: Boolean = false, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick).padding(vertical = 2.dp)) {
        Image(bitmap = app.icon.asImageBitmap(), contentDescription = app.label,
            modifier = Modifier.size(if (compact) 51.dp else 58.dp).clip(RoundedCornerShape(if (compact) 14.dp else 17.dp)))
        if (!compact) {
            Spacer(Modifier.height(6.dp))
            Text(app.label, color = White, fontSize = 10.sp, maxLines = 1, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun AppDrawer(apps: List<InstalledApp>, search: String, onSearch: (String) -> Unit, onLaunch: (InstalledApp) -> Unit, onClose: () -> Unit) {
    Box(Modifier.fillMaxSize().background(Color(0xEE101827))) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 18.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("مكتبة التطبيقات", color = White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = White) }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White.copy(.13f)).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Search, null, tint = White.copy(.8f))
                Spacer(Modifier.width(10.dp))
                BasicTextField(value = search, onValueChange = onSearch, textStyle = TextStyle(color = White, fontSize = 16.sp),
                    singleLine = true, modifier = Modifier.weight(1f),
                    decorationBox = { inner -> if (search.isEmpty()) Text("ابحث عن تطبيق", color = White.copy(.55f)); inner() })
                if (search.isNotEmpty()) Icon(Icons.Default.Close, null, tint = White, modifier = Modifier.clickable { onSearch("") })
            }
            Spacer(Modifier.height(14.dp))
            Text("${apps.size} تطبيق", color = White.copy(.65f), fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(columns = GridCells.Fixed(4), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                items(apps, key = { it.packageName }) { app -> AppIcon(app) { onLaunch(app) } }
            }
        }
    }
}

@Composable
private fun RealControlPanel(onClose: () -> Unit) {
    val context = LocalContext.current
    val audio = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }
    var volume by remember { mutableFloatStateOf(audio.getStreamVolume(AudioManager.STREAM_MUSIC).toFloat()) }
    val maxVolume = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toFloat().coerceAtLeast(1f)
    Box(Modifier.fillMaxSize().background(Color(0x99000000)).clickable { onClose() }, contentAlignment = Alignment.TopCenter) {
        Column(Modifier.fillMaxWidth().padding(16.dp).statusBarsPadding().clip(RoundedCornerShape(30.dp))
            .background(Brush.linearGradient(listOf(Color(0xF2EAF3FC), Color(0xF2C9D9EA))))
            .clickable(enabled = false) {}.padding(20.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("مركز التحكم", color = Dark, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, null, tint = Dark) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SystemTile("Wi-Fi", Icons.Default.Wifi, Modifier.weight(1f)) { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS)) }
                SystemTile("Bluetooth", Icons.Default.Bluetooth, Modifier.weight(1f)) { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS)) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SystemTile("الشبكة والإنترنت", Icons.Default.SignalCellularAlt, Modifier.weight(1f)) { context.startActivity(Intent(Settings.ACTION_WIRELESS_SETTINGS)) }
                SystemTile("الإعدادات", Icons.Default.Settings, Modifier.weight(1f)) { context.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }
            Spacer(Modifier.height(18.dp))
            Text("مستوى صوت الوسائط", color = Dark, fontWeight = FontWeight.SemiBold)
            Slider(value = volume, onValueChange = {
                volume = it
                audio.setStreamVolume(AudioManager.STREAM_MUSIC, it.toInt(), 0)
            }, valueRange = 0f..maxVolume)
            Text("تغييرات Wi-Fi وBluetooth تتم من لوحة إعدادات أندرويد الرسمية.", color = Dark.copy(.7f), fontSize = 12.sp)
        }
    }
}

@Composable
private fun SystemTile(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(modifier.height(92.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF287BEA)).clickable(onClick = onClick).padding(13.dp),
        verticalArrangement = Arrangement.SpaceBetween) {
        Icon(icon, null, tint = White, modifier = Modifier.size(25.dp))
        Text(title, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun launchApp(context: Context, packageName: String) {
    try {
        context.packageManager.getLaunchIntentForPackage(packageName)?.let { context.startActivity(it) }
    } catch (_: Exception) { }
}

private fun currentTime(): String = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
