package com.mostaqbalak.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostaqbalak.app.data.AndroidQuizMode
import com.mostaqbalak.app.data.AssetCurriculumLoader
import com.mostaqbalak.app.data.GeneratedQuiz
import com.mostaqbalak.app.data.LocalizedUiStrings
import com.mostaqbalak.app.data.SentenceEntity

enum class AndroidNavTab {
    HOME,
    CURRICULUM,
    LESSON,
    PRACTICE,
    SETTINGS
}

/**
 * Full-width, zero-scroll Mostaqbalak lesson, automatic-quiz, and settings screen.
 * - Zero manual quiz-type selector bar (mode selected automatically by QuizEngine)
 * - Zero microphone / speaking tests (listen & slow playback preserved)
 * - Natural sentence numbering without leading zeros (e.g., "1 من 5000")
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LessonScreen(
    sentence: SentenceEntity,
    nativeLang: String,
    ui: LocalizedUiStrings,
    categoryLabel: String,
    totalCompleted: Int,
    xp: Int,
    orbState: OrbState,
    assistantBanner: String,
    quizOpen: Boolean,
    generatedQuiz: GeneratedQuiz,
    selectedWords: List<Int>,
    quizFeedback: Boolean?,
    quizFeedbackText: String,
    nativeTranslation: String,
    activeTab: AndroidNavTab,
    startupSoundEnabled: Boolean,
    sfxEnabled: Boolean,
    onSelectTab: (AndroidNavTab) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleStartupSound: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onPlayAudio: () -> Unit,
    onPlaySlowAudio: () -> Unit,
    onToggleQuiz: () -> Unit,
    onSelectQuizOption: (isCorrect: Boolean, label: String) -> Unit,
    onToggleWordIndex: (Int) -> Unit,
    onClearWords: () -> Unit,
    onCheckArrangedWords: () -> Unit,
    onNextSentence: () -> Unit,
    onOpenAssistant: () -> Unit
) {
    val navy = Color(0xFF101027)
    val purple = Color(0xFF7255E8)
    val skyBlue = Color(0xFF32B8FF)
    val gold = Color(0xFFFFC247)
    val green = Color(0xFF35D6A0)
    val wrongRed = Color(0xFFFB7185)

    val cardBorderColor by animateColorAsState(
        targetValue = when (quizFeedback) {
            true -> green
            false -> wrongRed
            null -> Color.White.copy(alpha = 0.16f)
        },
        label = "feedback_border"
    )

    val sentenceCounter = ui.of5000Format(sentence.id)

    Scaffold(
        containerColor = navy,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF131331),
                contentColor = Color.White,
                tonalElevation = 8.dp
            ) {
                val navItems = listOf(
                    Triple(AndroidNavTab.HOME, ui.home, Icons.Rounded.Home),
                    Triple(AndroidNavTab.CURRICULUM, ui.curriculum, Icons.Rounded.Book),
                    Triple(AndroidNavTab.LESSON, ui.lesson, Icons.Rounded.School),
                    Triple(AndroidNavTab.PRACTICE, ui.practice, Icons.Rounded.AutoAwesome),
                    Triple(AndroidNavTab.SETTINGS, ui.settings, Icons.Rounded.Settings)
                )
                navItems.forEach { (tab, label, icon) ->
                    NavigationBarItem(
                        selected = activeTab == tab,
                        onClick = { onSelectTab(tab) },
                        icon = { Icon(imageVector = icon, contentDescription = label) },
                        label = {
                            Text(
                                text = label,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = skyBlue,
                            selectedTextColor = skyBlue,
                            indicatorColor = purple.copy(alpha = 0.25f),
                            unselectedIconColor = Color.White.copy(alpha = 0.6f),
                            unselectedTextColor = Color.White.copy(alpha = 0.6f)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(navy, Color(0xFF19193E), navy)
                    )
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            val isCompactHeight = maxHeight < 580.dp
            val orbDiameter = if (isCompactHeight) 96.dp else 132.dp
            val englishFontSize = if (isCompactHeight) 19.sp else 23.sp
            val transFontSize = if (isCompactHeight) 14.sp else 17.sp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .border(1.5.dp, cardBorderColor, RoundedCornerShape(26.dp))
                    .padding(horizontal = 16.dp, vertical = if (isCompactHeight) 10.dp else 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Strip + XP + Quiz/Lesson Toggle
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = sentenceCounter,
                                    color = skyBlue,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "$xp XP",
                                    color = gold,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(gold.copy(alpha = 0.16f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = categoryLabel,
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (activeTab != AndroidNavTab.SETTINGS) {
                            Button(
                                onClick = onToggleQuiz,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (quizOpen) Color.White.copy(alpha = 0.16f) else green
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Icon(
                                    imageVector = if (quizOpen) Icons.Rounded.Close else Icons.Rounded.Quiz,
                                    contentDescription = null,
                                    tint = if (quizOpen) Color.White else navy,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = " ${if (quizOpen) ui.backToLesson else ui.quiz}",
                                    color = if (quizOpen) Color.White else navy,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (totalCompleted / 5000f).coerceIn(0.02f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(CircleShape),
                        color = green,
                        trackColor = Color.White.copy(alpha = 0.12f)
                    )
                }

                // Center Interactive Area (Zero-scroll)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (activeTab == AndroidNavTab.SETTINGS) {
                        // Built-in 10-Language & Sound Settings View
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = gold)
                                    Text(ui.startupSounds, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Switch(
                                    checked = startupSoundEnabled,
                                    onCheckedChange = onToggleStartupSound,
                                    colors = SwitchDefaults.colors(checkedTrackColor = green)
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = skyBlue)
                                    Text("SFX", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                                Switch(
                                    checked = sfxEnabled,
                                    onCheckedChange = onToggleSfx,
                                    colors = SwitchDefaults.colors(checkedTrackColor = skyBlue)
                                )
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssetCurriculumLoader.SUPPORTED_LANGUAGES.forEach { code ->
                                    val isSel = code == nativeLang
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isSel) purple else Color.White.copy(alpha = 0.08f))
                                            .border(
                                                1.dp,
                                                if (isSel) skyBlue else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectLanguage(code) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = code.uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        AnimatedContent(targetState = quizOpen, label = "lesson_quiz_swap") { isQuiz ->
                            if (!isQuiz) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 8.dp else 12.dp)
                                ) {
                                    HolographicOrb(
                                        state = orbState,
                                        size = orbDiameter,
                                        onTap = onOpenAssistant
                                    )

                                    Text(
                                        text = sentence.english,
                                        color = Color.White,
                                        fontSize = englishFontSize,
                                        fontWeight = FontWeight.ExtraBold,
                                        textAlign = TextAlign.Center,
                                        lineHeight = (englishFontSize.value + 6).sp
                                    )

                                    Text(
                                        text = nativeTranslation,
                                        color = gold,
                                        fontSize = transFontSize,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )

                                    // Listen + Slow Playback + Next Sentence (Zero Mic/Speaking Test)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Button(
                                            onClick = onPlayAudio,
                                            colors = ButtonDefaults.buttonColors(containerColor = purple),
                                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(Icons.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Text(" ${ui.listen}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }

                                        Button(
                                            onClick = onPlaySlowAudio,
                                            colors = ButtonDefaults.buttonColors(containerColor = skyBlue.copy(alpha = 0.22f)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(Icons.Rounded.Speed, contentDescription = null, tint = skyBlue, modifier = Modifier.size(18.dp))
                                            Text(" ${ui.slow}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                        }

                                        Button(
                                            onClick = onNextSentence,
                                            colors = ButtonDefaults.buttonColors(containerColor = gold.copy(alpha = 0.2f)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Text("${ui.next} ", color = gold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Icon(Icons.Rounded.FastForward, contentDescription = null, tint = gold, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            } else {
                                // Zero-scroll Automatic 5-Format Quiz View (NO manual mode selector)
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Read-only indicator of the automatically selected quiz format
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(purple.copy(alpha = 0.26f))
                                            .border(1.dp, skyBlue.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                            .padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = gold, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = ui.modeLabels[generatedQuiz.mode] ?: generatedQuiz.mode.name,
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Prompt Box
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color.White.copy(alpha = 0.05f))
                                            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(18.dp))
                                            .padding(12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            if (generatedQuiz.mode == AndroidQuizMode.LISTEN_CHOOSE) {
                                                Button(
                                                    onClick = onPlayAudio,
                                                    colors = ButtonDefaults.buttonColors(containerColor = purple),
                                                    shape = RoundedCornerShape(14.dp)
                                                ) {
                                                    Icon(Icons.Rounded.VolumeUp, contentDescription = null)
                                                    Text(" ${ui.listen}", fontWeight = FontWeight.Bold)
                                                }
                                            } else {
                                                Text(
                                                    text = generatedQuiz.promptPrimary,
                                                    color = Color.White,
                                                    fontSize = if (isCompactHeight) 16.sp else 18.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                                if (generatedQuiz.promptSecondary.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(4.dp))
                                                    Text(
                                                        text = generatedQuiz.promptSecondary,
                                                        color = gold,
                                                        fontSize = 13.sp,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Interactive Quiz Body
                                    if (generatedQuiz.mode == AndroidQuizMode.ARRANGE_WORDS) {
                                        val builtSentence = selectedWords.joinToString(" ") { idx ->
                                            generatedQuiz.shuffledWords.getOrElse(idx) { "" }
                                        }
                                        Text(
                                            text = builtSentence.ifBlank { "..." },
                                            color = skyBlue,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 15.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color.White.copy(alpha = 0.05f))
                                                .padding(vertical = 8.dp, horizontal = 10.dp)
                                        )

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            generatedQuiz.shuffledWords.forEachIndexed { idx, word ->
                                                val used = idx in selectedWords
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (used) Color.White.copy(alpha = 0.04f) else purple.copy(alpha = 0.35f))
                                                        .border(1.dp, skyBlue.copy(alpha = if (used) 0.15f else 0.5f), RoundedCornerShape(10.dp))
                                                        .clickable(enabled = !used && quizFeedback != true) { onToggleWordIndex(idx) }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = word,
                                                        color = if (used) Color.White.copy(alpha = 0.35f) else Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = onClearWords,
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.14f)),
                                                shape = RoundedCornerShape(14.dp)
                                            ) {
                                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Text(" ${ui.clear}", fontSize = 12.sp)
                                            }
                                            Button(
                                                onClick = onCheckArrangedWords,
                                                enabled = selectedWords.isNotEmpty() && quizFeedback != true,
                                                colors = ButtonDefaults.buttonColors(containerColor = green),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = navy, modifier = Modifier.size(18.dp))
                                                Text(" ${ui.checkAnswer}", color = navy, fontWeight = FontWeight.ExtraBold)
                                            }
                                        }
                                    } else {
                                        // Options for Multiple Choice / True-False / Listen & Choose / Complete Missing Word
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            generatedQuiz.options.forEach { opt ->
                                                Button(
                                                    onClick = { onSelectQuizOption(opt.isCorrect, opt.text) },
                                                    enabled = quizFeedback != true,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = Color.White.copy(alpha = 0.10f)
                                                    ),
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text(
                                                        text = opt.text,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Feedback Celebration / Retry Explanation Strip
                                    if (quizFeedback != null) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(
                                                    if (quizFeedback) green.copy(alpha = 0.22f)
                                                    else wrongRed.copy(alpha = 0.22f)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (quizFeedback) Icons.Rounded.Star else Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = if (quizFeedback) gold else wrongRed,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = quizFeedbackText,
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Assistant Ribbon + Dedicated Non-Overlapping Small Floating Orb Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = assistantBanner,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(purple.copy(alpha = 0.2f))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    )

                    HolographicOrb(
                        state = orbState,
                        size = 42.dp,
                        onTap = onOpenAssistant
                    )
                }
            }
        }
    }
}
