package com.example.sherlock.ui.screens.settings

import android.content.Context
import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sherlock.SherlockApplication
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Teal
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.t
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    currentLanguage: String,
    onLanguageChange: (String) -> Unit,
    onResetProgress: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as SherlockApplication
    val database = application.database
    val scope = rememberCoroutineScope()
    val sharedPreferences = context.getSharedPreferences("sherlock_prefs", Context.MODE_PRIVATE)

    var soundEnabled by remember { mutableStateOf(sharedPreferences.getBoolean("sound_enabled", true)) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    LaunchedEffect(soundEnabled) {
        if (soundEnabled) {
            try {
                val resId = context.resources.getIdentifier("sherlock_theme", "raw", context.packageName)
                if (resId != 0) {
                    mediaPlayer = MediaPlayer.create(context, resId)
                    mediaPlayer?.isLooping = true
                    mediaPlayer?.start()
                }
            } catch (e: Exception) { e.printStackTrace() }
        } else {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            mediaPlayer = null
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBlue)
            .verticalScroll(rememberScrollState()) // <-- ПРОКРУТКА
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text(t("← Назад", "← Back"), color = Yellow) }
            Text(t("Настройки", "Settings"), color = Yellow, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 16.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(t("Звук", "Sound"), color = Color.White, fontSize = 18.sp)
            Switch(
                checked = soundEnabled,
                onCheckedChange = {
                    soundEnabled = it
                    sharedPreferences.edit().putBoolean("sound_enabled", it).apply()
                },
                colors = SwitchDefaults.colors(checkedThumbColor = Yellow)
            )
        }

        Divider(color = Color.White.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 16.dp))

        Text(t("Язык приложения", "Application Language"), color = Color.White, fontSize = 18.sp, modifier = Modifier.padding(bottom = 8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Button(
                onClick = { onLanguageChange("ru") },
                colors = ButtonDefaults.buttonColors(containerColor = if (currentLanguage == "ru") Yellow else Teal, contentColor = if (currentLanguage == "ru") DarkBlue else Color.White),
                modifier = Modifier.weight(1f)
            ) { Text("Русский", fontWeight = FontWeight.Bold) }

            Button(
                onClick = { onLanguageChange("en") },
                colors = ButtonDefaults.buttonColors(containerColor = if (currentLanguage == "en") Yellow else Teal, contentColor = if (currentLanguage == "en") DarkBlue else Color.White),
                modifier = Modifier.weight(1f)
            ) { Text("English", fontWeight = FontWeight.Bold) }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = {
                scope.launch(Dispatchers.IO) {
                    database.clearAllTables()
                    launch(Dispatchers.Main) { onResetProgress() }
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f))
        ) {
            Text(t("Сбросить игровой прогресс", "Reset Game Progress"), color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}