package com.example.satuhati.presentation.auth

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.satuhati.core.common.DateUtils
import com.example.satuhati.core.common.PregnancyUtils
import com.example.satuhati.ui.theme.BorderNeutral
import com.example.satuhati.ui.theme.DarkNavy
import com.example.satuhati.ui.theme.InputBackground
import com.example.satuhati.ui.theme.PrimaryBlue
import com.example.satuhati.ui.theme.PrimarySoftBlue
import com.example.satuhati.ui.theme.ScreenBackground
import com.example.satuhati.ui.theme.StatusSuccess
import com.example.satuhati.ui.theme.StatusSuccessSoft
import com.example.satuhati.ui.theme.TextDark
import com.example.satuhati.ui.theme.TextMuted
import java.util.Calendar

@Composable
fun PregnancyDateSetupScreen(
    uiState: AuthUiState,
    onSavePregnancyDate: (Long) -> Unit,
    onSkipForNow: () -> Unit,
    onLogoutClick: () -> Unit,
    onCompletedNavigate: () -> Unit
) {
    val context = LocalContext.current
    val couple = uiState.currentCouple

    var selectedDateMillis by remember(couple?.pregnancyStartDate) {
        mutableStateOf(couple?.pregnancyStartDate)
    }

    val previewInfo = remember(selectedDateMillis) {
        selectedDateMillis?.let { PregnancyUtils.calculate(it) }
    }

    LaunchedEffect(uiState.isPregnancyDateSaved) {
        if (uiState.isPregnancyDateSaved) {
            onCompletedNavigate()
        }
    }

    fun openDatePicker() {
        val cal = Calendar.getInstance().apply {
            selectedDateMillis?.let { timeInMillis = it }
        }
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                selectedDateMillis = PregnancyUtils.createDateMillis(year, month, dayOfMonth)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dialog.datePicker.maxDate = System.currentTimeMillis()
        dialog.datePicker.minDate = PregnancyUtils.getMinSelectableDateMillis()
        dialog.show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .padding(horizontal = 28.dp, vertical = 40.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(PrimarySoftBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "SATUHATI Logo",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = "SATUHATI",
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Data Kehamilan",
                        color = TextDark,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            IconButton(onClick = onLogoutClick) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = "Keluar",
                    tint = Color(0xFFEF4444)
                )
            }
        }

        // Pairing Success Banner
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(StatusSuccessSoft)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = StatusSuccess,
                modifier = Modifier.size(28.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Pasangan Berhasil Terhubung!",
                    color = TextDark,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "Anda kini terhubung dengan ${couple?.husbandName ?: "Suami"}.",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
        }

        // Title & Explanation
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Tanggal Mulai Kehamilan",
                color = TextDark,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                lineHeight = 32.sp
            )
            Text(
                text = "Masukkan Hari Pertama Haid Terakhir (HPHT) atau tanggal mulai kehamilan agar SatuHati dapat menghitung usia kandungan, trimester, dan perkiraan hari lahir secara otomatis untuk Anda dan suami.",
                color = TextMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }

        uiState.errorMessage?.let { msg ->
            Text(
                text = msg,
                color = Color(0xFFDC2626),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Date Picker Input
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Tanggal Mulai Kehamilan (HPHT)",
                color = TextDark,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(InputBackground)
                    .border(
                        width = 1.dp,
                        color = if (selectedDateMillis != null) PrimaryBlue else BorderNeutral,
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable { openDatePicker() }
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedDateMillis?.let { DateUtils.formatFullDate(it) }
                            ?: "Pilih tanggal mulai kehamilan",
                        fontSize = 14.sp,
                        fontWeight = if (selectedDateMillis != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selectedDateMillis != null) TextDark else Color(0xFF94A3B8)
                    )
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih Tanggal",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Live Preview Card when date is chosen
        previewInfo?.let { info ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkNavy),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.White.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "TRIMESTER ${info.trimester}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Minggu ke-${info.currentWeek}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF2A93C)
                        )
                    }

                    Text(
                        text = info.babySizeTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    LinearProgressIndicator(
                        progress = { info.progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = Color(0xFFF2A93C),
                        trackColor = Color.White.copy(alpha = 0.2f)
                    )

                    Text(
                        text = "Perkiraan Hari Lahir (HPL): ${DateUtils.formatDateOnly(info.dueDateMillis)} (${info.daysRemaining} Hari Lagi)",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Save Button
        Button(
            onClick = {
                selectedDateMillis?.let { onSavePregnancyDate(it) }
            },
            enabled = selectedDateMillis != null && !uiState.isUpdatingPregnancyDate,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            if (uiState.isUpdatingPregnancyDate) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp
                )
            } else {
                Text(
                    text = "Simpan & Masuk ke Beranda",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }

        // Skip Button
        OutlinedButton(
            onClick = onSkipForNow,
            enabled = !uiState.isUpdatingPregnancyDate,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, BorderNeutral),
            colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
        ) {
            Text(
                text = "Atur Nanti di Halaman Akun",
                color = TextMuted,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
        }
    }
}
