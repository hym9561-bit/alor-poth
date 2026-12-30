package com.example.util

import com.example.model.PrayerSchedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

object PrayerTimeCalculator {

    private fun degToRad(deg: Double) = deg * Math.PI / 180.0
    private fun radToDeg(rad: Double) = rad * 180.0 / Math.PI
    private fun fixAngle(a: Double): Double {
        var x = a - 360.0 * floor(a / 360.0)
        if (x < 0) x += 360.0
        return x
    }
    private fun fixHour(a: Double): Double {
        var x = a - 24.0 * floor(a / 24.0)
        if (x < 0) x += 24.0
        return x
    }

    /**
     * Pure solar-position prayer time calculator (Karachi/Hanafi defaults suitable for Bangladesh & South Asia).
     * Works 100% offline as instant baseline and fallback when Aladhan API is unreachable.
     */
    fun calculate(
        latitude: Double = 23.8103,
        longitude: Double = 90.4125,
        locationLabel: String = "ঢাকা, বাংলাদেশ"
    ): PrayerSchedule {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = cal.timeZone.getOffset(cal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - longitude / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(degToRad(g)) + 0.020 * sin(degToRad(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = radToDeg(atan2(cos(degToRad(e)) * sin(degToRad(l)), cos(degToRad(l)))) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sin(degToRad(e)) * sin(degToRad(l))))

        val dhuhr = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqT)
        val sunrise = dhuhr - hourAngle(latitude, decl, 0.833) / 15.0
        val sunset = dhuhr + hourAngle(latitude, decl, 0.833) / 15.0
        val fajr = dhuhr - hourAngle(latitude, decl, 18.0) / 15.0
        val isha = dhuhr + hourAngle(latitude, decl, 18.0) / 15.0
        // Hanafi Asr (shadow factor = 2)
        val asrAngle = -radToDeg(atan(1.0 / (2.0 + tan(degToRad(kotlin.math.abs(latitude - decl))))))
        val asr = dhuhr + hourAngle(latitude, decl, -asrAngle) / 15.0
        val sehriEnd = fajr - (5.0 / 60.0)

        val fStr = formatHour24(fajr)
        val sStr = formatHour24(sunrise)
        val dStr = formatHour24(dhuhr + 2.0 / 60.0) // +2 min safety
        val aStr = formatHour24(asr)
        val mStr = formatHour24(sunset + 2.0 / 60.0)
        val iStr = formatHour24(isha)
        val sehriStr = formatHour24(sehriEnd)

        val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(Date())
        val hijri = approximateHijriBn(year, month, day)
        val (nextName, nextTime) = findNextPrayer(fStr, dStr, aStr, mStr, iStr)

        return PrayerSchedule(
            locationLabel = locationLabel,
            latitude = latitude,
            longitude = longitude,
            dateText = dateFmt,
            hijriDateBn = hijri,
            fajr = fStr,
            sunrise = sStr,
            dhuhr = dStr,
            asr = aStr,
            maghrib = mStr,
            isha = iStr,
            sehriEnd = sehriStr,
            iftar = mStr,
            nextPrayerNameBn = nextName,
            nextPrayerTime = nextTime,
            sourceLabel = "হানাফি গণনা (অফলাইন)"
        )
    }

    private fun hourAngle(lat: Double, decl: Double, angle: Double): Double {
        val term = (-sin(degToRad(angle)) - sin(degToRad(lat)) * sin(degToRad(decl))) /
            (cos(degToRad(lat)) * cos(degToRad(decl)))
        val clamped = term.coerceIn(-1.0, 1.0)
        return radToDeg(acos(clamped))
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun formatHour24(hours: Double): String {
        val hFixed = fixHour(hours + 0.5 / 60.0)
        val h = floor(hFixed).toInt()
        val m = floor((hFixed - h) * 60.0).toInt().coerceIn(0, 59)
        return "%02d:%02d".format(h, m)
    }

    fun findNextPrayer(fajr: String, dhuhr: String, asr: String, maghrib: String, isha: String): Pair<String, String> {
        val cal = Calendar.getInstance()
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val list = listOf(
            "ফজর" to fajr,
            "যোহর" to dhuhr,
            "আসর" to asr,
            "মাগরিব" to maghrib,
            "এশা" to isha
        )
        for ((name, time) in list) {
            val mins = parseMinutes(time)
            if (mins > nowMin) return name to time
        }
        return "ফজর" to fajr
    }

    private fun parseMinutes(hhmm: String): Int {
        val parts = hhmm.split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
        return h * 60 + m
    }

    private fun approximateHijriBn(year: Int, month: Int, day: Int): String {
        val jd = julianDate(year, month, day).toLong()
        val l0 = jd - 1948440L + 10632L
        val n = (l0 - 1L) / 10631L
        val l1 = l0 - 10631L * n + 354L
        val j = ((10985L - l1) / 5316L) * ((50L * l1) / 17719L) + (l1 / 5670L) * ((43L * l1) / 15238L)
        val l2 = l1 - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l2) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l2 - (709L * hMonth) / 24L).toInt()
        val hYear = (30L * n + j - 30L).toInt()
        val monthsBn = listOf(
            "মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি",
            "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান",
            "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ"
        )
        return "${toBengaliDigits(hDay.toString())} ${monthsBn[hMonth - 1]} ${toBengaliDigits(hYear.toString())} হিজরি"
    }
}
