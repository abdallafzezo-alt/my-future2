package com.mostaqbalak.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.runtime.*
import com.mostaqbalak.app.assistant.AssistantEvent
import com.mostaqbalak.app.assistant.LocalRuleAssistant
import com.mostaqbalak.app.audio.SoundEffectsEngine
import com.mostaqbalak.app.data.*
import com.mostaqbalak.app.ui.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Locale

class MainActivity : ComponentActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this, this)

        setContent {
            var showSplash by remember { mutableStateOf(true) }
            var currentId by remember { mutableIntStateOf(1) }
            var totalCompleted by remember { mutableIntStateOf(0) }
            var xp by remember { mutableIntStateOf(0) }
            var nativeLang by remember { mutableStateOf("ar") }
            var startupSoundEnabled by remember { mutableStateOf(true) }
            var sfxEnabled by remember { mutableStateOf(true) }

            var orbState by remember { mutableStateOf(OrbState.IDLE) }
            var quizOpen by remember { mutableStateOf(false) }
            var previousQuizMode by remember { mutableStateOf<AndroidQuizMode?>(null) }
            var activeQuizMode by remember { mutableStateOf(AndroidQuizMode.MULTIPLE_CHOICE) }
            var activeTab by remember { mutableStateOf(AndroidNavTab.LESSON) }

            var selectedWords by remember { mutableStateOf<List<Int>>(emptyList()) }
            var quizFeedback by remember { mutableStateOf<Boolean?>(null) }
            var quizFeedbackText by remember { mutableStateOf("") }

            var sentences by remember {
                mutableStateOf(
                    listOf(
                        SentenceEntity(
                            id = 1, volume = 1,
                            categoryEn = "Greetings & Introductions",
                            english = "Hello, how are you today?",
                            arabicReference = "مرحباً، كيف حالك اليوم؟"
                        )
                    )
                )
            }
            var volumes by remember { mutableStateOf<Map<Int, VolumeMeta>>(emptyMap()) }
            var translations by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }

            // ── Load curriculum ──────────────────────────────────────────
            LaunchedEffect(Unit) {
                val (loadedVolumes, loadedSentences) = withContext(Dispatchers.IO) {
                    val v = AssetCurriculumLoader.loadVolumes(applicationContext)
                    val s = AssetCurriculumLoader.loadSentences(applicationContext, v)
                    v to s
                }
                volumes = loadedVolumes
                if (loadedSentences.isNotEmpty()) {
                    sentences = loadedSentences
                    if (currentId > loadedSentences.size) currentId = 1
                }
            }

            LaunchedEffect(nativeLang) {
                translations = withContext(Dispatchers.IO) {
                    AssetCurriculumLoader.loadTranslations(applicationContext, nativeLang)
                }
            }

            val ui = remember(nativeLang) { QuizEngine.getUiStrings(nativeLang) }
            val currentSentence = remember(currentId, sentences) {
                sentences.getOrNull(currentId - 1) ?: sentences.first()
            }
            val categoryLabel = remember(currentSentence, volumes, nativeLang) {
                volumes[currentSentence.volume]?.titles?.get(nativeLang)
                    ?: currentSentence.categoryEn
            }
            val nativeText = remember(currentSentence, translations, nativeLang) {
                translations[currentSentence.id]
                    ?: if (nativeLang == "en") currentSentence.english
                    else currentSentence.arabicReference
            }
            val generatedQuiz = remember(currentSentence, activeQuizMode, translations, nativeLang) {
                QuizEngine.buildQuiz(
                    mode = activeQuizMode, target = currentSentence,
                    allSentences = sentences, translations = translations, lang = nativeLang
                )
            }

            var assistantText by remember(nativeLang) {
                mutableStateOf(LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.WELCOME))
            }

            // ── Auto-advance after correct answer ────────────────────────
            LaunchedEffect(quizFeedback) {
                if (quizFeedback == true) {
                    delay(1500)
                    previousQuizMode = activeQuizMode
                    val nextId = (currentId % sentences.size.coerceAtLeast(1)) + 1
                    currentId = nextId
                    activeQuizMode = QuizEngine.pickAutoMode(nextId, xp, totalCompleted, previousQuizMode)
                    selectedWords = emptyList()
                    quizFeedback = null
                    quizFeedbackText = ""
                    orbState = OrbState.THINKING
                    assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.MOTIVATE)
                }
            }

            // ── Helpers ──────────────────────────────────────────────────
            fun openAutoQuiz() {
                activeQuizMode = QuizEngine.pickAutoMode(currentSentence.id, xp, totalCompleted, previousQuizMode)
                selectedWords = emptyList()
                quizFeedback = null
                quizFeedbackText = ""
                quizOpen = true
                orbState = OrbState.THINKING
                SoundEffectsEngine.playTap()
            }

            fun handleQuizEvaluation(isCorrect: Boolean) {
                if (quizFeedback != null) return   // منع الضغط المزدوج
                if (isCorrect) {
                    totalCompleted += 1
                    xp += 25
                    orbState = OrbState.CELEBRATION
                    SoundEffectsEngine.playCorrect()
                    assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.CORRECT)
                    quizFeedback = true
                    quizFeedbackText = "+25 XP · ${ui.autoAdvance}"
                } else {
                    orbState = OrbState.ERROR
                    SoundEffectsEngine.playIncorrect()
                    assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.INCORRECT)
                    quizFeedback = false
                    quizFeedbackText = "${ui.correctPrefix} ${generatedQuiz.expectedAnswer}"
                }
            }

            fun advanceSentence() {
                previousQuizMode = activeQuizMode
                val nextId = (currentId % sentences.size.coerceAtLeast(1)) + 1
                currentId = nextId
                activeQuizMode = QuizEngine.pickAutoMode(nextId, xp, totalCompleted, previousQuizMode)
                selectedWords = emptyList()
                quizFeedback = null
                quizFeedbackText = ""
                orbState = OrbState.IDLE
                assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.MOTIVATE)
            }

            // ── Root layout: content + bottom nav ───────────────────────
            androidx.compose.foundation.layout.Box(
                modifier = Modifier.fillMaxSize()
            ) {
                // Main content area
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 72.dp)   // space for nav bar
                ) {
                    when (activeTab) {

                        // ── HOME / LESSON ──────────────────────────────
                        AndroidNavTab.LESSON -> {
                            LessonScreen(
                                sentence = currentSentence,
                                nativeLang = nativeLang,
                                ui = ui,
                                categoryLabel = categoryLabel,
                                totalCompleted = totalCompleted,
                                xp = xp,
                                orbState = orbState,
                                assistantBanner = assistantText,
                                quizOpen = quizOpen,
                                generatedQuiz = generatedQuiz,
                                selectedWords = selectedWords,
                                quizFeedback = quizFeedback,
                                quizFeedbackText = quizFeedbackText,
                                nativeTranslation = nativeText,
                                activeTab = activeTab,
                                startupSoundEnabled = startupSoundEnabled,
                                sfxEnabled = sfxEnabled,
                                onSelectTab = { /* handled by root nav */ },
                                onSelectLanguage = { lang ->
                                    nativeLang = lang
                                    SoundEffectsEngine.playTap()
                                },
                                onToggleStartupSound = { enabled ->
                                    startupSoundEnabled = enabled
                                    SoundEffectsEngine.startupSoundEnabled = enabled
                                },
                                onToggleSfx = { enabled ->
                                    sfxEnabled = enabled
                                    SoundEffectsEngine.sfxEnabled = enabled
                                },
                                onPlayAudio = {
                                    orbState = OrbState.SPEAKING
                                    speakEnglish(currentSentence.english, rate = 1.0f)
                                },
                                onPlaySlowAudio = {
                                    orbState = OrbState.SPEAKING
                                    speakEnglish(currentSentence.english, rate = 0.72f)
                                },
                                onToggleQuiz = {
                                    if (quizOpen) {
                                        quizOpen = false
                                        quizFeedback = null
                                        orbState = OrbState.IDLE
                                    } else {
                                        openAutoQuiz()
                                    }
                                },
                                onSelectQuizOption = { isCorrect, _ ->
                                    handleQuizEvaluation(isCorrect)
                                },
                                onToggleWordIndex = { idx ->
                                    if (idx !in selectedWords) {
                                        selectedWords = selectedWords + idx
                                        SoundEffectsEngine.playTap()
                                    }
                                },
                                onClearWords = {
                                    selectedWords = emptyList()
                                    quizFeedback = null
                                },
                                onCheckArrangedWords = {
                                    val userSentence = selectedWords.joinToString(" ") { idx ->
                                        generatedQuiz.shuffledWords.getOrElse(idx) { "" }
                                    }.trim()
                                    val clean = { s: String ->
                                        s.lowercase().replace(Regex("[^a-z0-9\\s]"), "").trim()
                                    }
                                    handleQuizEvaluation(clean(userSentence) == clean(generatedQuiz.expectedAnswer))
                                },
                                onNextSentence = { advanceSentence() },
                                onOpenAssistant = {
                                    assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.MOTIVATE)
                                    orbState = OrbState.SPEAKING
                                    SoundEffectsEngine.playTap()
                                }
                            )
                        }

                        // ── COURSE / CURRICULUM ────────────────────────
                        AndroidNavTab.COURSE -> {
                            CurriculumScreen(
                                volumes = volumes,
                                sentences = sentences,
                                translations = translations,
                                nativeLang = nativeLang,
                                currentSentenceId = currentId,
                                ui = ui,
                                onSelectSentence = { sentenceId ->
                                    currentId = sentenceId
                                    activeTab = AndroidNavTab.LESSON
                                    quizOpen = false
                                    quizFeedback = null
                                    orbState = OrbState.IDLE
                                    SoundEffectsEngine.playTap()
                                }
                            )
                        }

                        // ── PRACTICE ───────────────────────────────────
                        AndroidNavTab.PRACTICE -> {
                            PracticeScreen(
                                sentences = sentences,
                                translations = translations,
                                nativeLang = nativeLang,
                                xp = xp,
                                totalCompleted = totalCompleted,
                                ui = ui,
                                onStartQuiz = { openAutoQuiz() },
                                onBack = { activeTab = AndroidNavTab.LESSON }
                            )
                        }

                        // ── SETTINGS ───────────────────────────────────
                        AndroidNavTab.SETTINGS -> {
                            SettingsScreen(
                                nativeLang = nativeLang,
                                startupSoundEnabled = startupSoundEnabled,
                                sfxEnabled = sfxEnabled,
                                ui = ui,
                                onSelectLanguage = { lang ->
                                    nativeLang = lang
                                    SoundEffectsEngine.playTap()
                                },
                                onToggleStartupSound = { enabled ->
                                    startupSoundEnabled = enabled
                                    SoundEffectsEngine.startupSoundEnabled = enabled
                                },
                                onToggleSfx = { enabled ->
                                    sfxEnabled = enabled
                                    SoundEffectsEngine.sfxEnabled = enabled
                                },
                                onBack = { activeTab = AndroidNavTab.LESSON }
                            )
                        }
                    }
                }

                // ── Bottom Navigation Bar ──────────────────────────────
                BottomNavBar(
                    activeTab = activeTab,
                    ui = ui,
                    onTabSelected = { tab ->
                        activeTab = tab
                        SoundEffectsEngine.playTap()
                        when (tab) {
                            AndroidNavTab.PRACTICE -> openAutoQuiz()
                            AndroidNavTab.LESSON   -> quizOpen = false
                            else -> {}   // COURSE و SETTINGS تُعرض شاشاتها تلقائياً
                        }
                    },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                )
            }

            // ── Splash ───────────────────────────────────────────────────
            AnimatedVisibility(
                visible = showSplash,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                SplashScreen(
                    localizedSubtitle = ui.splashSubtitle,
                    startupSoundEnabled = startupSoundEnabled,
                    onSplashFinished = { showSplash = false }
                )
            }
        }
    }

    // ── TTS ────────────────────────────────────────────────────────────
    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.US
            ttsReady = true
        }
    }

    private fun speakEnglish(text: String, rate: Float = 1.0f) {
        if (ttsReady) {
            tts?.setSpeechRate(rate)
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sentence_tts")
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
