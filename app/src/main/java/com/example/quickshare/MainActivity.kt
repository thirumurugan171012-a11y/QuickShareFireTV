package com.example.quickshare

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF00689F)
private val Ink = Color(0xFF17212B)
private val Muted = Color(0xFF64748B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val incoming = intent?.takeIf { it.action == Intent.ACTION_SEND }
            ?.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        setContent { QuickShareApp(incoming) }
    }
}

private enum class Screen { HOME, SEND, RECEIVE, DISCOVER, SETTINGS }

@Composable
private fun QuickShareApp(incomingUri: Uri?) {
    var screen by remember { mutableStateOf(if (incomingUri != null) Screen.RECEIVE else Screen.HOME) }
    var selectedName by remember { mutableStateOf("Fire TV Stick") }
    var visible by remember { mutableStateOf(true) }
    val context = LocalContext.current

    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = context.contentResolver.getType(uri) ?: "*/*"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(send, "Share file using"))
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(primary = Blue, background = Color(0xFFF7FAFC))
    ) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF7FAFC)) {
            Row(Modifier.fillMaxSize().padding(28.dp)) {
                Column(Modifier.width(230.dp).fillMaxHeight()) {
                    Text("QUICK SHARE", color = Blue, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(28.dp))
                    SideItem("Home", screen == Screen.HOME) { screen = Screen.HOME }
                    SideItem("Send files", screen == Screen.SEND) { screen = Screen.SEND }
                    SideItem("Receive files", screen == Screen.RECEIVE) { screen = Screen.RECEIVE }
                    SideItem("Discover", screen == Screen.DISCOVER) { screen = Screen.DISCOVER }
                    SideItem("Settings", screen == Screen.SETTINGS) { screen = Screen.SETTINGS }
                    Spacer(Modifier.weight(1f))
                    Text("Fire TV edition", color = Muted, fontSize = 12.sp)
                }
                VerticalDivider(color = Color(0xFFE2E8F0), modifier = Modifier.fillMaxHeight())
                Column(
                    Modifier.weight(1f).fillMaxHeight().padding(start = 34.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    when (screen) {
                        Screen.HOME -> {
                            Text("Share files simply.", fontSize = 34.sp, color = Ink, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(8.dp))
                            Text("Choose an action to get started.", color = Muted, fontSize = 18.sp)
                            Spacer(Modifier.height(28.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                ActionCard("Send files", "Choose a file and share it with an installed app") { screen = Screen.SEND }
                                ActionCard("Receive files", "Receive content shared to this app") { screen = Screen.RECEIVE }
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(if (visible) "Visibility setting: on" else "Visibility setting: off", color = Muted)
                        }
                        Screen.SEND -> {
                            Heading("Send files", "Pick a file from storage. Android will show available sharing apps.")
                            Spacer(Modifier.height(22.dp))
                            ActionCard("Browse files", "Open the Fire TV file picker") { filePicker.launch(arrayOf("*/*")) }
                        }
                        Screen.RECEIVE -> {
                            Heading("Receive files", "This app can be selected from Android's share menu.")
                            Spacer(Modifier.height(12.dp))
                            Text(
                                if (incomingUri != null) "A shared item was passed to this app. Full peer-to-peer receiving is not implemented."
                                else "No incoming file in this session.",
                                color = Muted, fontSize = 17.sp
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("Note: this is not Google's Quick Share protocol.", color = Blue)
                        }
                        Screen.DISCOVER -> {
                            Heading("Discover devices", "Nearby device discovery is not implemented in this starter app.")
                            Spacer(Modifier.height(12.dp))
                            Text("No devices found.", color = Muted)
                        }
                        Screen.SETTINGS -> {
                            Heading("Settings", "Basic app preferences")
                            Spacer(Modifier.height(16.dp))
                            OutlinedTextField(
                                value = selectedName,
                                onValueChange = { selectedName = it },
                                label = { Text("Device name") },
                                singleLine = true
                            )
                            Spacer(Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Visible in app", color = Ink)
                                Spacer(Modifier.width(12.dp))
                                Switch(checked = visible, onCheckedChange = { visible = it })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SideItem(label: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Color(0xFFE5F2FA) else Color.Transparent,
        border = if (focused) BorderStroke(2.dp, Blue) else null,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp).onFocusChanged { focused = it.isFocused }
    ) {
        Text(label, Modifier.padding(horizontal = 16.dp, vertical = 14.dp), color = if (selected) Blue else Ink, fontSize = 17.sp)
    }
}

@Composable
private fun ActionCard(title: String, description: String, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        border = BorderStroke(if (focused) 3.dp else 1.dp, if (focused) Blue else Color(0xFFE2E8F0)),
        modifier = Modifier.widthIn(min = 230.dp, max = 300.dp).heightIn(min = 125.dp).onFocusChanged { focused = it.isFocused }
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.Center) {
            Text(title, color = Blue, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Text(description, color = Muted, fontSize = 14.sp)
        }
    }
}

@Composable
private fun Heading(title: String, subtitle: String) {
    Text(title, fontSize = 32.sp, color = Ink, fontWeight = FontWeight.SemiBold)
    Spacer(Modifier.height(8.dp))
    Text(subtitle, fontSize = 17.sp, color = Muted)
}
