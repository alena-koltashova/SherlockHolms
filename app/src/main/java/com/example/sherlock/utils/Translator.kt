package com.example.sherlock.utils

fun translateCaseTitle(title: String, lang: String): String {
    if (lang != "en") return title
    return when (title) {
        "Собака Баскервилей" -> "The Hound of the Baskervilles"
        "Скандал в Богемии" -> "A Scandal in Bohemia"
        "Пёстрая лента" -> "The Speckled Band"
        "Тайна Боскомской долины" -> "The Boscombe Valley Mystery"
        else -> title
    }
}

fun translateClueTitle(title: String, lang: String): String {
    if (lang != "en") return title
    return when (title) {
        "След ботинка" -> "Boot print"
        "Разбитое стекло" -> "Broken glass"
        "Чёрная перчатка" -> "Black glove"
        "Письмо" -> "Letter"
        "Сломанная ветка" -> "Broken branch"
        "Фотография Ирэн" -> "Irene's photograph"
        "Пепел от сигары" -> "Cigar ash"
        "Письмо от короля" -> "Letter from the King"
        "След от туфли" -> "Shoe print"
        "Обугленная ткань" -> "Burnt fabric"
        "Вентиляционное отверстие" -> "Ventilation hole"
        "Сломанный замок" -> "Broken lock"
        "Свисток" -> "Whistle"
        "Блюдце с молоком" -> "Saucer of milk"
        "Пятнистая лента" -> "Speckled band"
        "Следы на песке" -> "Footprints in the sand"
        "Окурок сигары" -> "Cigar butt"
        "Плащ" -> "Cloak"
        "Камень" -> "Stone"
        "Письмо с угрозами" -> "Threatening letter"
        else -> title
    }
}

fun translateClueDesc(desc: String, lang: String): String {
    if (lang != "en") return desc
    return when (desc) {
        "Четкий отпечаток возле тела." -> "Clear print near the body."
        "Окно выбито." -> "The window is broken."
        "Кожаная перчатка." -> "Leather glove."
        "Угроза." -> "Threat."
        "Кто-то пробирался через кусты." -> "Someone was sneaking through the bushes."
        "Снимок с королем." -> "A snapshot with the King."
        "Окурок в пепельнице." -> "Cigar butt in the ashtray."
        "Требование вернуть фото." -> "Demand to return the photo."
        "Женский след у окна." -> "Female footprint by the window."
        "Кусок занавески." -> "A piece of curtain."
        "Странное отверстие в стене." -> "A strange hole in the wall."
        "Замок на двери сломан." -> "The door lock is broken."
        "Странный свист по ночам." -> "Strange whistling at night."
        "Стоит в комнате доктора." -> "Stands in the doctor's room."
        "Ядовитая змея в комнате." -> "Venomous snake in the room."
        "Следы тяжелых ботинок." -> "Heavy boot prints."
        "Редкий сорт табака." -> "Rare tobacco."
        "Плащ сына Маккарти." -> "McCarthy's son's cloak."
        "Орудие убийства." -> "Murder weapon."
        "Письмо от лесничего." -> "Letter from the gamekeeper."
        else -> desc
    }
}

fun translateClueDetails(details: String, lang: String): String {
    if (lang != "en") return details
    return when (details) {
        "Размер 43." -> "Size 43."
        "Разбито снаружи." -> "Broken from the outside."
        "Найдена в кустах." -> "Found in the bushes."
        "Написано кровью." -> "Written in blood."
        "Ветка сломана недавно." -> "The branch was broken recently."
        "Спрятана в тайнике." -> "Hidden in a cache."
        "Дорогой табак." -> "Expensive tobacco."
        "Написано на гербовой бумаге." -> "Written on stamped paper."
        "Маленький размер." -> "Small size."
        "Пахнет дымом." -> "Smells like smoke."
        "Ведет в комнату отчима." -> "Leads to the stepfather's room."
        "Кто-то заходил ночью." -> "Someone came in at night."
        "Слышала сестра перед смертью." -> "The sister heard it before she died."
        "Для чего нужно молоко?" -> "What is the milk for?"
        "Болотная гадюка." -> "Swamp viper."
        "Похоже на обувь лесничего." -> "Looks like the gamekeeper's boots."
        "Такой курит только лесничий." -> "Only the gamekeeper smokes this."
        "Найден в траве." -> "Found in the grass."
        "Угрожал мистеру Маккарти." -> "Threatened Mr. McCarthy."
        else -> details
    }
}

fun translateVersionTitle(title: String, lang: String): String {
    if (lang != "en") return title
    return when (title) {
        "Преступник проник через окно" -> "The criminal entered through the window"
        "Преступник вошёл через главный вход" -> "The criminal entered through the main entrance"
        "Преступник использовал подземный ход" -> "The criminal used an underground passage"
        "Преступник уже находился внутри поместья" -> "The criminal was already inside the estate"
        "Ирэн шантажирует короля" -> "Irene blackmails the King"
        "Фотография была украдена вором" -> "The photograph was stolen by a thief"
        "Фотография — подделка" -> "The photograph is a fake"
        "Ирэн спрятала фото в тайнике" -> "Irene hid the photo in a hiding place"
        "Доктор Ройлотт использовал ядовитую змею" -> "Dr. Roylott used a venomous snake"
        "Убийство совершила цыганская банда" -> "The murder was committed by a gypsy gang"
        "Сестра умерла от испуга" -> "The sister died of fright"
        "Смерть наступила из-за отравления" -> "Death occurred due to poisoning"
        "Убийство совершил сын" -> "The murder was committed by the son"
        "Убийство совершил лесничий" -> "The murder was committed by the gamekeeper"
        "Убийство совершила банда" -> "The murder was committed by a gang"
        "Смерть наступила от несчастного случая" -> "Death occurred due to an accident"
        else -> title
    }
}