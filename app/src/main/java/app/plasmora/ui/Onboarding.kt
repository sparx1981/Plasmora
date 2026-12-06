package app.plasmora.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

private val Ink = Color(0xFF0A0618)
private val Cyan = Color(0xFF00E5FF)
private val Violet = Color(0xFFB14CFF)
private val Pink = Color(0xFFFF4F9A)
private val Amber = Color(0xFFFFB547)
private val SoftText = Color(0xFFD6CCEE)
private val DimText = Color(0xFFB9ADD6)

private fun strokeIcon(path: String, name: String): ImageVector =
    ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).addPath(
        pathData = addPathNodes(path), stroke = SolidColor(Color.White), strokeLineWidth = 1.7f,
        strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
    ).build()

private val IconMic = strokeIcon("M12 3a3 3 0 0 1 3 3v5a3 3 0 0 1 -6 0V6a3 3 0 0 1 3 -3z M5 11a7 7 0 0 0 14 0 M12 18v3", "mic")
private val IconBell = strokeIcon("M6 16v-5a6 6 0 0 1 12 0v5l1.5 2h-15z M10 21h4", "bell")
private val IconNote = strokeIcon("M9 18V6l10 -2v12 M9 18a2.5 2.5 0 1 1 -5 0a2.5 2.5 0 0 1 5 0z M19 16a2.5 2.5 0 1 1 -5 0a2.5 2.5 0 0 1 5 0z", "note")
private val IconLayers = strokeIcon("M5 5h9a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2H5a2 2 0 0 1 -2 -2V7a2 2 0 0 1 2 -2z M10 9h9a2 2 0 0 1 2 2v6a2 2 0 0 1 -2 2h-9a2 2 0 0 1 -2 -2v-6a2 2 0 0 1 2 -2z", "layers")
private val IconShare = strokeIcon("M20.5 5a2.5 2.5 0 1 1 -5 0a2.5 2.5 0 0 1 5 0z M8.5 12a2.5 2.5 0 1 1 -5 0a2.5 2.5 0 0 1 5 0z M20.5 19a2.5 2.5 0 1 1 -5 0a2.5 2.5 0 0 1 5 0z M8.2 10.8l7.6 -4.4 M8.2 13.2l7.6 4.4", "share")
private val IconCheck = strokeIcon("M5 12.5l4.5 4.5L19 7.5", "check")

const val PLAY_LINK = "https://play.google.com/store/apps/details?id=app.plasmora"

/** Opens Android's share menu with a ready-made message. Also used from Settings. */
fun sharePlasmora(ctx: Context) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain")
        .putExtra(Intent.EXTRA_TEXT, "Try Plasmora! It turns your music into a live light show.\n$PLAY_LINK")
    try { ctx.startActivity(Intent.createChooser(send, "Share Plasmora").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Throwable) { }
}

private enum class Perm(
    val short: String, val icon: ImageVector, val accent: Color, val kicker: String, val title: String,
    val body: String, val why: String, val no: String, val sys: String, val allow: String
) {
    MIC("Microphone", IconMic, Cyan, "Hearing", "Plasmora needs ears",
        "Only needed if you want to use the Microphone sound source, where Plasmora listens to your music through the mic (also used by Music + mic). If you'll use the other sources, you can skip this. Changed your mind later? You can always allow it afterwards from Plasmora's settings.",
        "Only used to make the lights move. Nothing is recorded or saved.",
        "Without it, the Microphone sound source won't work until you allow it later.",
        "Android will ask: \"Allow Plasmora to record audio?\" Tap \"While using the app\".", "Allow microphone"),
    NOTIF("Notifications", IconBell, Pink, "Staying on", "One tiny \"I'm running\" note",
        "While music plays in the background, Android needs Plasmora to show one small notification. That is what keeps the light show going when you leave the app.",
        "It is only a status note. Plasmora won't send you ads or alerts.",
        "If you say no, Android may stop the show as soon as you leave Plasmora.",
        "Android will ask: \"Allow Plasmora to send you notifications?\" Tap \"Allow\". It is not spam, we promise.", "Allow notifications"),
    SONG("Song info", IconNote, Violet, "Now playing", "Show what's playing",
        "Lets Plasmora see the song title, artist and album art from your music app. It uses them to show the song on screen, fetch lyrics and give you play and pause buttons.",
        "Android calls this \"notification access\". Plasmora only looks at music players.",
        "The visuals still work. You just won't see song names, art or lyrics.",
        "Android opens a Settings page. Find Plasmora in the list and switch it on, then press back.", "Open settings"),
    OVERLAY("Show over apps", IconLayers, Amber, "Optional", "Edge glow over other apps",
        "Optional. The edge glow lights up the edges of your screen to the beat of your music while you're using other apps, like Spotify or YouTube Music. It's off by default; you can switch it on in Settings. To draw on top of other apps, Android needs you to allow \"Display over other apps\".",
        "Only used if you turn the edge glow on. If you're unsure, skip it.",
        "Everything else works. The edge glow just stays off. You can allow this later if you change your mind.",
        "Android opens a Settings page. Switch on \"Allow display over other apps\", then press back.", "Open settings");

    fun granted(ctx: Context): Boolean = when (this) {
        MIC -> ContextCompat.checkSelfPermission(ctx, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        NOTIF -> Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        SONG -> androidx.core.app.NotificationManagerCompat.getEnabledListenerPackages(ctx).contains(ctx.packageName)
        OVERLAY -> android.provider.Settings.canDrawOverlays(ctx)
    }
}

/**
 * First-launch walkthrough: welcome, one friendly explanation per permission (skipping ones already on),
 * how to share the app, and a wrap-up. Permissions are asked here, at the start, with the reason first.
 */
@Composable
fun Onboarding(onDone: () -> Unit) {
    val ctx = LocalContext.current
    // only walk through permissions that are not already on
    val perms = remember { Perm.entries.filter { !it.granted(ctx) } }
    val share = perms.size + 1
    val finish = perms.size + 2
    val total = perms.size + 3
    var step by remember { mutableIntStateOf(0) }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { step++ }
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { step++ }

    fun allow(p: Perm) {
        when (p) {
            Perm.MIC -> micLauncher.launch(Manifest.permission.RECORD_AUDIO)
            Perm.NOTIF -> if (Build.VERSION.SDK_INT >= 33) notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) else step++
            Perm.SONG -> { try { ctx.startActivity(Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) } catch (_: Throwable) { }; step++ }
            Perm.OVERLAY -> { try { ctx.startActivity(Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.parse("package:" + ctx.packageName))) } catch (_: Throwable) { }; step++ }
        }
    }

    if (step > 0) BackHandler { step-- }

    Box(
        Modifier.fillMaxSize()
            .background(Brush.radialGradient(listOf(Color(0xFF2A1060), Ink), center = Offset(500f, 0f), radius = 1600f))
            .clickable(enabled = false) { }
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 24.dp, vertical = 16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (i in 0 until total) {
                    Box(Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp))
                        .background(if (i <= step) Color.White else Color(0x38FFFFFF)))
                }
            }
            Box(Modifier.height(44.dp).padding(top = 4.dp), contentAlignment = Alignment.CenterStart) {
                if (step > 0) TextButton(onClick = { step-- }) { Text("‹ Back", color = SoftText) }
            }
            Column(
                Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
            ) {
                when {
                    step == 0 -> Welcome()
                    step in 1..perms.size -> PermPage(perms[step - 1], step, perms.size)
                    step == share -> SharePage()
                    else -> FinishPage(ctx)
                }
            }
            Spacer(Modifier.height(8.dp))
            when {
                step == 0 -> Primary("Let's go", Brush.horizontalGradient(listOf(Cyan, Violet))) { step++ }
                step in 1..perms.size -> {
                    val p = perms[step - 1]
                    Primary(p.allow, SolidColor(p.accent)) { allow(p) }
                    TextButton(onClick = { step++ }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Not now", color = SoftText) }
                    Text("${p.no} You can change this any time in Settings.", fontSize = 12.5.sp, lineHeight = 17.sp, color = DimText, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                step == share -> {
                    Primary("Share with a friend", SolidColor(Pink)) { sharePlasmora(ctx); step++ }
                    TextButton(onClick = { step++ }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Maybe later", color = SoftText) }
                }
                else -> Primary("Start the show", Brush.horizontalGradient(listOf(Cyan, Violet))) { onDone() }
            }
        }
    }
}

@Composable
private fun Primary(label: String, fill: Brush, onClick: () -> Unit) = Button(
    onClick = onClick, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(27.dp),
    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Ink),
    contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
) { Box(Modifier.fillMaxSize().background(fill), contentAlignment = Alignment.Center) { Text(label, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Ink) } }

@Composable
private fun Title(text: String) = Text(text, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)

@Composable
private fun Body(text: String) = Text(text, fontSize = 16.sp, lineHeight = 24.sp, color = SoftText, textAlign = TextAlign.Center)

@Composable
private fun Welcome() {
    Canvas(Modifier.size(150.dp)) {
        val c = Offset(size.width / 2, size.height / 2)
        drawCircle(Brush.sweepGradient(listOf(Cyan, Violet, Cyan), c), radius = size.width * 0.36f, center = c, style = Stroke(size.width * 0.12f))
        drawCircle(Pink, radius = size.width * 0.075f, center = c)
    }
    Spacer(Modifier.height(24.dp))
    Text("Welcome to Plasmora", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White, textAlign = TextAlign.Center)
    Spacer(Modifier.height(14.dp))
    Body("Let's get you set up in about a minute. We'll explain every permission before we ask for it, so there are no surprises.")
}

@Composable
private fun PermPage(p: Perm, n: Int, of: Int) {
    Box(Modifier.size(190.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().border(1.5.dp, p.accent.copy(alpha = 0.25f), CircleShape))
        Box(Modifier.size(142.dp).border(1.5.dp, p.accent.copy(alpha = 0.45f), CircleShape))
        Box(Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF1B1038)).border(2.dp, p.accent, CircleShape), contentAlignment = Alignment.Center) {
            Icon(p.icon, null, tint = p.accent, modifier = Modifier.size(44.dp))
        }
    }
    Spacer(Modifier.height(10.dp))
    Text("STEP ${p.ordinal + 1} · ${p.kicker.uppercase()}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = p.accent, letterSpacing = 1.sp)
    Spacer(Modifier.height(8.dp))
    Title(p.title)
    Spacer(Modifier.height(10.dp))
    Body(p.body)
    Spacer(Modifier.height(12.dp))
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x12FFFFFF)).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text("Why we ask: ${p.why}", fontSize = 14.sp, lineHeight = 20.sp, color = Color(0xFFEDE8F8))
    }
    Spacer(Modifier.height(10.dp))
    Text(p.sys, fontSize = 13.sp, lineHeight = 18.sp, color = DimText, textAlign = TextAlign.Center)
}

@Composable
private fun SharePage() {
    Icon(IconShare, null, tint = Pink, modifier = Modifier.size(64.dp))
    Spacer(Modifier.height(14.dp))
    Title("Share the glow")
    Spacer(Modifier.height(10.dp))
    Body("Know someone who loves music? Send them Plasmora in one tap.")
    Spacer(Modifier.height(16.dp))
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)).background(Color(0xFF2A1A55)).padding(16.dp)
    ) {
        Text("Try Plasmora! It turns your music into a live light show.", fontSize = 15.sp, lineHeight = 21.sp, color = Color.White)
        Text(PLAY_LINK.removePrefix("https://"), fontSize = 13.5.sp, color = Color(0xFF7FEFFF))
    }
    Spacer(Modifier.height(12.dp))
    Text("Find this again any time in Settings › About › Share Plasmora.", fontSize = 13.5.sp, color = DimText, textAlign = TextAlign.Center)
}

@Composable
private fun FinishPage(ctx: Context) {
    Box(Modifier.size(84.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Cyan, Violet))), contentAlignment = Alignment.Center) {
        Icon(IconCheck, null, tint = Ink, modifier = Modifier.size(44.dp))
    }
    Spacer(Modifier.height(16.dp))
    Text("You're all set!", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
    Spacer(Modifier.height(10.dp))
    Body("That's the basics. There are many more settings to explore: visual styles, colours, lyrics, a screensaver and a live wallpaper.")
    Spacer(Modifier.height(16.dp))
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color(0x12FFFFFF)).padding(horizontal = 16.dp, vertical = 6.dp)) {
        for (p in Perm.entries) {
            val on = p.granted(ctx)
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(p.short, fontSize = 15.sp, color = Color.White)
                Text(if (on) "On" else "Later", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color(0xFF46E3A0) else SoftText)
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    Text("\"Later\" items can be switched on in Settings whenever you like.", fontSize = 13.sp, color = DimText, textAlign = TextAlign.Center)
}
