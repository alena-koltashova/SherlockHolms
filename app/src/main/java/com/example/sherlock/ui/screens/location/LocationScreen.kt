package com.example.sherlock.ui.screens.location

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sherlock.R
import com.example.sherlock.SherlockApplication
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Teal
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.t
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@Composable
fun LocationScreen(
    caseId: Int,
    onBack: () -> Unit,
    onClueClick: (Int) -> Unit,
    onGoToVersions: (Int) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as SherlockApplication
    val clueDao = application.database.clueDao()
    val caseDao = application.database.caseDao()

    val cluesFlow = remember { clueDao.getCluesByCaseFlow(caseId) }
    val clues by cluesFlow.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    val foundCount = clues.count { it.isFound }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(DarkBlue)) {
        val screenWidth = maxWidth
        val screenHeight = maxHeight
        val isPortrait = screenHeight > screenWidth

        // ОДНА КАРТИНКА НА ВСЕ ДЕЛА
        Image(
            painter = painterResource(id = R.drawable.bg_swamp),
            contentDescription = "Location Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Легкое затемнение для читаемости текста
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)))

        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp).align(Alignment.TopStart),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(containerColor = DarkBlue.copy(alpha = 0.6f))
            ) {
                Text(t("← Назад", "← Back"), color = Yellow, fontSize = 16.sp)
            }
        }

        clues.forEachIndexed { index, clue ->
            val offsetX = when(index) {
                0 -> screenWidth * 0.1f
                1 -> screenWidth * 0.65f
                2 -> screenWidth * 0.25f
                3 -> screenWidth * 0.7f
                4 -> screenWidth * 0.45f
                else -> screenWidth * 0.5f
            }
            val offsetY = when(index) {
                0 -> screenHeight * 0.15f
                1 -> screenHeight * 0.25f
                2 -> screenHeight * 0.35f
                3 -> screenHeight * 0.45f
                4 -> screenHeight * 0.55f
                else -> screenHeight * 0.5f
            }

            Box(
                modifier = Modifier
                    .offset(x = offsetX, y = offsetY)
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(if (clue.isFound) Teal.copy(alpha = 0.8f) else Yellow)
                    .clickable {
                        if (!clue.isFound) {
                            scope.launch {
                                clueDao.updateClue(clue.copy(isFound = true, isAddedToCase = true))
                                val currentCase = caseDao.getCaseById(caseId)
                                if (currentCase != null) {
                                    val newCount = clueDao.getCluesByCaseFlow(caseId).first().count { it.isFound }
                                    caseDao.updateCase(currentCase.copy(cluesFound = newCount))
                                }
                            }
                        }
                        onClueClick(clue.id)
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(text = if (clue.isFound) "✅" else "🔍", fontSize = 28.sp)
            }
        }

        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(if (isPortrait) 16.dp else 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkBlue.copy(alpha = 0.9f))
        ) {
            Column(
                modifier = Modifier.padding(if (isPortrait) 16.dp else 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = t("Найдено улик: ", "Clues found: ") + "$foundCount " + t("из", "of") + " ${clues.size}",
                    color = Yellow,
                    fontSize = if (isPortrait) 20.sp else 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                LinearProgressIndicator(
                    progress = { if (clues.isNotEmpty()) foundCount.toFloat() / clues.size else 0f },
                    modifier = Modifier.fillMaxWidth().height(if (isPortrait) 8.dp else 4.dp).clip(RoundedCornerShape(4.dp)),
                    color = Yellow,
                    trackColor = Teal.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (foundCount < clues.size) t("Подсказка: Нажимайте на лупы.", "Hint: Tap the magnifying glasses.")
                    else t("Вы собрали все улики! Пора выдвигать версию.", "You found all clues! Time to make a deduction."),
                    color = Color.White,
                    fontSize = if (isPortrait) 14.sp else 12.sp,
                    textAlign = TextAlign.Center
                )

                if (foundCount >= clues.size && clues.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onGoToVersions(caseId) },
                        modifier = Modifier.fillMaxWidth().height(if (isPortrait) 50.dp else 40.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue)
                    ) {
                        Text(t("Выдвинуть версию", "Make Deduction"), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}