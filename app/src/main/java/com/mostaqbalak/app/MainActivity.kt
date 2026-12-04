package com.mostaqbalak.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mostaqbalak.app.data.SentenceEntity
import com.mostaqbalak.app.data.VolumeMeta

// ─────────────────────────────────────────────────────────────────────────
// Bottom Navigation Bar
// ─────────────────────────────────────────────────────────────────────────

@Composable
fun BottomNavBar(
    activeTab: AndroidNavTab,
    ui: UiStrings,
    onTabSelected: (AndroidNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = listOf(
        Triple(AndroidNavTab.SETTINGS, "⚙️", ui.tabSettings),
        Triple(AndroidNavTab.PRACTICE, "✨", ui.tabPractice),
        Triple(AndroidNavTab.COURSE,  "🎓", ui.tabCourse),
        Triple(AndroidNavTab.LESSON,  "📖", ui.tabLesson),
        Triple(AndroidNavTab.HOME,    "🏠", ui.tabHome),
    )

    Surface(
        color = Color(0xFF1A1A2E),
        tonalElevation = 8.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { (tab, icon, label) ->
                val isActive = tab == activeTab
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isActive) Color(0xFF6C63FF).copy(alpha = 0.25f)
                                else Color.Transparent
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icon, fontSize = 20.sp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        color = if (isActive) Color(0xFF6C63FF) else Color(0xFF8888AA),
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────
// Curriculum Screen — عرض المنهاج كاملاً
// ─────────────────────────────────────────────────────────────────────────

@Composable
fun CurriculumScreen(
    volumes: Map<Int, VolumeMeta>,
    sentences: List<SentenceEntity>,
    translations: Map<Int, String>,
    nativeLang: String,
    currentSentenceId: Int,
    ui: UiStrings,
    onSelectSentence: (Int) -> Unit
) {
    // تجميع الجمل حسب المجلد
    val grouped = remember(sentences) {
        sentences.groupBy { it.volume }.toSortedMap()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .padding(16.dp)
    ) {
        // العنوان
        Text(
            text = ui.curriculumTitle,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "${sentences.size} ${ui.sentencesCountLabel}",
            fontSize = 13.sp,
            color = Color(0xFF8888AA),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            grouped.forEach { (volId, volSentences) ->
                val meta = volumes[volId]
                val volTitle = meta?.titles?.get(nativeLang) ?: "${ui.volumeLabel} $volId"

                item {
                    // عنوان المجلد
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF6C63FF).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = volId.toString(),
                                color = Color(0xFF6C63FF),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(
                                text = volTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "${volSentences.size} ${ui.sentencesCountLabel}",
                                fontSize = 12.sp,
                                color = Color(0xFF666688)
                            )
                        }
                    }
                }

                items(volSentences, key = { it.id }) { sentence ->
                    val isCurrent = sentence.id == currentSentenceId
                    val nativeText = translations[sentence.id]
                        ?: if (nativeLang == "en") sentence.english else sentence.arabicReference

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSentence(sentence.id) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isCurrent) Color(0xFF6C63FF).copy(alpha = 0.15f)
                            else Color(0xFF1A1A2E)
                        ),
                        border = if (isCurrent) {
                            androidx.compose.foundation.BorderStroke(
                                1.dp, Color(0xFF6C63FF)
                            )
                        } else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // رقم الجملة
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isCurrent) Color(0xFF6C63FF)
                                        else Color(0xFF2A2A4A)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = sentence.id.toString(),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = sentence.english,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.White,
                                    maxLines = 1
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = nativeText,
                                    fontSize = 12.sp,
                                    color = Color(0xFFAAAAAA),
                                    maxLines = 1
                                )
                            }

                            if (isCurrent) {
                                Text(
                                    text = "✓",
                                    color = Color(0xFF00E676),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────
// Practice Screen — التدريب
// ─────────────────────────────────────────────────────────────────────────

@Composable
fun PracticeScreen(
    sentences: List<SentenceEntity>,
    translations: Map<Int, String>,
    nativeLang: String,
    xp: Int,
    totalCompleted: Int,
    ui: UiStrings,
    onStartQuiz: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        // أيقونة كبيرة
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(Color(0xFF6C63FF).copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text("✨", fontSize = 48.sp)
        }

        Spacer(Modifier.height(20.dp))

        Text(
            text = ui.practiceTitle,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = ui.practiceSubtitle,
            fontSize = 14.sp,
            color = Color(0xFF8888AA),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(32.dp))

        // إحصائيات سريعة
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatCard(label = ui.xpLabel, value = "$xp", color = Color(0xFFFFD700))
            StatCard(label = ui.completedLabel, value = "$totalCompleted", color = Color(0xFF00E676))
            StatCard(label = ui.sentencesCountLabel, value = "${sentences.size}", color = Color(0xFF6C63FF))
        }

        Spacer(Modifier.height(40.dp))

        // زر البدء
        Button(
            onClick = onStartQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF6C63FF)
            )
        ) {
            Text(
                text = ui.startQuizLabel,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFF8888AA)
            )
        ) {
            Text(ui.backLabel, fontSize = 15.sp)
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, color: Color) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
        modifier = Modifier.width(100.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                color = Color(0xFF8888AA),
                textAlign = TextAlign.Center
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────
// Settings Screen — الإعدادات
// ─────────────────────────────────────────────────────────────────────────

@Composable
fun SettingsScreen(
    nativeLang: String,
    startupSoundEnabled: Boolean,
    sfxEnabled: Boolean,
    ui: UiStrings,
    onSelectLanguage: (String) -> Unit,
    onToggleStartupSound: (Boolean) -> Unit,
    onToggleSfx: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .padding(16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        Text(
            text = ui.settingsTitle,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // ── قسم اللغة ────────────────────────────────────────────────
        SettingsSectionTitle(ui.languageSectionLabel)

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("ar" to ui.langArabic, "en" to ui.langEnglish).forEach { (code, label) ->
                    val isSelected = nativeLang == code
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) Color(0xFF6C63FF)
                                else Color(0xFF2A2A4A)
                            )
                            .clickable { onSelectLanguage(code) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) Color.White else Color(0xFFAAAAAA),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── قسم الصوت ────────────────────────────────────────────────
        SettingsSectionTitle(ui.soundSectionLabel)

        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SettingsToggleRow(
                    label = ui.startupSoundLabel,
                    checked = startupSoundEnabled,
                    onCheckedChange = onToggleStartupSound
                )
                HorizontalDivider(color = Color(0xFF2A2A4A))
                SettingsToggleRow(
                    label = ui.sfxLabel,
                    checked = sfxEnabled,
                    onCheckedChange = onToggleSfx
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = Color(0xFF8888AA)
            )
        ) {
            Text(ui.backLabel, fontSize = 15.sp)
        }
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF6C63FF),
        modifier = Modifier.padding(bottom = 8.dp)
    )
}

@Composable
private fun SettingsToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = 15.sp,
            color = Color.White
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Color(0xFF6C63FF),
                uncheckedTrackColor = Color(0xFF2A2A4A)
            )
        )
    }
}
