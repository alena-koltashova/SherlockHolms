package com.example.sherlock.ui.screens.cases

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sherlock.data.local.db.entities.CaseEntity
import com.example.sherlock.ui.theme.DarkBlue
import com.example.sherlock.ui.theme.Teal
import com.example.sherlock.ui.theme.Yellow
import com.example.sherlock.utils.LocalLanguage
import com.example.sherlock.utils.t
import com.example.sherlock.utils.translateCaseTitle

@Composable
fun CaseSelectionScreen(
    onBack: () -> Unit,
    onCaseClick: (Int) -> Unit,
    onCluesTabClick: () -> Unit,
    onVersionsTabClick: (Int) -> Unit,
    viewModel: CaseViewModel = viewModel()
) {
    val cases by viewModel.cases.collectAsState()
    val activeCase = cases.find { it.status == "IN_PROGRESS" } ?: cases.firstOrNull()

    Scaffold(
        bottomBar = {
            NavigationBar(containerColor = DarkBlue) {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Text("📁", fontSize = 24.sp) },
                    label = { Text(t("Дела", "Cases")) },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = Yellow, selectedTextColor = Yellow, indicatorColor = Teal)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onCluesTabClick,
                    icon = { Text("🔍", fontSize = 24.sp) },
                    label = { Text(t("Улики", "Clues")) },
                    colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.White, unselectedTextColor = Color.White)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = { if (activeCase != null) onVersionsTabClick(activeCase.id) },
                    icon = { Text("⚖️", fontSize = 24.sp) },
                    label = { Text(t("Версии", "Versions")) },
                    colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.White, unselectedTextColor = Color.White)
                )
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBlue)
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) { Text(t("Назад", "Back"), color = Yellow, fontSize = 16.sp) }
                Text(t("Новые дела", "New Cases"), color = Yellow, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(60.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                items(cases) { case ->
                    CaseCard(case = case, onClick = { onCaseClick(case.id) })
                }
            }
        }
    }
}

@Composable
fun CaseCard(case: CaseEntity, onClick: () -> Unit) {
    val currentLang = LocalLanguage.current

    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(140.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Teal)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = translateCaseTitle(case.title, currentLang),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            val statusText = when (case.status) {
                "IN_PROGRESS" -> t("В процессе", "In Progress")
                "SOLVED" -> t("Раскрыто", "Solved")
                "NOT_STARTED" -> t("Не начато", "Not Started")
                else -> case.status
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = t("Статус: ", "Status: ") + statusText, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                Text(text = t("Улик: ", "Clues: ") + "${case.cluesFound}/${case.totalClues}", color = Yellow, fontWeight = FontWeight.Bold)
            }
        }
    }
}