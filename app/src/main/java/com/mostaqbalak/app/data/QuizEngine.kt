package com.mostaqbalak.app.data

import kotlin.math.abs

enum class AndroidQuizMode {
    MULTIPLE_CHOICE,
    TRUE_FALSE,
    ARRANGE_WORDS,
    LISTEN_CHOOSE,
    COMPLETE_MISSING
}

data class QuizOption(
    val id: String,
    val text: String,
    val isCorrect: Boolean
)

data class GeneratedQuiz(
    val mode: AndroidQuizMode,
    val promptPrimary: String,
    val promptSecondary: String,
    val expectedAnswer: String,
    val options: List<QuizOption> = emptyList(),
    val isTrueStatement: Boolean = true,
    val shuffledWords: List<String> = emptyList()
)

data class LocalizedUiStrings(
    val home: String,
    val curriculum: String,
    val lesson: String,
    val practice: String,
    val settings: String,
    val listen: String,
    val slow: String,
    val quiz: String,
    val backToLesson: String,
    val next: String,
    val checkAnswer: String,
    val clear: String,
    val trueLabel: String,
    val falseLabel: String,
    val autoAdvance: String,
    val correctPrefix: String,
    val startupSounds: String,
    val splashSubtitle: String,
    val of5000Format: (Int) -> String,
    val modeLabels: Map<AndroidQuizMode, String>
)

/**
 * Automatic Intelligent Quiz Generator & 10-Language UI Localizer.
 * Rotates automatically across all 5 formats with zero manual quiz-type menu.
 */
object QuizEngine {

    fun pickAutoMode(
        sentenceId: Int,
        xp: Int,
        completedCount: Int,
        previousMode: AndroidQuizMode?
    ): AndroidQuizMode {
        val level = (xp / 100) + 1
        val cycleBlock = (sentenceId - 1) / 5
        val pos = (sentenceId - 1).mod(5)

        val beginnerSchedule = listOf(
            AndroidQuizMode.MULTIPLE_CHOICE,
            AndroidQuizMode.TRUE_FALSE,
            AndroidQuizMode.LISTEN_CHOOSE,
            AndroidQuizMode.COMPLETE_MISSING,
            AndroidQuizMode.ARRANGE_WORDS
        )
        val schedules = listOf(
            listOf(AndroidQuizMode.MULTIPLE_CHOICE, AndroidQuizMode.TRUE_FALSE, AndroidQuizMode.ARRANGE_WORDS, AndroidQuizMode.LISTEN_CHOOSE, AndroidQuizMode.COMPLETE_MISSING),
            listOf(AndroidQuizMode.LISTEN_CHOOSE, AndroidQuizMode.COMPLETE_MISSING, AndroidQuizMode.TRUE_FALSE, AndroidQuizMode.MULTIPLE_CHOICE, AndroidQuizMode.ARRANGE_WORDS),
            listOf(AndroidQuizMode.TRUE_FALSE, AndroidQuizMode.ARRANGE_WORDS, AndroidQuizMode.MULTIPLE_CHOICE, AndroidQuizMode.COMPLETE_MISSING, AndroidQuizMode.LISTEN_CHOOSE),
            listOf(AndroidQuizMode.COMPLETE_MISSING, AndroidQuizMode.LISTEN_CHOOSE, AndroidQuizMode.ARRANGE_WORDS, AndroidQuizMode.TRUE_FALSE, AndroidQuizMode.MULTIPLE_CHOICE)
        )

        var picked = if (level <= 1 && completedCount < 8) {
            beginnerSchedule[pos]
        } else {
            schedules[cycleBlock % schedules.size][pos]
        }

        if (previousMode != null && picked == previousMode) {
            val all = AndroidQuizMode.entries
            picked = all[(all.indexOf(picked) + 1) % all.size]
        }
        return picked
    }

    fun buildQuiz(
        mode: AndroidQuizMode,
        target: SentenceEntity,
        allSentences: List<SentenceEntity>,
        translations: Map<Int, String>,
        lang: String
    ): GeneratedQuiz {
        val targetTrans = translations[target.id] ?: if (lang == "en") target.english else target.arabicReference
        val distractors = pickDistractors(target, allSentences, 3)

        return when (mode) {
            AndroidQuizMode.MULTIPLE_CHOICE -> {
                val opts = (listOf(
                    QuizOption("c", targetTrans, true)
                ) + distractors.mapIndexed { i, d ->
                    QuizOption("d$i", translations[d.id] ?: d.english, false)
                }).shuffled(kotlin.random.Random(target.id + 13))
                GeneratedQuiz(
                    mode = mode,
                    promptPrimary = target.english,
                    promptSecondary = "",
                    expectedAnswer = targetTrans,
                    options = opts
                )
            }

            AndroidQuizMode.TRUE_FALSE -> {
                val ui = getUiStrings(lang)
                val isTrue = target.id % 2 == 1
                val fakeTrans = distractors.firstOrNull()?.let { translations[it.id] ?: it.english } ?: targetTrans
                val shown = if (isTrue) targetTrans else fakeTrans
                GeneratedQuiz(
                    mode = mode,
                    promptPrimary = target.english,
                    promptSecondary = "= $shown",
                    expectedAnswer = if (shown == targetTrans) ui.trueLabel else ui.falseLabel,
                    isTrueStatement = (shown == targetTrans),
                    options = listOf(
                        QuizOption("t", ui.trueLabel, shown == targetTrans),
                        QuizOption("f", ui.falseLabel, shown != targetTrans)
                    )
                )
            }

            AndroidQuizMode.LISTEN_CHOOSE -> {
                val opts = (listOf(
                    QuizOption("c", target.english, true)
                ) + distractors.mapIndexed { i, d ->
                    QuizOption("d$i", d.english, false)
                }).shuffled(kotlin.random.Random(target.id + 29))
                GeneratedQuiz(
                    mode = mode,
                    promptPrimary = "",
                    promptSecondary = "",
                    expectedAnswer = target.english,
                    options = opts
                )
            }

            AndroidQuizMode.ARRANGE_WORDS -> {
                val words = target.english.split(Regex("\\s+")).filter { it.isNotBlank() }
                var shuffled = words.shuffled(kotlin.random.Random(target.id + 41))
                if (shuffled.size > 1 && shuffled == words) {
                    shuffled = shuffled.drop(1) + shuffled.first()
                }
                GeneratedQuiz(
                    mode = mode,
                    promptPrimary = targetTrans,
                    promptSecondary = "",
                    expectedAnswer = target.english,
                    shuffledWords = shuffled
                )
            }

            AndroidQuizMode.COMPLETE_MISSING -> {
                val tokens = target.english.split(Regex("\\s+")).filter { it.isNotBlank() }
                val candidates = tokens.mapIndexedNotNull { idx, tok ->
                    val clean = tok.replace(Regex("^[^A-Za-z0-9']+|[^A-Za-z0-9']+$"), "")
                    if (clean.length >= 2) Triple(idx, tok, clean) else null
                }
                val chosen = if (candidates.isNotEmpty()) {
                    candidates[(target.id * 3) % candidates.size]
                } else {
                    Triple(0, tokens.firstOrNull() ?: "hello", tokens.firstOrNull() ?: "hello")
                }

                val blanked = tokens.mapIndexed { idx, tok ->
                    if (idx == chosen.first) tok.replace(chosen.third, "_____") else tok
                }.joinToString(" ")

                val used = hashSetOf(chosen.third.lowercase())
                val wrongWords = mutableListOf<String>()
                for (d in pickDistractors(target, allSentences, 6)) {
                    for (w in d.english.split(Regex("\\s+"))) {
                        val cw = w.replace(Regex("^[^A-Za-z0-9']+|[^A-Za-z0-9']+$"), "")
                        if (cw.length >= 2 && used.add(cw.lowercase())) {
                            wrongWords.add(cw)
                            if (wrongWords.size == 3) break
                        }
                    }
                    if (wrongWords.size == 3) break
                }
                for (fw in listOf("today", "please", "always", "together")) {
                    if (wrongWords.size >= 3) break
                    if (used.add(fw)) wrongWords.add(fw)
                }

                val opts = (listOf(QuizOption("mw0", chosen.third, true)) +
                    wrongWords.mapIndexed { i, w -> QuizOption("mw${i + 1}", w, false) })
                    .shuffled(kotlin.random.Random(target.id + 67))

                GeneratedQuiz(
                    mode = mode,
                    promptPrimary = blanked,
                    promptSecondary = targetTrans,
                    expectedAnswer = chosen.third,
                    options = opts
                )
            }
        }
    }

    private fun pickDistractors(
        target: SentenceEntity,
        all: List<SentenceEntity>,
        count: Int
    ): List<SentenceEntity> {
        val pool = all.filter { it.id != target.id && it.volume == target.volume && it.english != target.english }
            .ifEmpty { all.filter { it.id != target.id } }
        if (pool.isEmpty()) return emptyList()
        val picks = mutableListOf<SentenceEntity>()
        val offset = abs(target.id * 17) % pool.size
        for (i in pool.indices) {
            if (picks.size >= count) break
            val cand = pool[(offset + i * 7) % pool.size]
            if (picks.none { it.id == cand.id }) picks.add(cand)
        }
        return picks
    }

    fun getUiStrings(lang: String): LocalizedUiStrings {
        return when (lang) {
            "ar" -> LocalizedUiStrings(
                home = "الرئيسية", curriculum = "المنهج", lesson = "الدرس", practice = "التدريب", settings = "الإعدادات",
                listen = "استمع", slow = "بطيء", quiz = "اختبار", backToLesson = "للدرس", next = "التالي",
                checkAnswer = "تحقّق", clear = "مسح", trueLabel = "صحيح", falseLabel = "خطأ",
                autoAdvance = "انتقال تلقائي...", correctPrefix = "الصحيح:", startupSounds = "أصوات البداية",
                splashSubtitle = "مستقبلك في 5000 جملة إنجليزية",
                of5000Format = { id -> "$id من 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "اختر الإجابة",
                    AndroidQuizMode.TRUE_FALSE to "صح أم خطأ",
                    AndroidQuizMode.ARRANGE_WORDS to "رتّب الكلمات",
                    AndroidQuizMode.LISTEN_CHOOSE to "استمع واختر",
                    AndroidQuizMode.COMPLETE_MISSING to "أكمل الكلمة الناقصة"
                )
            )
            "es" -> LocalizedUiStrings(
                home = "Inicio", curriculum = "Plan", lesson = "Lección", practice = "Práctica", settings = "Ajustes",
                listen = "Escuchar", slow = "Lento", quiz = "Quiz", backToLesson = "Volver", next = "Siguiente",
                checkAnswer = "Comprobar", clear = "Borrar", trueLabel = "Verdadero", falseLabel = "Falso",
                autoAdvance = "Avanzando...", correctPrefix = "Correcto:", startupSounds = "Sonido de inicio",
                splashSubtitle = "Tu futuro en 5,000 frases en inglés",
                of5000Format = { id -> "$id de 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "Opción múltiple",
                    AndroidQuizMode.TRUE_FALSE to "Verdadero / Falso",
                    AndroidQuizMode.ARRANGE_WORDS to "Ordenar palabras",
                    AndroidQuizMode.LISTEN_CHOOSE to "Escucha y elige",
                    AndroidQuizMode.COMPLETE_MISSING to "Completa la palabra"
                )
            )
            "fr" -> LocalizedUiStrings(
                home = "Accueil", curriculum = "Cours", lesson = "Leçon", practice = "Pratique", settings = "Réglages",
                listen = "Écouter", slow = "Lent", quiz = "Quiz", backToLesson = "Leçon", next = "Suivant",
                checkAnswer = "Vérifier", clear = "Effacer", trueLabel = "Vrai", falseLabel = "Faux",
                autoAdvance = "Passage suivant...", correctPrefix = "Correct :", startupSounds = "Son de démarrage",
                splashSubtitle = "Votre avenir en 5 000 phrases",
                of5000Format = { id -> "$id sur 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "Choix multiple",
                    AndroidQuizMode.TRUE_FALSE to "Vrai / Faux",
                    AndroidQuizMode.ARRANGE_WORDS to "Ordonner les mots",
                    AndroidQuizMode.LISTEN_CHOOSE to "Écouter et choisir",
                    AndroidQuizMode.COMPLETE_MISSING to "Compléter le mot"
                )
            )
            "de" -> LocalizedUiStrings(
                home = "Start", curriculum = "Lehrplan", lesson = "Lektion", practice = "Training", settings = "Optionen",
                listen = "Anhören", slow = "Langsam", quiz = "Quiz", backToLesson = "Zurück", next = "Weiter",
                checkAnswer = "Prüfen", clear = "Leeren", trueLabel = "Wahr", falseLabel = "Falsch",
                autoAdvance = "Nächster Satz...", correctPrefix = "Richtig:", startupSounds = "Start-Sound",
                splashSubtitle = "Deine Zukunft in 5.000 Sätzen",
                of5000Format = { id -> "$id von 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "Auswahl",
                    AndroidQuizMode.TRUE_FALSE to "Wahr / Falsch",
                    AndroidQuizMode.ARRANGE_WORDS to "Wörter ordnen",
                    AndroidQuizMode.LISTEN_CHOOSE to "Hören & Wählen",
                    AndroidQuizMode.COMPLETE_MISSING to "Fehlendes Wort"
                )
            )
            "pt" -> LocalizedUiStrings(
                home = "Início", curriculum = "Curso", lesson = "Lição", practice = "Prática", settings = "Ajustes",
                listen = "Ouvir", slow = "Lento", quiz = "Quiz", backToLesson = "Lição", next = "Próxima",
                checkAnswer = "Verificar", clear = "Limpar", trueLabel = "Verdadeiro", falseLabel = "Falso",
                autoAdvance = "Avançando...", correctPrefix = "Correto:", startupSounds = "Som inicial",
                splashSubtitle = "Seu futuro em 5.000 frases",
                of5000Format = { id -> "$id de 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "Múltipla escolha",
                    AndroidQuizMode.TRUE_FALSE to "Verdadeiro / Falso",
                    AndroidQuizMode.ARRANGE_WORDS to "Ordenar palavras",
                    AndroidQuizMode.LISTEN_CHOOSE to "Ouça e escolha",
                    AndroidQuizMode.COMPLETE_MISSING to "Complete a palavra"
                )
            )
            "ru" -> LocalizedUiStrings(
                home = "Главная", curriculum = "Курс", lesson = "Урок", practice = "Тренинг", settings = "Настройки",
                listen = "Слушать", slow = "Медленно", quiz = "Тест", backToLesson = "Урок", next = "Далее",
                checkAnswer = "Проверить", clear = "Сброс", trueLabel = "Верно", falseLabel = "Неверно",
                autoAdvance = "Переход...", correctPrefix = "Верно:", startupSounds = "Звук запуска",
                splashSubtitle = "Ваше будущее в 5000 фразах",
                of5000Format = { id -> "$id из 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "Выбор ответа",
                    AndroidQuizMode.TRUE_FALSE to "Верно / Неверно",
                    AndroidQuizMode.ARRANGE_WORDS to "Собрать слова",
                    AndroidQuizMode.LISTEN_CHOOSE to "Слушай и выбери",
                    AndroidQuizMode.COMPLETE_MISSING to "Вставить слово"
                )
            )
            "zh" -> LocalizedUiStrings(
                home = "首页", curriculum = "课程", lesson = "学习", practice = "练习", settings = "设置",
                listen = "收听", slow = "慢速", quiz = "测验", backToLesson = "返回", next = "下一句",
                checkAnswer = "检查答案", clear = "清空", trueLabel = "正确", falseLabel = "错误",
                autoAdvance = "自动进入下一句...", correctPrefix = "正确:", startupSounds = "启动音效",
                splashSubtitle = "5000句日常英语开启你的未来",
                of5000Format = { id -> "$id / 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "单项选择",
                    AndroidQuizMode.TRUE_FALSE to "判断对错",
                    AndroidQuizMode.ARRANGE_WORDS to "连词成句",
                    AndroidQuizMode.LISTEN_CHOOSE to "听音选句",
                    AndroidQuizMode.COMPLETE_MISSING to "补全缺失单词"
                )
            )
            "ja" -> LocalizedUiStrings(
                home = "ホーム", curriculum = "学習地図", lesson = "レッスン", practice = "練習", settings = "設定",
                listen = "聞く", slow = "ゆっくり", quiz = "クイズ", backToLesson = "戻る", next = "次へ",
                checkAnswer = "答え合わせ", clear = "クリア", trueLabel = "正しい", falseLabel = "誤り",
                autoAdvance = "次の文へ...", correctPrefix = "正解:", startupSounds = "起動サウンド",
                splashSubtitle = "5000の英語フレーズで未来へ",
                of5000Format = { id -> "$id / 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "4択問題",
                    AndroidQuizMode.TRUE_FALSE to "○×クイズ",
                    AndroidQuizMode.ARRANGE_WORDS to "語順並べ替え",
                    AndroidQuizMode.LISTEN_CHOOSE to "聞いて選ぶ",
                    AndroidQuizMode.COMPLETE_MISSING to "空欄に合う単語"
                )
            )
            "hi" -> LocalizedUiStrings(
                home = "होम", curriculum = "पाठ्यक्रम", lesson = "पाठ", practice = "अभ्यास", settings = "सेटिंग्स",
                listen = "सुनें", slow = "धीमे", quiz = "क्विज़", backToLesson = "पाठ", next = "अगला",
                checkAnswer = "जांचें", clear = "साफ़", trueLabel = "सही", falseLabel = "गलत",
                autoAdvance = "अगले वाक्य पर...", correctPrefix = "सही:", startupSounds = "स्टार्टअप ध्वनि",
                splashSubtitle = "5000 अंग्रेज़ी वाक्यों में आपका भविष्य",
                of5000Format = { id -> "$id / 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "बहुविकल्पीय",
                    AndroidQuizMode.TRUE_FALSE to "सही / गलत",
                    AndroidQuizMode.ARRANGE_WORDS to "शब्द क्रम",
                    AndroidQuizMode.LISTEN_CHOOSE to "सुनें और चुनें",
                    AndroidQuizMode.COMPLETE_MISSING to "छूटा शब्द भरें"
                )
            )
            else -> LocalizedUiStrings(
                home = "Home", curriculum = "Curriculum", lesson = "Lesson", practice = "Practice", settings = "Settings",
                listen = "Listen", slow = "Slow", quiz = "Quiz", backToLesson = "Lesson", next = "Next",
                checkAnswer = "Check Answer", clear = "Clear", trueLabel = "True", falseLabel = "False",
                autoAdvance = "Auto-advancing...", correctPrefix = "Correct:", startupSounds = "Startup Sound",
                splashSubtitle = "Your Future in 5000 English Sentences",
                of5000Format = { id -> "$id of 5000" },
                modeLabels = mapOf(
                    AndroidQuizMode.MULTIPLE_CHOICE to "Multiple Choice",
                    AndroidQuizMode.TRUE_FALSE to "True / False",
                    AndroidQuizMode.ARRANGE_WORDS to "Arrange the Words",
                    AndroidQuizMode.LISTEN_CHOOSE to "Listen & Choose",
                    AndroidQuizMode.COMPLETE_MISSING to "Complete the Missing Word"
                )
            )
        }
    }
}
