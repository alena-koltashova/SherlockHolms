package com.example.sherlock.ui.screens.version

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sherlock.SherlockApplication
import com.example.sherlock.data.local.db.entities.ClueEntity
import com.example.sherlock.data.local.db.entities.VersionEntity
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Teal
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.LocalLanguage
import com.example.sherlock.utils.t
import com.example.sherlock.utils.translateVersionTitle
import kotlinx.coroutines.flow.first

@Composable
fun VersionSelectionScreen(
    caseId: Int,
    onBack: () -> Unit,
    onVersionSelected: (Int) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as SherlockApplication
    val versionDao = application.database.versionDao()
    val clueDao = application.database.clueDao()
    val currentLang = LocalLanguage.current

    var versions by remember { mutableStateOf<List<VersionEntity>>(emptyList()) }
    var foundClues by remember { mutableStateOf<List<ClueEntity>>(emptyList()) }
    var selectedVersionId by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(caseId) {
        versions = versionDao.getVersionsByCase(caseId)
        foundClues = clueDao.getCluesByCaseFlow(caseId).first().filter { it.isFound }
    }

    // Умная функция: подбирает картинку по названию версии
    fun getVersionImageName(versionTitle: String): String {
        return when {
            // Дело 1
            versionTitle.contains("окно", ignoreCase = true) -> "ver_window"
            versionTitle.contains("главный вход", ignoreCase = true) -> "ver_door"
            versionTitle.contains("подземный ход", ignoreCase = true) -> "ver_tunnel"
            versionTitle.contains("внутри", ignoreCase = true) -> "ver_inside"
            // Дело 2
            versionTitle.contains("шантаж", ignoreCase = true) -> "ver_blackmail"
            versionTitle.contains("украдена", ignoreCase = true) -> "ver_thief"
            versionTitle.contains("подделка", ignoreCase = true) -> "ver_fake"
            versionTitle.contains("тайнике", ignoreCase = true) -> "ver_hiding"
            // Дело 3
            versionTitle.contains("змею", ignoreCase = true) -> "ver_snake"
            versionTitle.contains("банда", ignoreCase = true) -> "ver_gang"
            versionTitle.contains("испуга", ignoreCase = true) -> "ver_fright"
            versionTitle.contains("отравления", ignoreCase = true) -> "ver_poison"
            // Дело 4
            versionTitle.contains("сын", ignoreCase = true) -> "ver_son"
            versionTitle.contains("лесничий", ignoreCase = true) -> "ver_gamekeeper"
            versionTitle.contains("случая", ignoreCase = true) -> "ver_accident"
            else -> ""
        }
    }

    fun getMatchingClueCount(versionTitle: String): Int {
        val keywords = when {
            versionTitle.contains("окно", ignoreCase = true) -> listOf("стекло", "окно", "осколк")
            versionTitle.contains("главный вход", ignoreCase = true) -> listOf("ботинк", "след", "перчатк", "грязь")
            versionTitle.contains("подземный ход", ignoreCase = true) -> listOf("ветк", "куст", "земл")
            versionTitle.contains("внутри", ignoreCase = true) -> listOf("письм", "угроз", "кров")
            versionTitle.contains("шантаж", ignoreCase = true) -> listOf("фотограф", "ирэн", "письм")
            versionTitle.contains("украдена", ignoreCase = true) -> listOf("туфл", "след", "вор")
            versionTitle.contains("подделка", ignoreCase = true) -> listOf("обугл", "ткан", "пепел")
            versionTitle.contains("тайнике", ignoreCase = true) -> listOf("туфл", "след", "обугл")
            versionTitle.contains("змею", ignoreCase = true) -> listOf("лента", "змея", "укус", "вентиляц")
            versionTitle.contains("банда", ignoreCase = true) -> listOf("цыган", "свист", "отверстие")
            versionTitle.contains("испуга", ignoreCase = true) -> listOf("замок", "свист", "металл")
            versionTitle.contains("отравления", ignoreCase = true) -> listOf("молок", "блюдц", "яд")
            versionTitle.contains("сын", ignoreCase = true) -> listOf("плащ", "сын", "крик")
            versionTitle.contains("лесничий", ignoreCase = true) -> listOf("след", "окур", "сигар", "письм", "леснич")
            versionTitle.contains("банда", ignoreCase = true) -> listOf("маск", "шум", "толп")
            versionTitle.contains("случая", ignoreCase = true) -> listOf("камен", "упал", "трава")
            else -> emptyList()
        }

        return foundClues.count { clue ->
            keywords.any { keyword -> clue.title.contains(keyword, ignoreCase = true) || clue.description.contains(keyword, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBlue).padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text(t("← Назад", "← Back"), color = Yellow) }

        Text(
            text = t("Выберите одну из предложенных версий и укажите, какие улики её подтверждают:", "Choose one of the versions and specify which clues confirm it:"),
            color = Color.White,
            fontSize = 16.sp,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(versions) { version ->
                val isSelected = selectedVersionId == version.id
                val matchCount = getMatchingClueCount(version.title)

                // Пытаемся найти картинку в ресурсах
                val imageName = getVersionImageName(version.title)
                val resId = if (imageName.isNotEmpty()) {
                    context.resources.getIdentifier(imageName, "drawable", context.packageName)
                } else 0

                Card(
                    onClick = { selectedVersionId = version.id },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = if (isSelected) Yellow else Teal)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // ЕСЛИ КАРТИНКА ЕСТЬ - ПОКАЗЫВАЕМ ЕЁ
                        if (resId != 0) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = "Version Image",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(DarkBlue.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp))
                            )
                        } else {
                            // ЕСЛИ КАРТИНКИ НЕТ - ПОКАЗЫВАЕМ ЗАГЛУШКУ
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .background(DarkBlue.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(t("Фото", "Photo"), color = Color.White, fontSize = 12.sp)
                            }
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = translateVersionTitle(version.title, currentLang),
                                color = if (isSelected) DarkBlue else Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = t("Найдено подходящих улик: ", "Matching clues found: ") + matchCount,
                                color = if (isSelected) DarkBlue.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.7f),
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { selectedVersionId?.let { onVersionSelected(it) } },
            enabled = selectedVersionId != null,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue)
        ) {
            Text(t("Далее", "Next"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}