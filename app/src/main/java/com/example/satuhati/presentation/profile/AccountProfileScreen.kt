package com.example.satuhati.presentation.profile

import android.app.DatePickerDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.example.satuhati.domain.model.Couple
import com.example.satuhati.domain.model.User
import com.example.satuhati.domain.model.UserRole
import com.example.satuhati.ui.theme.BorderNeutral
import com.example.satuhati.ui.theme.InputBackground
import com.example.satuhati.ui.theme.PrimaryBlue
import com.example.satuhati.ui.theme.ScreenBackground
import com.example.satuhati.ui.theme.SoftBlueTint
import com.example.satuhati.ui.theme.StatusSuccess
import com.example.satuhati.ui.theme.StatusWarning
import com.example.satuhati.ui.theme.StatusWarningSoft
import com.example.satuhati.ui.theme.TextDark
import com.example.satuhati.ui.theme.TextMuted
import java.util.Calendar

@Composable
fun AccountProfileScreen(
    user: User?,
    couple: Couple?,
    isUpdatingPregnancyDate: Boolean = false,
    errorMessage: String? = null,
    successMessage: String? = null,
    onSavePregnancyDate: (Long) -> Unit = {},
    onClearMessages: () -> Unit = {},
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isWife = user?.role == UserRole.ISTRI

    var selectedDateMillis by remember(couple?.pregnancyStartDate) {
        mutableStateOf(couple?.pregnancyStartDate)
    }

    val pregnancyInfo = remember(selectedDateMillis) {
        selectedDateMillis?.let { PregnancyUtils.calculate(it) }
    }

    val hasUnsavedDateChange = selectedDateMillis != null &&
        selectedDateMillis != couple?.pregnancyStartDate

    LaunchedEffect(successMessage) {
        if (!successMessage.isNullOrBlank()) {
            Toast.makeText(context, successMessage, Toast.LENGTH_SHORT).show()
            onClearMessages()
        }
    }

    fun openPregnancyDatePicker() {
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
        modifier = modifier
            .fillMaxSize()
            .background(ScreenBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Avatar
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(PrimaryBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = (user?.name?.take(1) ?: "U").uppercase(),
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = user?.name ?: "Pengguna SatuHati",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = TextDark
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = user?.email ?: "-",
            fontSize = 13.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(SoftBlueTint)
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isWife) "Ibu Hamil (Istri)" else "Suami Siaga",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Pasangan Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Status Pasangan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEDF7F1))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Terhubung ✓",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = StatusSuccess
                        )
                    }
                }

                Text(
                    text = "Istri: ${couple?.wifeName ?: "-"}",
                    fontSize = 13.sp,
                    color = TextDark
                )

                Text(
                    text = "Suami: ${couple?.husbandName ?: "-"}",
                    fontSize = 13.sp,
                    color = TextDark
                )

                // Pairing Code
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(10.dp))
                        .clickable {
                            val code = couple?.pairingCode ?: ""
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Kode Pairing", code))
                            Toast.makeText(context, "Kode pairing disalin!", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Kode Pairing Pasangan",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Text(
                            text = couple?.pairingCode ?: "-",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Salin Kode",
                        tint = PrimaryBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Informasi Kehamilan Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Informasi Kehamilan",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    val savedInfo = remember(couple?.pregnancyStartDate) {
                        couple?.pregnancyStartDate?.let { PregnancyUtils.calculate(it) }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (savedInfo != null) SoftBlueTint else StatusWarningSoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (savedInfo != null) "Trimester ${savedInfo.trimester}" else "Belum Diatur",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (savedInfo != null) PrimaryBlue else StatusWarning
                        )
                    }
                }

                if (isWife) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Tanggal Mulai Kehamilan (HPHT)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextDark
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(InputBackground)
                                .border(
                                    width = 1.dp,
                                    color = if (hasUnsavedDateChange) PrimaryBlue else BorderNeutral,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { openPregnancyDatePicker() }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedDateMillis?.let { DateUtils.formatDateOnly(it) }
                                    ?: "Pilih tanggal mulai kehamilan",
                                fontSize = 14.sp,
                                fontWeight = if (selectedDateMillis != null) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (selectedDateMillis != null) TextDark else Color(0xFF94A3B8)
                            )

                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Pilih Tanggal Kehamilan",
                                tint = PrimaryBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Text(
                            text = "Ketuk untuk memilih atau memperbarui tanggal mulai kehamilan.",
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                    }

                    pregnancyInfo?.let { info ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFF8FAFF))
                                .border(1.dp, Color(0xFFD9E2FF), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Usia Kehamilan: Minggu ke-${info.currentWeek} (Trimester ${info.trimester})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Perkiraan Hari Lahir (HPL): ${DateUtils.formatDateOnly(info.dueDateMillis)} (${info.daysRemaining} hari lagi)",
                                fontSize = 12.sp,
                                color = TextDark
                            )
                        }
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage,
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626),
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (hasUnsavedDateChange || couple?.pregnancyStartDate == null) {
                        Button(
                            onClick = {
                                selectedDateMillis?.let { onSavePregnancyDate(it) }
                            },
                            enabled = selectedDateMillis != null && hasUnsavedDateChange && !isUpdatingPregnancyDate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                        ) {
                            if (isUpdatingPregnancyDate) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = if (couple?.pregnancyStartDate == null) {
                                        "Simpan Tanggal Kehamilan"
                                    } else {
                                        "Perbarui Tanggal Kehamilan"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                } else {
                    val husbandViewInfo = remember(couple?.pregnancyStartDate) {
                        couple?.pregnancyStartDate?.let { PregnancyUtils.calculate(it) }
                    }
                    if (husbandViewInfo != null) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Tanggal Mulai (HPHT): ${DateUtils.formatDateOnly(husbandViewInfo.startDateMillis)}",
                                fontSize = 13.sp,
                                color = TextDark
                            )
                            Text(
                                text = "Usia Kehamilan: Minggu ke-${husbandViewInfo.currentWeek} (Trimester ${husbandViewInfo.trimester})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryBlue
                            )
                            Text(
                                text = "Perkiraan Hari Lahir (HPL): ${DateUtils.formatDateOnly(husbandViewInfo.dueDateMillis)} (${husbandViewInfo.daysRemaining} hari lagi)",
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                        }
                    } else {
                        Text(
                            text = "Tanggal mulai kehamilan belum diatur oleh istri. Minta istri untuk mengaturnya di halaman Akun.",
                            fontSize = 12.sp,
                            color = TextMuted,
                            lineHeight = 17.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // About SatuHati Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Tentang Aplikasi SatuHati",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Text(
                    text = "SatuHati adalah aplikasi pendampingan kehamilan interaktif pasangan suami-istri berbasis MVVM Clean Architecture dengan penyimpanan dan sinkronisasi cloud Firebase Firestore.",
                    fontSize = 12.sp,
                    color = TextMuted,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout Button
        Button(
            onClick = onLogoutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Logout,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Keluar dari Akun",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
