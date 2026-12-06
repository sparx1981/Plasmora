package app.plasmora.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import app.plasmora.MainActivity
import app.plasmora.SettingsStore
import app.plasmora.audio.CaptureService

/**
 * Handles the Back press that would leave the app: asks whether to keep Plasmora running in the
 * background or close it, unless the user already chose "Remember my choice".
 * Declared before the screen content so deeper Back handlers (settings sheet etc.) win first.
 */
@Composable
fun ExitGuard(activity: MainActivity) {
    var ask by remember { mutableStateOf(false) }
    fun keep() { SettingsStore.update { it.copy(keepListening = true) }; activity.moveTaskToBack(true) }
    fun close() {
        SettingsStore.update { it.copy(keepListening = false) }
        CaptureService.stop(activity)
        activity.finishAndRemoveTask()
    }
    BackHandler {
        when (SettingsStore.value.exitAction) {
            1 -> keep()
            2 -> close()
            else -> ask = true
        }
    }
    if (ask) {
        var rememberIt by remember { mutableStateOf(false) }
        fun choose(action: Int) {
            if (rememberIt) SettingsStore.update { it.copy(exitAction = action) }
            ask = false
            if (action == 1) keep() else close()
        }
        Dialog(onDismissRequest = { ask = false }) {
            Column(
                Modifier.fillMaxWidth().background(Color(0xFF17102E), RoundedCornerShape(28.dp))
                    .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(28.dp)).padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Leaving Plasmora?", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Keep the light show running while you use other apps, or close Plasmora completely?", fontSize = 15.5.sp, lineHeight = 23.sp, color = Color(0xFFD6CCEE))
                Button(
                    onClick = { choose(1) }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF), contentColor = Color(0xFF0A0618))
                ) { Text("Keep running in background", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                Button(
                    onClick = { choose(2) }, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0x1AFFFFFF), contentColor = Color.White)
                ) { Text("Close Plasmora", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = rememberIt, onCheckedChange = { rememberIt = it }, colors = CheckboxDefaults.colors(checkedColor = Color(0xFF00E5FF), checkmarkColor = Color(0xFF0A0618)))
                    Text("Remember my choice", fontSize = 14.5.sp, color = Color(0xFFEDE8F8))
                }
                Text("You can change this later in Settings.", fontSize = 12.5.sp, color = Color(0xFFB9ADD6), modifier = Modifier.padding(start = 4.dp))
            }
        }
    }
}
