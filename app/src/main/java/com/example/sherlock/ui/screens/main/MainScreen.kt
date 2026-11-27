package com.example.sherlock.ui.screens.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sherlock.R
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Teal
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.t

@Composable
fun MainScreen(
    onContinue: () -> Unit,
    onNewCases: () -> Unit,
    onClueRegistry: () -> Unit,
    onSettings: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        // Проверяем ориентацию экрана
        val isPortrait = maxHeight > maxWidth

        Image(
            painter = painterResource(id = R.drawable.bg_main),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(modifier = Modifier.fillMaxSize().background(DarkBlue.copy(alpha = 0.6f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                // В горизонтальном режиме добавляем прокрутку, в вертикальном - нет
                .then(if (isPortrait) Modifier else Modifier.verticalScroll(rememberScrollState()))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(if (isPortrait) 60.dp else 24.dp))

            Text(t("ШЕРЛОК", "SHERLOCK"), color = Yellow, fontSize = 56.sp, fontWeight = FontWeight.Bold, letterSpacing = 6.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(t("Тайны, которые нужно раскрыть", "Mysteries to solve"), color = Color.White.copy(alpha = 0.85f), fontSize = 15.sp)

            // Если вертикально - распираем пустотой, чтобы кнопки упали вниз.
            // Если горизонтально - просто отступаем, чтобы дать место прокрутке.
            if (isPortrait) {
                Spacer(modifier = Modifier.weight(1f))
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }

            Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue), shape = RoundedCornerShape(14.dp)) {
                Text(t("Продолжить", "Continue"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onNewCases, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue), shape = RoundedCornerShape(14.dp)) {
                Text(t("Новые дела", "New Cases"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onClueRegistry, modifier = Modifier.fillMaxWidth().height(56.dp), border = BorderStroke(2.dp, Teal), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkBlue.copy(alpha = 0.5f))) {
                Text(t("Реестр улик", "Clue Registry"), color = Color.White, fontSize = 17.sp)
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = onSettings, modifier = Modifier.fillMaxWidth().height(56.dp), border = BorderStroke(2.dp, Teal), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = DarkBlue.copy(alpha = 0.5f))) {
                Text(t("Настройки", "Settings"), color = Color.White, fontSize = 17.sp)
            }

            if (isPortrait) {
                Spacer(modifier = Modifier.height(24.dp))
            } else {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}