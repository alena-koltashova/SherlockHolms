package com.example.sherlock.ui.screens.version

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
import androidx.compose.ui.platform.LocalContext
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
import com.example.sherlock.utils.translateClueTitle
import kotlinx.coroutines.flow.first

@Composable
fun VersionCheckScreen(
    caseId: Int,
    versionId: Int,
    onBack: () -> Unit,
    onSaveResult: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as SherlockApplication
    val clueDao = application.database.clueDao()
    val versionDao = application.database.versionDao()
    val currentLang = LocalLanguage.current

    var foundClues by remember { mutableStateOf<List<ClueEntity>>(emptyList()) }
    var selectedClueIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var versionTitle by remember { mutableStateOf("") }
    var isCorrectVersion by remember { mutableStateOf(false) }

    LaunchedEffect(caseId, versionId) {
        foundClues = clueDao.getCluesByCaseFlow(caseId).first().filter { it.isFound }
        val versions = versionDao.getVersionsByCase(caseId)
        val currentVersion = versions.find { it.id == versionId }
        isCorrectVersion = currentVersion?.isCorrect ?: false
        versionTitle = currentVersion?.title ?: ""
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBlue).padding(16.dp)
    ) {
        TextButton(onClick = onBack) { Text(t("← Назад", "← Back"), color = Yellow) }

        Text(
            text = t("Какие улики подтверждают версию?", "Which clues confirm the version?"),
            color = Yellow,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 16.dp)
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(foundClues) { clue ->
                val isSelected = selectedClueIds.contains(clue.id)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Teal.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = { checked ->
                                if (checked) selectedClueIds = selectedClueIds + clue.id
                                else selectedClueIds = selectedClueIds - clue.id
                            },
                            colors = CheckboxDefaults.colors(checkedColor = Yellow)
                        )
                        Text(translateClueTitle(clue.title, currentLang), color = Color.White, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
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

                val selectedClues = foundClues.filter { selectedClueIds.contains(it.id) }
                val hasCorrectEvidence = selectedClues.any { clue ->
                    keywords.any { keyword ->
                        clue.title.contains(keyword, ignoreCase = true) ||
                                clue.description.contains(keyword, ignoreCase = true)
                    }
                }

                onSaveResult(isCorrectVersion && hasCorrectEvidence)
            },
            enabled = selectedClueIds.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Yellow, contentColor = DarkBlue)
        ) {
            Text(t("Сохранить версию", "Save Version"), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
    }
}