package com.example.satuhati.core.common

import java.util.Calendar
import kotlin.math.roundToInt

data class PregnancyInfo(
    val startDateMillis: Long,
    val dueDateMillis: Long,
    val currentWeek: Int,
    val trimester: Int,
    val daysElapsed: Int,
    val daysRemaining: Int,
    val progress: Float,
    val babySizeTitle: String,
    val milestoneDescription: String
)

object PregnancyUtils {
    private const val TOTAL_PREGNANCY_DAYS = 280
    private const val MILLIS_PER_DAY = 86_400_000.0
    const val MAX_LOOKBACK_DAYS = 300

    fun normalizeToStartOfDay(timeMillis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun createDateMillis(year: Int, month: Int, dayOfMonth: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month)
            set(Calendar.DAY_OF_MONTH, dayOfMonth)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun getMinSelectableDateMillis(nowMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = normalizeToStartOfDay(nowMillis)
            add(Calendar.DAY_OF_YEAR, -MAX_LOOKBACK_DAYS)
        }
        return cal.timeInMillis
    }

    fun calculate(
        pregnancyStartDateMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): PregnancyInfo {
        val startDay = normalizeToStartOfDay(pregnancyStartDateMillis)
        val today = normalizeToStartOfDay(nowMillis)

        val daysElapsed = ((today - startDay) / MILLIS_PER_DAY)
            .roundToInt()
            .coerceAtLeast(0)

        val dueDateCal = Calendar.getInstance().apply {
            timeInMillis = startDay
            add(Calendar.DAY_OF_YEAR, TOTAL_PREGNANCY_DAYS)
        }
        val dueDateMillis = dueDateCal.timeInMillis

        val currentWeek = (daysElapsed / 7).coerceIn(1, 42)
        val trimester = when {
            currentWeek <= 12 -> 1
            currentWeek <= 27 -> 2
            else -> 3
        }
        val daysRemaining = (TOTAL_PREGNANCY_DAYS - daysElapsed).coerceAtLeast(0)
        val progress = (daysElapsed.toFloat() / TOTAL_PREGNANCY_DAYS.toFloat()).coerceIn(0f, 1f)

        val (sizeTitle, description) = milestoneForWeek(currentWeek)

        return PregnancyInfo(
            startDateMillis = startDay,
            dueDateMillis = dueDateMillis,
            currentWeek = currentWeek,
            trimester = trimester,
            daysElapsed = daysElapsed,
            daysRemaining = daysRemaining,
            progress = progress,
            babySizeTitle = sizeTitle,
            milestoneDescription = description
        )
    }

    private fun milestoneForWeek(week: Int): Pair<String, String> = when (week) {
        in 1..4 -> "Awal Perjalanan Kehamilan 🌱" to
            "Sel-sel awal si kecil mulai berkembang. Pastikan Ibu rutin mengonsumsi asam folat dan istirahat cukup."
        in 5..8 -> "Si Kecil Seukuran Buah Blueberry 🫐" to
            "Detak jantung janin mulai terbentuk! Ayah bisa membantu memastikan Ibu tetap terhidrasi dan nyaman."
        in 9..12 -> "Si Kecil Seukuran Jeruk Nipis 🍋" to
            "Organ vital dan jari-jari mungil mulai terbentuk. Jangan lupa jadwalkan pemeriksaan ANC K1 bersama."
        in 13..16 -> "Si Kecil Seukuran Buah Alpukat 🥑" to
            "Memasuki trimester kedua, energi Ibu biasanya mulai membaik dan gerakan halus janin mulai muncul."
        in 17..20 -> "Si Kecil Seukuran Buah Mangga 🥭" to
            "Pendengaran janin semakin berkembang! Ayah dan Ibu dianjurkan mulai rutin mengajak si kecil berbicara."
        in 21..24 -> "Si Kecil Seukuran Jagung Manis 🌽" to
            "Si kecil semakin aktif bergerak dan merespons suara serta sentuhan lembut dari Ayah dan Ibu."
        in 25..27 -> "Si Kecil Seukuran Kembang Kol 🥦" to
            "Paru-paru dan sistem saraf janin berkembang pesat. Jaga asupan zat besi dan kontrol ANC rutin."
        in 28..31 -> "Si Kecil Seukuran Buah Terong 🍆" to
            "Memasuki trimester ketiga! Si kecil mulai membuka mata dan pola tidurnya semakin teratur."
        in 32..35 -> "Si Kecil Seukuran Buah Nanas 🍍" to
            "Berat badan janin bertambah pesat. Mulai siapkan tas bersalin dan rencana persalinan bersama Ayah."
        in 36..38 -> "Si Kecil Seukuran Buah Melon 🍈" to
            "Posisi janin mulai turun ke panggul untuk bersiap lahir. Perhatikan tanda-tanda persalinan dan kontrol rutin."
        else -> "Si Kecil Siap Bertemu Ayah & Ibu 👶" to
            "Sudah mendekati atau memasuki waktu persalinan! Tetap tenang, jaga komunikasi, dan segera hubungi faskes bila ada kontraksi teratur."
    }
}
