package com.example.satuhati.presentation.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.satuhati.domain.model.LearningModule
import com.example.satuhati.domain.model.ModuleReadingStatus
import com.example.satuhati.domain.model.PregnancyInfo
import com.example.satuhati.domain.model.UserRole
import com.example.satuhati.ui.theme.PrimaryBlue
import com.example.satuhati.ui.theme.PrimaryDarkNavy
import com.example.satuhati.ui.theme.ScreenBackground
import com.example.satuhati.ui.theme.StatusSuccess
import com.example.satuhati.ui.theme.StatusSuccessSoft
import com.example.satuhati.ui.theme.StatusWarning
import com.example.satuhati.ui.theme.StatusWarningSoft
import com.example.satuhati.ui.theme.TextDark
import com.example.satuhati.ui.theme.TextMuted
import com.example.satuhati.ui.theme.TextSubtle
import com.example.satuhati.ui.theme.TrimesterCapsuleBg
import com.example.satuhati.ui.theme.TrimesterCapsuleText
import kotlin.math.roundToInt

@Composable
fun LearningCatalogScreen(
    uiState: LearningUiState,
    userRole: UserRole,
    pregnancyStartDate: Long? = null,
    onSelectTrimester: (Int) -> Unit,
    onSelectModule: (LearningModule) -> Unit,
    onOpenHphtDialog: () -> Unit,
    onCloseHphtDialog: () -> Unit,
    onSaveHpht: (Long) -> Unit
) {
    val effectivePregnancyInfo = remember(uiState.pregnancyInfo, pregnancyStartDate) {
        if (uiState.pregnancyInfo.hasPregnancyData) {
            uiState.pregnancyInfo
        } else if (pregnancyStartDate != null && pregnancyStartDate > 0L) {
            PregnancyInfo.calculateFromHpht(pregnancyStartDate)
        } else {
            uiState.pregnancyInfo
        }
    }
    val filteredModules = uiState.modules.filter { it.trimester == uiState.selectedTrimester }
    val trimesterLabels = listOf(
        1 to "Trimester 1",
        2 to "Trimester 2",
        3 to "Trimester 3",
        4 to "Pasca Salin"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header Curved Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                    .background(PrimaryDarkNavy)
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Milestone Capsules
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (effectivePregnancyInfo.hasPregnancyData) {
                                Box(
                                    modifier = Modifier
                                        .background(TrimesterCapsuleBg, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Pasangan ${effectivePregnancyInfo.displayTrimester}",
                                        color = TrimesterCapsuleText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(StatusWarningSoft, CircleShape)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = effectivePregnancyInfo.displayWeeks,
                                        color = StatusWarning,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .background(TrimesterCapsuleBg, CircleShape)
                                        .clickable { onOpenHphtDialog() }
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DateRange,
                                            contentDescription = "Atur HPHT",
                                            tint = TrimesterCapsuleText,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "Belum Ada Data Usia Kehamilan",
                                            color = TrimesterCapsuleText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Set/Edit HPHT Action Button
                        Box(
                            modifier = Modifier
                                .background(Color(0x33FFFFFF), CircleShape)
                                .clickable { onOpenHphtDialog() }
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (effectivePregnancyInfo.hasPregnancyData) "Ubah Usia" else "Atur Usia",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Title & Role
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Kurikulum Belajar",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp
                            )
                            Text(
                                text = "Modul singkat terpadu khusus Bunda & Suami Siaga",
                                modifier = Modifier.fillMaxWidth(0.6f),
                                color = TrimesterCapsuleText,
                                fontSize = 13.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(TrimesterCapsuleBg, CircleShape)
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (userRole == UserRole.ISTRI) "Bunda" else "Ayah",
                                color = Color.White,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Section: Learning Progress & Evaluation Overview
                item {
                    LearningProgressCard(uiState = uiState)
                }

                // Section: Next Recommended Module Card (if available)
                if (uiState.nextRecommendedModule != null) {
                    item {
                        NextRecommendationCard(
                            module = uiState.nextRecommendedModule,
                            onStart = { onSelectModule(uiState.nextRecommendedModule) }
                        )
                    }
                }

                // Section: Trimester Filter Pills
                item {
                    Column(modifier = Modifier.padding(top = 4.dp)) {
                        Text(
                            text = "Kategori Trimester & Pasca Salin",
                            color = TextDark,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )

                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(trimesterLabels) { (tNum, label) ->
                                val isSelected = uiState.selectedTrimester == tNum
                                val isPersonalizedTrimester = effectivePregnancyInfo.hasPregnancyData && effectivePregnancyInfo.currentTrimester == tNum

                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) PrimaryBlue else Color(0xFFF1F5F9),
                                            CircleShape
                                        )
                                        .clickable { onSelectTrimester(tNum) }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = label,
                                            color = if (isSelected) Color.White else TextDark,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        if (isPersonalizedTrimester) {
                                            Text(
                                                text = "⭐",
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Section: Module Card Items
                item {
                    Text(
                        text = "Daftar Materi (${filteredModules.size} Modul)",
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }

                items(filteredModules) { module ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ModuleCardItem(
                            module = module,
                            onClick = { onSelectModule(module) }
                        )
                    }
                }
            }
        }
    }

    // HPHT & Gestational Age Dialog
    if (uiState.showHphtDialog) {
        HphtSetupDialog(
            currentWeeks = effectivePregnancyInfo.gestationalAgeWeeks ?: 12,
            onDismiss = onCloseHphtDialog,
            onSave = onSaveHpht
        )
    }
}

@Composable
fun LearningProgressCard(uiState: LearningUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(Color(0xFFE7EBFE), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Book,
                            contentDescription = "Progres",
                            tint = PrimaryBlue,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(
                        text = "Aktivitas Belajar Anda",
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Text(
                    text = "${uiState.progressPercentage}% Selesai",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Progress Bar
            LinearProgressIndicator(
                progress = { uiState.progressPercentage / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = PrimaryBlue,
                trackColor = Color(0xFFF1F5F9)
            )

            // Statistics Row: Modules count & Quizzes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "Status Materi",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${uiState.completedModulesCount}/${uiState.totalModulesCount} Selesai",
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "(${uiState.readingModulesCount} proses, ${uiState.unstartedModulesCount} belum)",
                        color = TextSubtle,
                        fontSize = 11.sp
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Kuis Selesai",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "${uiState.quizzesTakenCount} Kuis",
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "dari ${uiState.totalModulesCount} modul",
                        color = TextSubtle,
                        fontSize = 11.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Skor Terakhir / Rata²",
                        color = TextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = if (uiState.latestQuizScore != null) "${uiState.latestQuizScore}%" else "-",
                        color = if (uiState.latestQuizScore != null && uiState.latestQuizScore >= 70) StatusSuccess else PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = if (uiState.averageQuizScore != null) "Rata-rata: ${uiState.averageQuizScore.roundToInt()}%" else "Belum kuis",
                        color = TextSubtle,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
fun NextRecommendationCard(
    module: LearningModule,
    onStart: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F4FF)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Rekomendasi",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Rekomendasi Modul Selanjutnya",
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Text(
                    text = module.title,
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1
                )

                Text(
                    text = "Estimasi ${module.estimatedMinutes} menit baca • Trimester ${if (module.trimester == 4) "Pasca Salin" else module.trimester}",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Button(
                onClick = onStart,
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Buka",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Mulai",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
fun ModuleCardItem(
    module: LearningModule,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header Row: Read Time + Reading Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = "Read Time",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${module.estimatedMinutes} menit baca",
                        color = PrimaryBlue,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                // Reading Status Badge
                when (module.readingStatus) {
                    ModuleReadingStatus.COMPLETED -> {
                        Box(
                            modifier = Modifier
                                .background(StatusSuccessSoft, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "✅ Selesai Dibaca",
                                color = StatusSuccess,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    ModuleReadingStatus.READING -> {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFEF3C7), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "📖 Sedang Dibaca",
                                color = Color(0xFFD97706),
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                    ModuleReadingStatus.NOT_STARTED -> {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFF1F5F9), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Belum Dibaca",
                                color = TextMuted,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            Text(
                text = module.title,
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )

            Text(
                text = module.summary,
                color = TextMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            // Bottom Row: Quiz Score / Info + Chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${module.questions.size} Pertanyaan Kuis",
                        color = TextSubtle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    if (module.latestScore != null) {
                        Box(
                            modifier = Modifier
                                .background(if (module.isQuizPassed == true) StatusSuccessSoft else Color(0xFFFEF3C7), CircleShape)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "🏆 Nilai: ${module.latestScore}%",
                                color = if (module.isQuizPassed == true) StatusSuccess else Color(0xFFD97706),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Detail",
                    tint = PrimaryBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun HphtSetupDialog(
    currentWeeks: Int,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit
) {
    var selectedWeek by remember { mutableFloatStateOf(currentWeeks.coerceIn(1, 42).toFloat()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Personalisasi Usia Kehamilan",
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Tentukan usia kehamilan pasangan saat ini agar materi pembelajaran otomatis disesuaikan dengan trimester aktual.",
                    color = TextMuted,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF8FAFF), RoundedCornerShape(12.dp))
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Usia Kehamilan: Minggu ke-${selectedWeek.roundToInt()}",
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )

                    val trimesterText = when (selectedWeek.roundToInt()) {
                        in 1..13 -> "Trimester 1 (Pembentukan Organ)"
                        in 14..27 -> "Trimester 2 (Perkembangan Janin)"
                        in 28..41 -> "Trimester 3 (Persiapan Persalinan)"
                        else -> "Pasca Salin / Postpartum"
                    }

                    Text(
                        text = trimesterText,
                        color = TextDark,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp
                    )
                }

                Slider(
                    value = selectedWeek,
                    onValueChange = { selectedWeek = it },
                    valueRange = 1f..42f,
                    steps = 40
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val weeksAgo = selectedWeek.roundToInt() - 1
                    val millisPerWeek = 7 * 24 * 60 * 60 * 1000L
                    val computedHpht = System.currentTimeMillis() - (weeksAgo * millisPerWeek)
                    onSave(computedHpht)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Simpan & Sesuaikan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextMuted)
            }
        }
    )
}
