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
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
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

private fun solidBrush(color: Color): Brush = Brush.linearGradient(listOf(color, color))

/** Tappable rounded button with a custom background (supports gradients). */
@Composable
private fun LessonPillButton(
    modifier: Modifier = Modifier,
    background: Brush,
    borderColor: Color = Color.Transparent,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 13.dp),
    cornerRadius: Dp = 18.dp,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Row(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.45f)
            .clip(shape)
            .background(background)
            .border(1.dp, borderColor, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(contentPadding),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/** Small rounded info chip (counter, XP, quiz format). */
@Composable
private fun LessonChip(
    text: String,
    textColor: Color,
    fill: Color,
    icon: ImageVector? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(fill)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(13.dp))
        }
        Text(
            text = text,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            maxLines = 1
        )
    }
}

/** One settings row: icon + title + switch. */
@Composable
private fun LessonSettingRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    checked: Boolean,
    trackColor: Color,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(18.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconTint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
            }
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = trackColor)
        )
    }
}

/**
 * Mostaqbalak lesson, automatic-quiz and settings screen (redesigned).
 * - Quiz button sits directly under the Listen / Slow / Next row
 * - Glowing hero orb, glass sentence card, gradient primary action
 * - Lettered quiz options with the correct answer highlighted
 * - No manual quiz-type selector, no microphone tests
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
    val navy = Color(0xFF0B0B1E)
    val navyMid = Color(0xFF17174A)
    val purple = Color(0xFF7255E8)
    val purpleLight = Color(0xFF9B7BFF)
    val skyBlue = Color(0xFF32B8FF)
    val gold = Color(0xFFFFC247)
    val green = Color(0xFF35D6A0)
    val greenDark = Color(0xFF1FB58C)
    val wrongRed = Color(0xFFFB7185)

    val cardBorderColor by animateColorAsState(
        targetValue = when (quizFeedback) {
            true -> green
            false -> wrongRed
            null -> Color.White.copy(alpha = 0.14f)
        },
        label = "feedback_border"
    )

    val sentenceCounter = ui.of5000Format(sentence.id)
    val percent = ((totalCompleted * 100) / 5000).coerceIn(0, 100)

    val glassBrush = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f))
    )

    Scaffold(
        containerColor = navy,
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0D0D24),
                contentColor = Color.White,
                tonalElevation = 0.dp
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
                            indicatorColor = purple.copy(alpha = 0.28f),
                            unselectedIconColor = Color.White.copy(alpha = 0.55f),
                            unselectedTextColor = Color.White.copy(alpha = 0.55f)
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
                .background(Brush.verticalGradient(listOf(navy, navyMid, navy)))
        ) {
            val isCompactHeight = maxHeight < 600.dp
            val orbDiameter = if (isCompactHeight) 104.dp else 148.dp
            val englishFontSize = if (isCompactHeight) 21.sp else 26.sp
            val transFontSize = if (isCompactHeight) 14.sp else 17.sp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ---------- Header: counter, XP, progress ----------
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
                                LessonChip(
                                    text = sentenceCounter,
                                    textColor = skyBlue,
                                    fill = skyBlue.copy(alpha = 0.14f)
                                )
                                LessonChip(
                                    text = "$xp XP",
                                    textColor = gold,
                                    fill = gold.copy(alpha = 0.16f),
                                    icon = Icons.Rounded.Star
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = categoryLabel,
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (quizOpen && activeTab != AndroidNavTab.SETTINGS) {
                            LessonPillButton(
                                background = solidBrush(Color.White.copy(alpha = 0.10f)),
                                borderColor = Color.White.copy(alpha = 0.18f),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                cornerRadius = 14.dp,
                                onClick = onToggleQuiz
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = " ${ui.backToLesson}",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { (totalCompleted / 5000f).coerceIn(0.02f, 1f) },
                            modifier = Modifier
                                .weight(1f)
                                .height(8.dp)
                                .clip(CircleShape),
                            color = green,
                            trackColor = Color.White.copy(alpha = 0.10f)
                        )
                        Text(
                            text = "$percent%",
                            color = green,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }
                }

                // ---------- Center area ----------
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (activeTab == AndroidNavTab.SETTINGS) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            LessonSettingRow(
                                icon = Icons.Rounded.MusicNote,
                                iconTint = gold,
                                title = ui.startupSounds,
                                checked = startupSoundEnabled,
                                trackColor = green,
                                onChange = onToggleStartupSound
                            )
                            LessonSettingRow(
                                icon = Icons.Rounded.VolumeUp,
                                iconTint = skyBlue,
                                title = "SFX",
                                checked = sfxEnabled,
                                trackColor = skyBlue,
                                onChange = onToggleSfx
                            )

                            FlowRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color.White.copy(alpha = 0.04f))
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AssetCurriculumLoader.SUPPORTED_LANGUAGES.forEach { code ->
                                    val isSel = code == nativeLang
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSel) solidBrush(purple)
                                                else solidBrush(Color.White.copy(alpha = 0.08f))
                                            )
                                            .border(
                                                1.dp,
                                                if (isSel) skyBlue else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(12.dp)
                                            )
                                            .clickable { onSelectLanguage(code) }
                                            .padding(horizontal = 16.dp, vertical = 9.dp)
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
                                // ================= LESSON VIEW =================
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 16.dp)
                                ) {
                                    // Hero orb with soft glow
                                    Box(
                                        modifier = Modifier
                                            .size(orbDiameter)
                                            .drawBehind {
                                                val glowRadius = size.minDimension * 0.95f
                                                drawCircle(
                                                    brush = Brush.radialGradient(
                                                        colors = listOf(
                                                            purple.copy(alpha = 0.50f),
                                                            skyBlue.copy(alpha = 0.12f),
                                                            Color.Transparent
                                                        ),
                                                        center = center,
                                                        radius = glowRadius
                                                    ),
                                                    radius = glowRadius,
                                                    center = center
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        HolographicOrb(
                                            state = orbState,
                                            size = orbDiameter,
                                            onTap = onOpenAssistant
                                        )
                                    }

                                    // Sentence card
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(glassBrush)
                                            .border(1.5.dp, cardBorderColor, RoundedCornerShape(24.dp))
                                            .padding(
                                                horizontal = 18.dp,
                                                vertical = if (isCompactHeight) 12.dp else 18.dp
                                            ),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = sentence.english,
                                            color = Color.White,
                                            fontSize = englishFontSize,
                                            fontWeight = FontWeight.ExtraBold,
                                            textAlign = TextAlign.Center,
                                            lineHeight = (englishFontSize.value + 7).sp
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(44.dp)
                                                .height(3.dp)
                                                .clip(CircleShape)
                                                .background(gold.copy(alpha = 0.55f))
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = nativeTranslation,
                                            color = gold,
                                            fontSize = transFontSize,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                    }

                                    // Listen (primary) + Slow + Next
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        LessonPillButton(
                                            modifier = Modifier.weight(1.5f),
                                            background = Brush.horizontalGradient(listOf(purple, purpleLight)),
                                            onClick = onPlayAudio
                                        ) {
                                            Icon(
                                                Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = " ${ui.listen}",
                                                color = Color.White,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 15.sp,
                                                maxLines = 1
                                            )
                                        }

                                        LessonPillButton(
                                            modifier = Modifier.weight(1f),
                                            background = solidBrush(skyBlue.copy(alpha = 0.16f)),
                                            borderColor = skyBlue.copy(alpha = 0.45f),
                                            onClick = onPlaySlowAudio
                                        ) {
                                            Icon(
                                                Icons.Rounded.Speed,
                                                contentDescription = null,
                                                tint = skyBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = " ${ui.slow}",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                maxLines = 1
                                            )
                                        }

                                        LessonPillButton(
                                            modifier = Modifier.weight(1f),
                                            background = solidBrush(gold.copy(alpha = 0.16f)),
                                            borderColor = gold.copy(alpha = 0.45f),
                                            onClick = onNextSentence
                                        ) {
                                            Text(
                                                text = "${ui.next} ",
                                                color = gold,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                maxLines = 1
                                            )
                                            Icon(
                                                Icons.Rounded.FastForward,
                                                contentDescription = null,
                                                tint = gold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    // Quiz button directly under the row
                                    LessonPillButton(
                                        modifier = Modifier.fillMaxWidth(),
                                        background = Brush.horizontalGradient(listOf(green, greenDark)),
                                        onClick = onToggleQuiz
                                    ) {
                                        Icon(
                                            Icons.Rounded.Quiz,
                                            contentDescription = null,
                                            tint = navy,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = " ${ui.quiz}",
                                            color = navy,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp
                                        )
                                    }
                                }
                            } else {
                                // ================= QUIZ VIEW =================
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    LessonChip(
                                        text = ui.modeLabels[generatedQuiz.mode] ?: generatedQuiz.mode.name,
                                        textColor = Color.White,
                                        fill = purple.copy(alpha = 0.32f),
                                        icon = Icons.Rounded.AutoAwesome
                                    )

                                    // Prompt card
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(glassBrush)
                                            .border(1.5.dp, cardBorderColor, RoundedCornerShape(22.dp))
                                            .padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            if (generatedQuiz.mode == AndroidQuizMode.LISTEN_CHOOSE) {
                                                LessonPillButton(
                                                    background = Brush.horizontalGradient(listOf(purple, purpleLight)),
                                                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
                                                    onClick = onPlayAudio
                                                ) {
                                                    Icon(
                                                        Icons.Rounded.VolumeUp,
                                                        contentDescription = null,
                                                        tint = Color.White
                                                    )
                                                    Text(
                                                        text = " ${ui.listen}",
                                                        color = Color.White,
                                                        fontWeight = FontWeight.ExtraBold
                                                    )
                                                }
                                            } else {
                                                Text(
                                                    text = generatedQuiz.promptPrimary,
                                                    color = Color.White,
                                                    fontSize = if (isCompactHeight) 17.sp else 20.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    textAlign = TextAlign.Center
                                                )
                                                if (generatedQuiz.promptSecondary.isNotBlank()) {
                                                    Spacer(modifier = Modifier.height(6.dp))
                                                    Text(
                                                        text = generatedQuiz.promptSecondary,
                                                        color = gold,
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (generatedQuiz.mode == AndroidQuizMode.ARRANGE_WORDS) {
                                        val builtSentence = selectedWords.joinToString(" ") { idx ->
                                            generatedQuiz.shuffledWords.getOrElse(idx) { "" }
                                        }
                                        Text(
                                            text = builtSentence.ifBlank { "..." },
                                            color = skyBlue,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(Color.White.copy(alpha = 0.05f))
                                                .border(
                                                    1.dp,
                                                    skyBlue.copy(alpha = 0.25f),
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .padding(vertical = 12.dp, horizontal = 12.dp)
                                        )

                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(
                                                8.dp,
                                                Alignment.CenterHorizontally
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            generatedQuiz.shuffledWords.forEachIndexed { idx, word ->
                                                val used = idx in selectedWords
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(
                                                            if (used) solidBrush(Color.White.copy(alpha = 0.04f))
                                                            else solidBrush(purple.copy(alpha = 0.38f))
                                                        )
                                                        .border(
                                                            1.dp,
                                                            skyBlue.copy(alpha = if (used) 0.12f else 0.5f),
                                                            RoundedCornerShape(12.dp)
                                                        )
                                                        .clickable(enabled = !used && quizFeedback != true) {
                                                            onToggleWordIndex(idx)
                                                        }
                                                        .padding(horizontal = 13.dp, vertical = 8.dp)
                                                ) {
                                                    Text(
                                                        text = word,
                                                        color = if (used) Color.White.copy(alpha = 0.3f) else Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            LessonPillButton(
                                                background = solidBrush(Color.White.copy(alpha = 0.10f)),
                                                borderColor = Color.White.copy(alpha = 0.16f),
                                                onClick = onClearWords
                                            ) {
                                                Icon(
                                                    Icons.Rounded.Refresh,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = " ${ui.clear}",
                                                    color = Color.White,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            LessonPillButton(
                                                modifier = Modifier.weight(1f),
                                                background = Brush.horizontalGradient(listOf(green, greenDark)),
                                                enabled = selectedWords.isNotEmpty() && quizFeedback != true,
                                                onClick = onCheckArrangedWords
                                            ) {
                                                Icon(
                                                    Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = navy,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                                Text(
                                                    text = " ${ui.checkAnswer}",
                                                    color = navy,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 14.sp
                                                )
                                            }
                                        }
                                    } else {
                                        // Lettered options (A, B, C ...)
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            generatedQuiz.options.forEachIndexed { index, opt ->
                                                val revealCorrect = quizFeedback == true && opt.isCorrect
                                                val letter = "ABCDEF".getOrElse(index) { '•' }.toString()
                                                LessonPillButton(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    background = solidBrush(
                                                        if (revealCorrect) green.copy(alpha = 0.22f)
                                                        else Color.White.copy(alpha = 0.07f)
                                                    ),
                                                    borderColor = if (revealCorrect) green
                                                    else Color.White.copy(alpha = 0.12f),
                                                    enabled = quizFeedback != true || revealCorrect,
                                                    contentPadding = PaddingValues(
                                                        horizontal = 12.dp,
                                                        vertical = 10.dp
                                                    ),
                                                    cornerRadius = 16.dp,
                                                    onClick = { onSelectQuizOption(opt.isCorrect, opt.text) }
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (revealCorrect) green
                                                                else purple.copy(alpha = 0.40f)
                                                            ),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = letter,
                                                            color = if (revealCorrect) navy else Color.White,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            fontSize = 12.sp
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    Text(
                                                        text = opt.text,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 14.sp,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.weight(1f)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // Feedback strip
                                    if (quizFeedback != null) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    if (quizFeedback) green.copy(alpha = 0.20f)
                                                    else wrongRed.copy(alpha = 0.20f)
                                                )
                                                .border(
                                                    1.dp,
                                                    if (quizFeedback) green.copy(alpha = 0.5f)
                                                    else wrongRed.copy(alpha = 0.5f),
                                                    RoundedCornerShape(14.dp)
                                                )
                                                .padding(horizontal = 12.dp, vertical = 9.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (quizFeedback) Icons.Rounded.Star else Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = if (quizFeedback) gold else wrongRed,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = quizFeedbackText,
                                                color = Color.White,
                                                fontSize = 13.sp,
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

                // ---------- Assistant bubble + small orb ----------
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = assistantBanner,
                        color = Color.White.copy(alpha = 0.92f),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(purple.copy(alpha = 0.30f), purple.copy(alpha = 0.14f))
                                )
                            )
                            .border(1.dp, purple.copy(alpha = 0.40f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp)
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
