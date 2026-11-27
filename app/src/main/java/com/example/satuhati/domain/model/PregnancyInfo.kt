package com.example.satuhati.domain.model

data class PregnancyInfo(
    val hasPregnancyData: Boolean = false,
    val hphtMillis: Long? = null,
    val gestationalAgeWeeks: Int? = null,
    val gestationalAgeDays: Int? = null,
    val currentTrimester: Int? = null, // 1, 2, 3, or 4 for Postpartum
    val estimatedDueDateMillis: Long? = null
) {
    val displayWeeks: String
        get() = if (hasPregnancyData && gestationalAgeWeeks != null) "Minggu ke-$gestationalAgeWeeks" else "Belum Diatur"

    val displayTrimester: String
        get() = when (currentTrimester) {
            1 -> "Trimester 1"
            2 -> "Trimester 2"
            3 -> "Trimester 3"
            4 -> "Pasca Salin"
            else -> "Belum Ada Data"
        }

    companion object {
        private const val MILLIS_PER_DAY = 24 * 60 * 60 * 1000L
        private const val GESTATIONAL_PERIOD_DAYS = 280L // 40 weeks

        fun calculateFromHpht(hphtMillis: Long, currentMillis: Long = System.currentTimeMillis()): PregnancyInfo {
            if (hphtMillis <= 0 || hphtMillis > currentMillis) {
                return PregnancyInfo(hasPregnancyData = false)
            }

            val elapsedDays = ((currentMillis - hphtMillis) / MILLIS_PER_DAY).toInt()
            val weeks = (elapsedDays / 7) + 1 // e.g. day 0-6 is week 1
            val days = elapsedDays % 7
            val dueDateMillis = hphtMillis + (GESTATIONAL_PERIOD_DAYS * MILLIS_PER_DAY)

            val trimester = when {
                weeks in 1..13 -> 1
                weeks in 14..27 -> 2
                weeks in 28..41 -> 3
                else -> 4 // >= 42 weeks considered postpartum/pasca salin
            }

            return PregnancyInfo(
                hasPregnancyData = true,
                hphtMillis = hphtMillis,
                gestationalAgeWeeks = weeks,
                gestationalAgeDays = days,
                currentTrimester = trimester,
                estimatedDueDateMillis = dueDateMillis
            )
        }
    }
}
