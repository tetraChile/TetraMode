package com.auratv.home

import android.content.Intent
import android.os.Bundle
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.asImageBitmap
import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.core.graphics.drawable.toBitmap
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (4 or 1024 or 4096 or 512)
        setContent { AuraHome() }
    }
}

data class TvApp(val label: String, val packageName: String, val icon: Drawable)

@Composable
fun AuraHome() {
    val context = LocalContext.current
    val pm = context.packageManager
    val apps = remember {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        val matches = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        matches.mapNotNull { ri ->
            val ai = ri.activityInfo.applicationInfo
            if (ai.packageName == context.packageName) null
            else TvApp(ri.loadLabel(pm).toString(), ai.packageName, ri.loadIcon(pm))
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }
    }
    var selectedTab by remember { mutableStateOf("Home") }
    val time = remember { SimpleDateFormat("EEEE, d MMMM  •  h:mm a", Locale.UK).format(Date()) }

    Box(Modifier.fillMaxSize().background(Color(0xFF171311))) {
        Image(painter = androidx.compose.ui.res.painterResource(R.drawable.aura_wallpaper), contentDescription = null,
            modifier = Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xCC090807), Color(0x55100B08), Color(0xBB090706)))))
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x33000000), Color.Transparent, Color(0xAA080604)))))

        Column(Modifier.fillMaxSize().padding(horizontal = 58.dp, vertical = 34.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("TetraMode", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    Text("YOUR SPACE. YOUR ENTERTAINMENT.", color = Color(0xFFDDC6A8), fontSize = 9.sp, letterSpacing = 2.5.sp)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                    Text(time, color = Color.White.copy(.88f), fontSize = 13.sp)
                    Icon(Icons.Default.Wifi, null, tint = Color.White.copy(.9f), modifier = Modifier.size(20.dp))
                    Icon(Icons.Default.Settings, "Settings", tint = Color.White.copy(.9f), modifier = Modifier.size(21.dp))
                }
            }
            Spacer(Modifier.height(35.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf("Home", "Discover", "Apps", "Favourites", "Connect & Cast").forEach { tab ->
                    val active = selectedTab == tab
                    TextButton(onClick = { selectedTab = tab }, colors = ButtonDefaults.textButtonColors(contentColor = if (active) Color.White else Color.White.copy(.65f))) {
                        Text(tab, fontSize = 15.sp, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
                    }
                }
            }
            if (selectedTab == "Connect & Cast") {
                Spacer(Modifier.height(18.dp))
                CastPanel()
                Spacer(Modifier.weight(1f))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("TETRAMODE  •  VERSION 2.0", color = Color.White.copy(.45f), fontSize = 9.sp, letterSpacing = 1.5.sp)
                    Text("Wireless iPhone screen mirroring", color = Color.White.copy(.55f), fontSize = 10.sp)
                }
            } else {
            Spacer(Modifier.weight(1f))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f).padding(bottom = 18.dp)) {
                    Text("WELCOME HOME", color = Color(0xFFE7C9A5), fontSize = 11.sp, letterSpacing = 3.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Entertainment,\nbeautifully arranged.", color = Color.White, fontSize = 37.sp, lineHeight = 43.sp, fontWeight = FontWeight.Light)
                    Spacer(Modifier.height(10.dp))
                    Text("Your favourite apps and content, all in one place.", color = Color.White.copy(.78f), fontSize = 14.sp)
                }
                GlassPanel(Modifier.width(245.dp).height(112.dp)) {
                    Column(Modifier.fillMaxSize().padding(17.dp), verticalArrangement = Arrangement.Center) {
                        Text("THE TETRAMODE EDIT", color = Color(0xFFE7C9A5), fontSize = 9.sp, letterSpacing = 2.sp)
                        Spacer(Modifier.height(7.dp))
                        Text("Make tonight\na little more cinematic.", color = Color.White, fontSize = 17.sp, lineHeight = 21.sp)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(if (selectedTab == "Apps") "YOUR APPS" else "QUICK ACCESS", color = Color.White.copy(.88f), fontSize = 11.sp, letterSpacing = 2.5.sp)
            Spacer(Modifier.height(13.dp))
            if (apps.isEmpty()) {
                GlassPanel(Modifier.fillMaxWidth().height(106.dp)) { Text("No TV apps found yet. Install streaming apps from Google Play.", color = Color.White, modifier = Modifier.padding(24.dp)) }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(15.dp), contentPadding = PaddingValues(vertical = 10.dp)) {
                    items(apps.take(12), key = { it.packageName }) { app -> AppCard(app) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("TETRAMODE  •  VERSION 2.0", color = Color.White.copy(.45f), fontSize = 9.sp, letterSpacing = 1.5.sp)
                Text("Use your remote to explore", color = Color.White.copy(.55f), fontSize = 10.sp)
            }
            }
        }
    }
}


@Composable
fun CastPanel() {
    val context = LocalContext.current
    val receiverPackage = "io.github.jqssun.airplay"
    val receiverInstalled = remember {
        try {
            context.packageManager.getPackageInfo(receiverPackage, 0)
            true
        } catch (_: Exception) { false }
    }

    Column(Modifier.fillMaxWidth().padding(top = 6.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("CONNECT & CAST", color = Color(0xFFE7C9A5), fontSize = 11.sp, letterSpacing = 3.sp)
        Text("Your iPhone.\nOn the big screen.", color = Color.White, fontSize = 34.sp, lineHeight = 39.sp, fontWeight = FontWeight.Light)
        Text("Mirror your iPhone, iPad or Mac wirelessly to this Sharp TV.", color = Color.White.copy(.78f), fontSize = 15.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
            GlassPanel(Modifier.weight(1f).height(190.dp)) {
                Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Cast, null, tint = Color(0xFFE7C9A5), modifier = Modifier.size(30.dp))
                    Text("iPhone Screen Mirroring", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    Text("Photos, presentations, apps and compatible video can appear on your TV.", color = Color.White.copy(.72f), fontSize = 13.sp)
                    Text(if (receiverInstalled) "RECEIVER READY TO OPEN" else "RECEIVER APP REQUIRED", color = Color(0xFFE7C9A5), fontSize = 10.sp, letterSpacing = 1.5.sp)
                }
            }
            GlassPanel(Modifier.weight(1f).height(190.dp)) {
                Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("HOW TO CONNECT", color = Color(0xFFE7C9A5), fontSize = 10.sp, letterSpacing = 2.sp)
                    Text("1. Connect your iPhone and TV to the same Wi-Fi.\n2. Start the AirPlay receiver.\n3. Open Control Centre on iPhone.\n4. Tap Screen Mirroring.\n5. Choose your TetraMode TV receiver.", color = Color.White, fontSize = 13.sp, lineHeight = 20.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(onClick = {
                val launch = context.packageManager.getLaunchIntentForPackage(receiverPackage)
                if (launch != null) context.startActivity(launch)
                else {
                    Toast.makeText(context, "Install AirPlay Server first, then return here.", Toast.LENGTH_LONG).show()
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://f-droid.org/packages/io.github.jqssun.airplay/")))
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE7B36F), contentColor = Color(0xFF21170E))) {
                Text(if (receiverInstalled) "Start iPhone Mirroring" else "Get AirPlay Receiver", fontWeight = FontWeight.SemiBold)
            }
            Text("Both devices must be on the same Wi-Fi network.", color = Color.White.copy(.62f), fontSize = 11.sp)
        }
        Text("Note: DRM-protected services may block screen mirroring. Use their native TV apps for protected films and programmes.", color = Color.White.copy(.55f), fontSize = 11.sp)
    }
}

@Composable
fun GlassPanel(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.clip(RoundedCornerShape(23.dp)).background(Color(0x55312D2A)).border(1.dp, Color.White.copy(.25f), RoundedCornerShape(23.dp)), content = content)
}

@Composable
fun AppCard(app: TvApp) {
    val context = LocalContext.current
    var focused by remember { mutableStateOf(false) }
    val border by animateColorAsState(if (focused) Color(0xFFE7C9A5) else Color.White.copy(.22f), label = "focusBorder")
    Column(Modifier.width(112.dp).height(126.dp).scale(if (focused) 1.07f else 1f)
        .clip(RoundedCornerShape(20.dp)).background(if (focused) Color(0xAA514236) else Color(0x66332E2A))
        .border(if (focused) 2.dp else 1.dp, border, RoundedCornerShape(20.dp))
        .onFocusChanged { focused = it.isFocused }
        .focusable()
        .padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        val bitmap: Bitmap = remember(app.packageName) { app.icon.toBitmap(96, 96) }
        Image(bitmap.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(app.label, color = Color.White, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
