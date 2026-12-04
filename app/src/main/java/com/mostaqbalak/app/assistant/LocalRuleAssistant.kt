package com.mostaqbalak.app.assistant

import kotlin.random.Random

enum class AssistantEvent {
    WELCOME,
    CORRECT,
    INCORRECT,
    MILESTONE,
    MOTIVATE
}

/**
 * Zero-API local rule-based virtual assistant supporting all 10 native languages.
 */
object LocalRuleAssistant {
    private val lastIndex = mutableMapOf<String, Int>()

    private val library: Map<String, Map<AssistantEvent, List<String>>> = mapOf(
        "en" to mapOf(
            AssistantEvent.WELCOME to listOf(
                "Welcome to Mostaqbalak! Your journey through 5,000 everyday sentences starts here.",
                "Ready to level up your English offline? Let's master today's sentence!"
            ),
            AssistantEvent.CORRECT to listOf(
                "Awesome! Spot-on answer—keep the streak rolling.",
                "Great job! Every sentence mastered brings fluency closer."
            ),
            AssistantEvent.INCORRECT to listOf(
                "Almost there! Check the sentence cue and give it another try.",
                "Good effort! Review the meaning and try once more."
            ),
            AssistantEvent.MILESTONE to listOf(
                "Incredible milestone unlocked! Your progress is shining.",
                "Amazing dedication across the 5,000-sentence curriculum!"
            ),
            AssistantEvent.MOTIVATE to listOf(
                "Listen carefully, repeat aloud, and challenge yourself with the quiz!",
                "Consistency builds fluency. Let's conquer this sentence together."
            )
        ),
        "ar" to mapOf(
            AssistantEvent.WELCOME to listOf(
                "مرحباً بك في مستقبلك! لننطلق معاً نحو 5000 جملة إنجليزية.",
                "أهلاً بك! كل جملة تتعلمها اليوم تقربك خطوة من الطلاقة."
            ),
            AssistantEvent.CORRECT to listOf(
                "أحسنت! إجابة متألقة، استمر بهذا الحماس.",
                "رائع جداً! تقدمك يزداد مع كل جملة."
            ),
            AssistantEvent.INCORRECT to listOf(
                "لا بأس! اقرأ التوضيح وحاول مجدداً، أنت قريب من الحل.",
                "محاولة جيدة! الخطأ فرصة للتعلم، جرّب مرة أخرى."
            ),
            AssistantEvent.MILESTONE to listOf(
                "إنجاز رائع! لقد حققت خطوة مهمة في رحلتك.",
                "مبارك هذا التقدم المذهل في مسار الـ 5000 جملة!"
            ),
            AssistantEvent.MOTIVATE to listOf(
                "استمع جيداً، ردد بصوت عالٍ، ثم اختبر نفسك الآن!",
                "الاستمرارية تصنع الفرق. لنُتقن هذه الجملة معاً."
            )
        ),
        "es" to mapOf(
            AssistantEvent.WELCOME to listOf("¡Bienvenido a Mostaqbalak! Tu futuro en inglés comienza aquí."),
            AssistantEvent.CORRECT to listOf("¡Excelente trabajo! Sigue avanzando así."),
            AssistantEvent.INCORRECT to listOf("¡Casi! Revisa la explicación e inténtalo de nuevo."),
            AssistantEvent.MILESTONE to listOf("¡Gran hito alcanzado! Sigue adelante."),
            AssistantEvent.MOTIVATE to listOf("Escucha, repite en voz alta y practica ahora.")
        ),
        "fr" to mapOf(
            AssistantEvent.WELCOME to listOf("Bienvenue sur Mostaqbalak ! Votre avenir en anglais commence ici."),
            AssistantEvent.CORRECT to listOf("Bravo ! Excellente réponse, continuez ainsi."),
            AssistantEvent.INCORRECT to listOf("Pas de souci ! Lisez l'explication et réessayez."),
            AssistantEvent.MILESTONE to listOf("Superbe étape franchie ! Continuez sur cette lancée."),
            AssistantEvent.MOTIVATE to listOf("Écoutez bien, répétez à voix haute et testez-vous !")
        ),
        "de" to mapOf(
            AssistantEvent.WELCOME to listOf(
                "Willkommen bei Mostaqbalak! Deine Reise durch 5.000 englische Sätze beginnt hier.",
                "Schön, dass du da bist! Jeder Satz bringt dich näher an fließendes Englisch."
            ),
            AssistantEvent.CORRECT to listOf(
                "Hervorragend! Richtige Antwort — mach genau so weiter.",
                "Stark gemacht! Dein Fortschritt wächst mit jedem Satz."
            ),
            AssistantEvent.INCORRECT to listOf(
                "Fast! Schau dir die Erklärung kurz an und versuch es noch einmal.",
                "Guter Versuch! Fehler helfen beim Lernen — probiere es erneut."
            ),
            AssistantEvent.MILESTONE to listOf(
                "Toller Meilenstein erreicht! Weiter so.",
                "Großartige Leistung auf deinem Weg durch 5.000 Sätze!"
            ),
            AssistantEvent.MOTIVATE to listOf(
                "Hör genau hin, sprich laut nach und starte dann das Quiz!",
                "Dranbleiben zahlt sich aus. Lass uns diesen Satz gemeinsam meistern."
            )
        ),
        "pt" to mapOf(
            AssistantEvent.WELCOME to listOf("Bem-vindo ao Mostaqbalak! Seu futuro em inglês começa aqui."),
            AssistantEvent.CORRECT to listOf("Excelente! Resposta certa, continue assim!"),
            AssistantEvent.INCORRECT to listOf("Quase lá! Veja a explicação e tente novamente."),
            AssistantEvent.MILESTONE to listOf("Grande conquista! Você está evoluindo rápido."),
            AssistantEvent.MOTIVATE to listOf("Ouça com atenção, repita em voz alta e faça o teste!")
        ),
        "ru" to mapOf(
            AssistantEvent.WELCOME to listOf("Добро пожаловать в Mostaqbalak! Начнём путь к 5000 фразам."),
            AssistantEvent.CORRECT to listOf("Отлично! Верный ответ, так держать!"),
            AssistantEvent.INCORRECT to listOf("Ничего страшного! Посмотрите объяснение и попробуйте снова."),
            AssistantEvent.MILESTONE to listOf("Отличный рубеж! Продолжайте в том же духе."),
            AssistantEvent.MOTIVATE to listOf("Слушайте внимательно, повторяйте вслух и проходите тест!")
        ),
        "zh" to mapOf(
            AssistantEvent.WELCOME to listOf("欢迎来到 Mostaqbalak！你的英语未来从这里开始。"),
            AssistantEvent.CORRECT to listOf("太棒了！回答正确，继续保持！"),
            AssistantEvent.INCORRECT to listOf("没关系，看看解释再试一次！"),
            AssistantEvent.MILESTONE to listOf("里程碑达成！你的进步非常明显。"),
            AssistantEvent.MOTIVATE to listOf("仔细听发音，大声跟读，然后测试自己！")
        ),
        "ja" to mapOf(
            AssistantEvent.WELCOME to listOf("Mostaqbalakへようこそ！あなたの英語の未来はここから始まります。"),
            AssistantEvent.CORRECT to listOf("素晴らしい！正解です、この調子で続けましょう。"),
            AssistantEvent.INCORRECT to listOf("大丈夫！解説を見て、もう一度挑戦しましょう。"),
            AssistantEvent.MILESTONE to listOf("素晴らしいマイルストーン達成です！"),
            AssistantEvent.MOTIVATE to listOf("音声を聞いて声に出し、クイズに挑戦しましょう！")
        ),
        "hi" to mapOf(
            AssistantEvent.WELCOME to listOf("Mostaqbalak में आपका स्वागत है! आपका अंग्रेज़ी भविष्य यहाँ से शुरू होता है।"),
            AssistantEvent.CORRECT to listOf("शाबाश! बिल्कुल सही उत्तर।"),
            AssistantEvent.INCORRECT to listOf("कोई बात नहीं! व्याख्या देखें और फिर प्रयास करें।"),
            AssistantEvent.MILESTONE to listOf("शानदार उपलब्धि! ऐसे ही आगे बढ़ें।"),
            AssistantEvent.MOTIVATE to listOf("ध्यान से सुनें, बोलकर अभ्यास करें और क्विज़ हल करें।")
        )
    )

    fun nextMessage(lang: String, event: AssistantEvent): String {
        val pool = library[lang]?.get(event) ?: library["en"]?.get(event) ?: return ""
        val key = "$lang:${event.name}"
        val prev = lastIndex[key] ?: -1
        var next = Random.nextInt(pool.size)
        if (pool.size > 1 && next == prev) {
            next = (next + 1) % pool.size
        }
        lastIndex[key] = next
        return pool[next]
    }
}
