package com.example.data

import com.example.model.AyahDisplay
import com.example.model.PrayerSchedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class QuranApiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchSurahAyahs(surahNumber: Int): Result<List<AyahDisplay>> = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,bn.bengali,en.transliteration"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}"))
                }
                val body = response.body?.string().orEmpty()
                val root = JSONObject(body)
                val editions = root.getJSONArray("data")
                if (editions.length() < 2) {
                    return@withContext Result.failure(IllegalStateException("Incomplete edition data"))
                }
                val arabicAyahs = editions.getJSONObject(0).getJSONArray("ayahs")
                val bnAyahs = editions.getJSONObject(1).getJSONArray("ayahs")
                val trAyahs = if (editions.length() >= 3) editions.getJSONObject(2).getJSONArray("ayahs") else null

                val list = ArrayList<AyahDisplay>(arabicAyahs.length())
                for (i in 0 until arabicAyahs.length()) {
                    val arObj = arabicAyahs.getJSONObject(i)
                    val bnObj = bnAyahs.optJSONObject(i)
                    val trObj = trAyahs?.optJSONObject(i)
                    list.add(
                        AyahDisplay(
                            numberInSurah = arObj.optInt("numberInSurah", i + 1),
                            arabic = arObj.optString("text", "").trimStart('\uFEFF'),
                            transliteration = trObj?.optString("text", "").orEmpty(),
                            translationBn = bnObj?.optString("text", "").orEmpty()
                        )
                    )
                }
                Result.success(list)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchPrayerTimings(
        latitude: Double,
        longitude: Double,
        locationLabel: String
    ): Result<PrayerSchedule> = withContext(Dispatchers.IO) {
        try {
            val url = "https://api.aladhan.com/v1/timings?latitude=$latitude&longitude=$longitude&method=1&school=1"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(IllegalStateException("HTTP ${response.code}"))
                }
                val body = response.body?.string().orEmpty()
                val data = JSONObject(body).getJSONObject("data")
                val timings = data.getJSONObject("timings")
                val dateObj = data.getJSONObject("date")
                val hijri = dateObj.getJSONObject("hijri")
                val hijriDay = hijri.optString("day", "")
                val hijriMonthAr = hijri.optJSONObject("month")?.optString("en", "").orEmpty()
                val hijriYear = hijri.optString("year", "")
                val gregorian = dateObj.optString("readable", "")

                fun cleanTime(raw: String): String = raw.substringBefore(" ").trim()

                val fajr = cleanTime(timings.optString("Fajr", "05:10"))
                val sunrise = cleanTime(timings.optString("Sunrise", "06:32"))
                val dhuhr = cleanTime(timings.optString("Dhuhr", "12:04"))
                val asr = cleanTime(timings.optString("Asr", "15:40"))
                val maghrib = cleanTime(timings.optString("Maghrib", "17:38"))
                val isha = cleanTime(timings.optString("Isha", "18:56"))
                val imsak = cleanTime(timings.optString("Imsak", fajr))

                val (nextName, nextTime) = com.example.util.PrayerTimeCalculator.findNextPrayer(
                    fajr, dhuhr, asr, maghrib, isha
                )

                Result.success(
                    PrayerSchedule(
                        locationLabel = locationLabel,
                        latitude = latitude,
                        longitude = longitude,
                        dateText = gregorian,
                        hijriDateBn = "$hijriDay $hijriMonthAr $hijriYear হিজরি",
                        fajr = fajr,
                        sunrise = sunrise,
                        dhuhr = dhuhr,
                        asr = asr,
                        maghrib = maghrib,
                        isha = isha,
                        sehriEnd = imsak,
                        iftar = maghrib,
                        nextPrayerNameBn = nextName,
                        nextPrayerTime = nextTime,
                        sourceLabel = "Aladhan API (হানাফি / করাচি)"
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
