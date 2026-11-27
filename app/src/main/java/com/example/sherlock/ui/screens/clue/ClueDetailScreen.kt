package com.example.sherlock.ui.screens.clue

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sherlock.SherlockApplication
import com.example.sherlock.data.local.db.entities.ClueEntity
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Teal
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.LocalLanguage
import com.example.sherlock.utils.t
import com.example.sherlock.utils.translateClueDesc
import com.example.sherlock.utils.translateClueDetails
import com.example.sherlock.utils.translateClueTitle
import kotlinx.coroutines.launch

@Composable
fun ClueDetailScreen(
    clueId: Int,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as SherlockApplication
    val clueDao = application.database.clueDao()
    val scope = rememberCoroutineScope()
    val currentLang = LocalLanguage.current

    var clue by remember { mutableStateOf<ClueEntity?>(null) }

    LaunchedEffect(clueId) {
        clue = clueDao.getClueById(clueId)
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBlue).padding(16.dp).verticalScroll(rememberScrollState())
    ) {
        TextButton(onClick = onBack) { Text(t("← Назад к локации", "← Back to location"), color = Yellow) }

        clue?.let { currentClue ->
            Spacer(modifier = Modifier.height(16.dp))

            // Ищем картинку по имени из базы данных
            val imageResId = context.resources.getIdentifier(currentClue.imageName, "drawable", context.packageName)

            if (imageResId != 0) {
                // Если картинка найдена, показываем её
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = currentClue.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
            } else {
                // Если картинки нет, показываем заглушку
                Box(
                    modifier = Modifier.fillMaxWidth().height(200.dp).background(Teal.copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(t("Фото: ", "Photo: ") + currentClue.imageName, color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = translateClueTitle(currentClue.title, currentLang),
                color = Yellow,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = translateClueDesc(currentClue.description, currentLang),
                color = Color.White,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = t("Подробности: ", "Details: ") + translateClueDetails(currentClue.details, currentLang),
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    scope.launch {
                        val updated = currentClue.copy(isChecked = true)
                        clueDao.updateClue(updated)
                        clue = updated
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (currentClue.isChecked) Teal else Yellow)
            ) {
                Text(
                    text = if (currentClue.isChecked) t("Улика изучена ✓", "Clue studied ✓") else t("Изучить подробнее", "Study more"),
                    color = DarkBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        } ?: run {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Yellow) }
        }
    }
}