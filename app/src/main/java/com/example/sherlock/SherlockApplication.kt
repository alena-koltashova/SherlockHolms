package com.example.sherlock

import android.app.Application
import com.example.sherlock.data.local.db.AppDatabase
import com.example.sherlock.data.local.db.entities.CaseEntity
import com.example.sherlock.data.local.db.entities.ClueEntity
import com.example.sherlock.data.local.db.entities.UserEntity
import com.example.sherlock.data.local.db.entities.VersionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SherlockApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())
    val database by lazy { AppDatabase.getDatabase(this) }

    override fun onCreate() {
        super.onCreate()

        applicationScope.launch(Dispatchers.IO) {
            val caseDao = database.caseDao()
            if (caseDao.getAllCasesFlow().first().isEmpty()) {
                seedDatabase()
            }
        }
    }

    private suspend fun seedDatabase() {
        val db = database
        db.userDao().insertUser(UserEntity(email = "test@mail.ru", passwordHash = "123456"))

        // === ДЕЛО 1: Собака Баскервилей ===
        val case1Id = db.caseDao().insertCase(CaseEntity(title = "Собака Баскервилей", description = "Смерть сэра Чарльза.", imageName = "bg_case1", status = "IN_PROGRESS", totalClues = 5))
        db.clueDao().insertClue(ClueEntity(caseId = case1Id.toInt(), title = "След ботинка", description = "Четкий отпечаток возле тела.", details = "Размер 43.", imageName = "clue_boot", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case1Id.toInt(), title = "Разбитое стекло", description = "Окно выбито.", details = "Разбито снаружи.", imageName = "clue_glass"))
        db.clueDao().insertClue(ClueEntity(caseId = case1Id.toInt(), title = "Чёрная перчатка", description = "Кожаная перчатка.", details = "Найдена в кустах.", imageName = "clue_glove", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case1Id.toInt(), title = "Письмо", description = "Угроза.", details = "Написано кровью.", imageName = "clue_letter"))
        db.clueDao().insertClue(ClueEntity(caseId = case1Id.toInt(), title = "Сломанная ветка", description = "Кто-то пробирался через кусты.", details = "Ветка сломана недавно.", imageName = "clue_branch"))
        db.versionDao().insertVersion(VersionEntity(caseId = case1Id.toInt(), title = "Преступник проник через окно", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case1Id.toInt(), title = "Преступник вошёл через главный вход", isCorrect = true))
        db.versionDao().insertVersion(VersionEntity(caseId = case1Id.toInt(), title = "Преступник использовал подземный ход", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case1Id.toInt(), title = "Преступник уже находился внутри поместья", isCorrect = false))

        // === ДЕЛО 2: Скандал в Богемии ===
        val case2Id = db.caseDao().insertCase(CaseEntity(title = "Скандал в Богемии", description = "Компрометирующая фотография.", imageName = "bg_case2", status = "NOT_STARTED", totalClues = 5))
        db.clueDao().insertClue(ClueEntity(caseId = case2Id.toInt(), title = "Фотография Ирэн", description = "Снимок с королем.", details = "Спрятана в тайнике.", imageName = "clue_photo", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case2Id.toInt(), title = "Пепел от сигары", description = "Окурок в пепельнице.", details = "Дорогой табак.", imageName = "clue_ash"))
        db.clueDao().insertClue(ClueEntity(caseId = case2Id.toInt(), title = "Письмо от короля", description = "Требование вернуть фото.", details = "Написано на гербовой бумаге.", imageName = "clue_king_letter", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case2Id.toInt(), title = "След от туфли", description = "Женский след у окна.", details = "Маленький размер.", imageName = "clue_shoe", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case2Id.toInt(), title = "Обугленная ткань", description = "Кусок занавески.", details = "Пахнет дымом.", imageName = "clue_burnt"))
        db.versionDao().insertVersion(VersionEntity(caseId = case2Id.toInt(), title = "Ирэн шантажирует короля", isCorrect = true))
        db.versionDao().insertVersion(VersionEntity(caseId = case2Id.toInt(), title = "Фотография была украдена вором", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case2Id.toInt(), title = "Фотография — подделка", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case2Id.toInt(), title = "Ирэн спрятала фото в тайнике", isCorrect = false))

        // === ДЕЛО 3: Пёстрая лента ===
        val case3Id = db.caseDao().insertCase(CaseEntity(title = "Пёстрая лента", description = "Загадочная смерть сестры.", imageName = "bg_case3", status = "NOT_STARTED", totalClues = 5))
        db.clueDao().insertClue(ClueEntity(caseId = case3Id.toInt(), title = "Вентиляционное отверстие", description = "Странное отверстие в стене.", details = "Ведет в комнату отчима.", imageName = "clue_vent", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case3Id.toInt(), title = "Сломанный замок", description = "Замок на двери сломан.", details = "Кто-то заходил ночью.", imageName = "clue_lock"))
        db.clueDao().insertClue(ClueEntity(caseId = case3Id.toInt(), title = "Свисток", description = "Странный свист по ночам.", details = "Слышала сестра перед смертью.", imageName = "clue_whistle", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case3Id.toInt(), title = "Блюдце с молоком", description = "Стоит в комнате доктора.", details = "Для чего нужно молоко?", imageName = "clue_milk"))
        db.clueDao().insertClue(ClueEntity(caseId = case3Id.toInt(), title = "Пятнистая лента", description = "Ядовитая змея в комнате.", details = "Болотная гадюка.", imageName = "clue_snake", isImportant = true))
        db.versionDao().insertVersion(VersionEntity(caseId = case3Id.toInt(), title = "Доктор Ройлотт использовал ядовитую змею", isCorrect = true))
        db.versionDao().insertVersion(VersionEntity(caseId = case3Id.toInt(), title = "Убийство совершила цыганская банда", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case3Id.toInt(), title = "Сестра умерла от испуга", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case3Id.toInt(), title = "Смерть наступила из-за отравления", isCorrect = false))

        // === ДЕЛО 4: Тайна Боскомской долины ===
        val case4Id = db.caseDao().insertCase(CaseEntity(title = "Тайна Боскомской долины", description = "Убийство в парке.", imageName = "bg_case4", status = "NOT_STARTED", totalClues = 5))
        db.clueDao().insertClue(ClueEntity(caseId = case4Id.toInt(), title = "Следы на песке", description = "Следы тяжелых ботинок.", details = "Похоже на обувь лесничего.", imageName = "clue_footprints", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case4Id.toInt(), title = "Окурок сигары", description = "Редкий сорт табака.", details = "Такой курит только лесничий.", imageName = "clue_cigar", isImportant = true))
        db.clueDao().insertClue(ClueEntity(caseId = case4Id.toInt(), title = "Плащ", description = "Плащ сына Маккарти.", details = "Найден в кустах.", imageName = "clue_cloak"))
        db.clueDao().insertClue(ClueEntity(caseId = case4Id.toInt(), title = "Камень", description = "Орудие убийства.", details = "Найден в траве.", imageName = "clue_stone"))
        db.clueDao().insertClue(ClueEntity(caseId = case4Id.toInt(), title = "Письмо с угрозами", description = "Письмо от лесничего.", details = "Угрожал мистеру Маккарти.", imageName = "clue_threat_letter", isImportant = true))

        db.versionDao().insertVersion(VersionEntity(caseId = case4Id.toInt(), title = "Убийство совершил сын", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case4Id.toInt(), title = "Убийство совершил лесничий", isCorrect = true))
        db.versionDao().insertVersion(VersionEntity(caseId = case4Id.toInt(), title = "Убийство совершила банда", isCorrect = false))
        db.versionDao().insertVersion(VersionEntity(caseId = case4Id.toInt(), title = "Смерть наступила от несчастного случая", isCorrect = false))
    }
}