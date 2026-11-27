package com.example.sherlock.ui.screens.registry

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
import com.example.sherlock.utils.translateClueDesc
import com.example.sherlock.utils.translateClueTitle
import kotlinx.coroutines.launch

@Composable
fun ClueRegistryScreen(
    onBack: () -> Unit,
    onClueClick: (Int) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as SherlockApplication
    val clueDao = application.database.clueDao()
    val scope = rememberCoroutineScope()

    val cluesFlow = remember { clueDao.getAllFoundCluesFlow() }
    val allClues by cluesFlow.collectAsState(initial = emptyList())

    var selectedFilter by remember { mutableStateOf("ALL") }

    val filteredClues = when (selectedFilter) {
        "IMPORTANT" -> allClues.filter { it.isImportant }
        "CHECKED" -> allClues.filter { it.isChecked }
        "UNCHECKED" -> allClues.filter { !it.isChecked }
        else -> allClues
    }

    Column(
        modifier = Modifier.fillMaxSize().background(DarkBlue).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) { Text(t("← Назад", "← Back"), color = Yellow, fontSize = 16.sp) }
            Text(t("Реестр улик", "Clue Registry"), color = Yellow, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(60.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterButton(t("Все", "All"), selectedFilter == "ALL") { selectedFilter = "ALL" }
            FilterButton(t("Важные", "Important"), selectedFilter == "IMPORTANT") { selectedFilter = "IMPORTANT" }
            FilterButton(t("Провер.", "Checked"), selectedFilter == "CHECKED") { selectedFilter = "CHECKED" }
            FilterButton(t("Непров.", "Unchecked"), selectedFilter == "UNCHECKED") { selectedFilter = "UNCHECKED" }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredClues.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(t("Улик в этой категории пока нет.", "No clues in this category yet."), color = Color.White.copy(alpha = 0.6f))
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(filteredClues) { clue ->
                    RegistryClueCard(
                        clue = clue,
                        onClick = { onClueClick(clue.id) },
                        onDelete = { scope.launch { clueDao.deleteClue(clue) } }
                    )
                }
            }
        }
    }
}

@Composable
fun FilterButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = if (isSelected) Yellow else Teal.copy(alpha = 0.3f), contentColor = if (isSelected) DarkBlue else Color.White),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        modifier = Modifier.height(36.dp)
    ) {
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun RegistryClueCard(clue: ClueEntity, onClick: () -> Unit, onDelete: () -> Unit) {
    val currentLang = LocalLanguage.current

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Teal.copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = translateClueTitle(clue.title, currentLang),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = translateClueDesc(clue.description, currentLang),
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (clue.isChecked) t("✅ Проверено", "✅ Checked") else t("⏳ Не проверено", "⏳ Unchecked"),
                    color = if (clue.isChecked) Yellow else Color.White.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
            TextButton(onClick = onDelete) {
                Text(t("Удалить", "Delete"), color = Color.Red, fontWeight = FontWeight.Bold)
            }
        }
    }
}