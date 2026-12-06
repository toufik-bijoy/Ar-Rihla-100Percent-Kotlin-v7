package com.arrihla.app

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.Period
import java.time.temporal.ChronoUnit

data class EventItem(
    val id: Long,
    val name: String,
    val category: String,
    val icon: String,
    val date: String,
    val refEventId: Long? = null,
    val note: String = ""
)

data class PersonItem(
    val id: Long,
    val name: String,
    val relation: String = "",
    val pinned: Boolean = false,
    val events: List<EventItem> = emptyList()
)

data class CategoryDef(
    val key: String,
    val label: String,
    val color: Color,
    val bg: Color,
    val icon: String,
    val isCustom: Boolean = false
)

val BUILTIN_CATEGORIES = listOf(
    CategoryDef("birth", "জন্মদিন", Color(0xFFE11D48), Color(0xFFFFE4E6), "gift"),
    CategoryDef("childbirth", "সন্তান জন্ম", Color(0xFFEC4899), Color(0xFFFCE7F3), "baby"),
    CategoryDef("marriage", "বিবাহ", Color(0xFFD97706), Color(0xFFFEF3C7), "ring"),
    CategoryDef("engagement", "আকদ / বাগদান", Color(0xFFB45309), Color(0xFFFFEDD5), "heart"),
    CategoryDef("education", "শিক্ষা", Color(0xFF2563EB), Color(0xFFDBEAFE), "graduation"),
    CategoryDef("graduation", "ডিগ্রি অর্জন", Color(0xFF1D4ED8), Color(0xFFE0E7FF), "award"),
    CategoryDef("career", "চাকরি ও পেশা", Color(0xFFEA580C), Color(0xFFFFEDD5), "briefcase"),
    CategoryDef("promotion", "পদোন্নতি", Color(0xFF0D9488), Color(0xFFCCFBF1), "trending"),
    CategoryDef("business", "ব্যবসা", Color(0xFF15803D), Color(0xFFDCFCE7), "chart"),
    CategoryDef("hajj", "হজ ও ওমরাহ", Color(0xFF175C4E), Color(0xFFE5F3EA), "mosque"),
    CategoryDef("religious", "ধর্মীয়", Color(0xFF047857), Color(0xFFD1FAE5), "book"),
    CategoryDef("home", "নতুন বাড়ি", Color(0xFF7C3AED), Color(0xFFEDE9FE), "home"),
    CategoryDef("vehicle", "গাড়ি / বাহন", Color(0xFF0369A1), Color(0xFFE0F2FE), "car"),
    CategoryDef("travel", "ভ্রমণ", Color(0xFF0284C7), Color(0xFFE0F2FE), "plane"),
    CategoryDef("health", "স্বাস্থ্য", Color(0xFFDC2626), Color(0xFFFEE2E2), "heart"),
    CategoryDef("recovery", "সুস্থতা লাভ", Color(0xFF16A34A), Color(0xFFDCFCE7), "shield"),
    CategoryDef("achievement", "পুরস্কার / অর্জন", Color(0xFFCA8A04), Color(0xFFFEF9C3), "trophy"),
    CategoryDef("finance", "আর্থিক সঞ্চয়", Color(0xFF15803D), Color(0xFFDCFCE7), "wallet"),
    CategoryDef("family", "পারিবারিক", Color(0xFFDB2777), Color(0xFFFCE7F3), "family"),
    CategoryDef("friendship", "বন্ধুত্ব", Color(0xFF0891B2), Color(0xFFCFFAFE), "smile"),
    CategoryDef("festival", "উৎসব", Color(0xFFEA580C), Color(0xFFFFEDD5), "sparkle"),
    CategoryDef("memory", "বিশেষ স্মৃতি", Color(0xFF4F46E5), Color(0xFFE0E7FF), "camera"),
    CategoryDef("milestone", "মাইলফলক", Color(0xFFBE123C), Color(0xFFFFE4E6), "flag"),
    CategoryDef("other", "অন্যান্য", Color(0xFF6B7280), Color(0xFFF3F4F6), "star")
)

val BN_MONTHS = listOf(
    "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
    "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
)

fun Int.toBn(): String = this.toString().toBnDigits()
fun Long.toBn(): String = this.toString().toBnDigits()

fun String.toBnDigits(): String {
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return buildString {
        for (ch in this@toBnDigits) {
            if (ch in '0'..'9') append(map[ch - '0']) else append(ch)
        }
    }
}

fun parseIsoDate(iso: String): LocalDate {
    return try {
        val parts = iso.split("-")
        LocalDate.of(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    } catch (e: Exception) {
        LocalDate.now()
    }
}

fun formatBnDate(date: LocalDate): String {
    return "${date.dayOfMonth.toBn()} ${BN_MONTHS[date.monthValue - 1]} ${date.year.toBn()}"
}

fun formatBnDayMonth(date: LocalDate): String {
    return "${date.dayOfMonth.toBn()} ${BN_MONTHS[date.monthValue - 1]}"
}

fun formatPeriodBn(start: LocalDate, end: LocalDate): String {
    val (from, to) = if (!start.isAfter(end)) start to end else end to start
    val period = Period.between(from, to)
    val parts = mutableListOf<String>()
    if (period.years > 0) parts.add("${period.years.toBn()} বছর")
    if (period.months > 0) parts.add("${period.months.toBn()} মাস")
    if (period.days > 0) parts.add("${period.days.toBn()} দিন")
    return if (parts.isEmpty()) "আজ" else parts.joinToString(" ")
}

fun durationFromToday(dateStr: String): Triple<Boolean, String, Long> {
    val target = parseIsoDate(dateStr)
    val today = LocalDate.now()
    return if (target.isAfter(today)) {
        val days = ChronoUnit.DAYS.between(today, target)
        Triple(true, "${formatPeriodBn(today, target)} বাকি", days)
    } else {
        val days = ChronoUnit.DAYS.between(target, today)
        Triple(false, formatPeriodBn(target, today), days)
    }
}

fun nextAnniversaryDays(dateStr: String): Long {
    val base = parseIsoDate(dateStr)
    val today = LocalDate.now()
    var next = LocalDate.of(today.year, base.monthValue, base.dayOfMonth.coerceAtMost(
        LocalDate.of(today.year, base.monthValue, 1).lengthOfMonth()
    ))
    if (next.isBefore(today)) {
        val ny = today.year + 1
        next = LocalDate.of(ny, base.monthValue, base.dayOfMonth.coerceAtMost(
            LocalDate.of(ny, base.monthValue, 1).lengthOfMonth()
        ))
    }
    return ChronoUnit.DAYS.between(today, next)
}

data class RefSpanResult(
    val badgeText: String,
    val detailTitle: String,
    val detailMain: String,
    val totalDays: Long
)

fun computeReferenceSpan(person: PersonItem, ev: EventItem): RefSpanResult? {
    var refEv: EventItem? = null
    var isExplicit = false

    if (ev.refEventId != null && ev.refEventId != ev.id) {
        refEv = person.events.find { it.id == ev.refEventId }
        if (refEv != null) isExplicit = true
    }

    if (refEv == null && ev.category != "birth" && !ev.name.contains("জন্ম")) {
        val birthEv = person.events.find { it.category == "birth" || it.name.contains("জন্ম") }
        if (birthEv != null && birthEv.id != ev.id) {
            val dBirth = parseIsoDate(birthEv.date)
            val dEv = parseIsoDate(ev.date)
            if (!dEv.isBefore(dBirth)) {
                refEv = birthEv
            }
        }
    }

    if (refEv == null) return null

    val dRef = parseIsoDate(refEv.date)
    val dEv = parseIsoDate(ev.date)
    val totalDays = kotlin.math.abs(ChronoUnit.DAYS.between(dRef, dEv))
    val spanText = if (totalDays == 0L) "একই দিনে" else formatPeriodBn(dRef, dEv)

    if (!isExplicit && (refEv.category == "birth" || refEv.name.contains("জন্ম"))) {
        return RefSpanResult(
            badgeText = if (totalDays == 0L) "জন্মের দিনেই" else "$spanText বয়সে",
            detailTitle = "জন্ম থেকে সময়কাল",
            detailMain = if (totalDays == 0L) "জন্মের দিনেই" else "$spanText বয়সে",
            totalDays = totalDays
        )
    }

    val dir = if (!dEv.isBefore(dRef)) "পর" else "আগে"
    return RefSpanResult(
        badgeText = "${refEv.name}-এর $spanText $dir",
        detailTitle = "${refEv.name} থেকে ব্যবধান",
        detailMain = "$spanText $dir",
        totalDays = totalDays
    )
}

fun getInitials(name: String): String {
    val clean = name.trim()
    if (clean.isEmpty()) return "আ"
    val parts = clean.split(Regex("\s+"))
    return if (parts.size >= 2) {
        "${parts[0].take(1)}${parts[1].take(1)}"
    } else {
        clean.take(2)
    }
}

fun parseHexColor(hex: String, fallback: Color): Color {
    return try {
        val clean = hex.removePrefix("#")
        val value = clean.toLong(16)
        if (clean.length == 6) Color(0xFF000000 or value) else Color(value)
    } catch (e: Exception) {
        fallback
    }
}

fun colorToHex(color: Color): String {
    val r = (color.red * 255).toInt().coerceIn(0, 255)
    val g = (color.green * 255).toInt().coerceIn(0, 255)
    val b = (color.blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02x%02x%02x", r, g, b)
}

fun mapLegacyIcon(raw: String): String {
    return when (raw) {
        "📝", "📚" -> "book"
        "🪪", "🛂" -> "shield"
        "🎉" -> "sparkle"
        "🎓" -> "graduation"
        "🛍️" -> "wallet"
        "🏢", "🏠" -> "home"
        "📜" -> "award"
        "📱", "💻" -> "camera"
        "🔧" -> "settings"
        "🩸", "❤️" -> "heart"
        "💍" -> "ring"
        "💼" -> "briefcase"
        "✈️" -> "plane"
        "🏆" -> "trophy"
        "🎂" -> "cake"
        "🎁" -> "gift"
        "🚗" -> "car"
        else -> raw.ifBlank { "star" }
    }
}
