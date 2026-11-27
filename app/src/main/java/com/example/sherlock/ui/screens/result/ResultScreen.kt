package com.example.sherlock.ui.screens.result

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sherlock.R
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.t

@Composable
fun ResultScreen(
    isCorrect: Boolean,
    onContinue: () -> Unit,
    onTryOtherClues: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.bg_main), contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(DarkBlue.copy(alpha = 0.7f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()) // <-- ПРОКРУТКА
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isCorrect) t("ДЕЛО РАСКРЫТО!", "CASE SOLVED!") else t("ВЫ ОШИБЛИСЬ", "YOU FAILED"),
                color = if (isCorrect) Yellow else Color.Red,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (isCorrect) t("Вы верно определили преступника и нашли подтверждающие улики. Шерлок гордился бы вами!", "You correctly identified the criminal and found the evidence. Sherlock would be proud!")
                else t("Выбранные улики не подтверждают эту версию. Попробуйте выбрать другие доказательства.", "The selected clues do not confirm this version. Try choosing other evidence."),
                color = Color.White,
                fontSize = 18.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isCorrect) {
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue)) {
                    Text(t("Продолжить", "Continue"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                Button(onClick = onTryOtherClues, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue)) {
                    Text(t("Выбрать другие улики", "Choose other clues"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}