package com.mostaqbalak.app

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.mostaqbalak.app.assistant.AssistantEvent
import com.mostaqbalak.app.assistant.LocalRuleAssistant
import com.mostaqbalak.app.audio.SoundEffectsEngine
import com.mostaqbalak.app.data.AndroidQuizMode
import com.mostaqbalak.app.data.AssetCurriculumLoader
import com.mostaqbalak.app.data.QuizEngine
import com.mostaqbalak.app.data.SentenceEntity
import com.mostaqbalak.app.data.VolumeMeta
import com.mostaqbalak.app.ui.AndroidNavTab
import com.mostaqbalak.app.ui.LessonScreen
import com.mostaqbalak.app.ui.OrbState
import com.mostaqbalak.app.ui.SplashScreen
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
                            id = 1,
                            volume = 1,
                            categoryEn = "Greetings & Introductions",
                            english = "Hello, how are you today?",
                            arabicReference = "مرحباً، كيف حالك اليوم؟"
                        )
                    )
                )
            }
            var volumes by remember { mutableStateOf<Map<Int, VolumeMeta>>(emptyMap()) }
            var translations by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }

            LaunchedEffect(Unit) {
                val (loadedVolumes, loadedSentences) = withContext(Dispatchers.IO) {
                    val v = AssetCurriculumLoader.loadVolumes(applicationContext)
                    val s = AssetCurriculumLoader.loadSentences(applicationContext, v)
                    v to s
                }
                volumes = loadedVolumes
                if (loadedSentences.isNotEmpty()) {
                    sentences = loadedSentences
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
                val meta = volumes[currentSentence.volume]
                meta?.titles?.get(nativeLang) ?: currentSentence.categoryEn
            }
            val nativeText = remember(currentSentence, translations, nativeLang) {
                translations[currentSentence.id]
                    ?: if (nativeLang == "en") currentSentence.english else currentSentence.arabicReference
            }

            val generatedQuiz = remember(currentSentence, activeQuizMode, translations, nativeLang) {
                QuizEngine.buildQuiz(
                    mode = activeQuizMode,
                    target = currentSentence,
                    allSentences = sentences,
                    translations = translations,
                    lang = nativeLang
                )
            }

            var assistantText by remember(nativeLang) {
                mutableStateOf(LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.WELCOME))
            }

            // Auto-advance to the next sentence after a celebratory pause on correct answer
            LaunchedEffect(quizFeedback, currentId) {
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

            fun openAutoQuiz() {
                val autoMode = QuizEngine.pickAutoMode(currentSentence.id, xp, totalCompleted, previousQuizMode)
                activeQuizMode = autoMode
                selectedWords = emptyList()
                quizFeedback = null
                quizFeedbackText = ""
                quizOpen = true
                orbState = OrbState.THINKING
                SoundEffectsEngine.playTap()
            }

            fun handleQuizEvaluation(isCorrect: Boolean) {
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
                onSelectTab = { tab ->
                    activeTab = tab
                    SoundEffectsEngine.playTap()
                    if (tab == AndroidNavTab.PRACTICE) {
                        openAutoQuiz()
                    } else if (tab == AndroidNavTab.LESSON) {
                        quizOpen = false
                    }
                },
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
                    val clean = { s: String -> s.lowercase().replace(Regex("[^a-z0-9\\s]"), "").trim() }
                    handleQuizEvaluation(clean(userSentence) == clean(generatedQuiz.expectedAnswer))
                },
                onNextSentence = {
                    previousQuizMode = activeQuizMode
                    val nextId = (currentId % sentences.size.coerceAtLeast(1)) + 1
                    currentId = nextId
                    activeQuizMode = QuizEngine.pickAutoMode(nextId, xp, totalCompleted, previousQuizMode)
                    selectedWords = emptyList()
                    quizFeedback = null
                    quizFeedbackText = ""
                    orbState = OrbState.IDLE
                    assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.MOTIVATE)
                },
                onOpenAssistant = {
                    assistantText = LocalRuleAssistant.nextMessage(nativeLang, AssistantEvent.MOTIVATE)
                    orbState = OrbState.SPEAKING
                    SoundEffectsEngine.playTap()
                }
            )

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
