package com.example.data.prayer

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class PrayerTimesResult(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriDate: String,
    val gregorianDate: String
)

object PrayerTimesRepository {

    const val KAABA_LAT = 21.4225
    const val KAABA_LON = 39.8262

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    fun todayKey(): String = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())

    suspend fun fetchTimingsJson(lat: Double, lon: Double, dateKey: String = todayKey()): String? =
        withContext(Dispatchers.IO) {
            val url = "https://api.aladhan.com/v1/timings/$dateKey?latitude=$lat&longitude=$lon&method=1"
            try {
                val request = Request.Builder().url(url).get().build()
                client.newCall(request).execute().use { resp ->
                    if (!resp.isSuccessful) return@withContext null
                    resp.body?.string()
                }
            } catch (_: Exception) {
                null
            }
        }

    fun parseTimingsJson(rawJson: String): PrayerTimesResult? {
        return try {
            val root = JSONObject(rawJson)
            val data = root.optJSONObject("data") ?: return null
            val timings = data.optJSONObject("timings") ?: return null
            val dateObj = data.optJSONObject("date")
            val hijri = dateObj?.optJSONObject("hijri")
            val hijriStr = if (hijri != null) {
                val day = hijri.optString("day")
                val month = hijri.optJSONObject("month")?.optString("en").orEmpty()
                val year = hijri.optString("year")
                "$day $month $year হিজরী"
            } else {
                ""
            }
            val gregStr = dateObj?.optString("readable").orEmpty()

            fun clean(key: String): String = timings.optString(key, "--:--").substringBefore(" ")

            PrayerTimesResult(
                fajr = clean("Fajr"),
                sunrise = clean("Sunrise"),
                dhuhr = clean("Dhuhr"),
                asr = clean("Asr"),
                maghrib = clean("Maghrib"),
                isha = clean("Isha"),
                hijriDate = hijriStr,
                gregorianDate = gregStr
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Initial great-circle bearing in degrees clockwise from True North (0..360) toward the Kaaba.
     */
    fun calculateQiblaBearing(latDeg: Double, lonDeg: Double): Float {
        val phi1 = Math.toRadians(latDeg)
        val phi2 = Math.toRadians(KAABA_LAT)
        val deltaLambda = Math.toRadians(KAABA_LON - lonDeg)

        val y = sin(deltaLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(deltaLambda)
        val bearing = Math.toDegrees(atan2(y, x))
        return (((bearing + 360.0) % 360.0)).toFloat()
    }

    /**
     * Haversine great-circle distance in kilometers to the Kaaba.
     */
    fun calculateDistanceToKaabaKm(latDeg: Double, lonDeg: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latDeg)
        val dLon = Math.toRadians(KAABA_LON - lonDeg)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(latDeg)) * cos(Math.toRadians(KAABA_LAT)) * sin(dLon / 2).pow(2)
        val c = 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
        return (r * c).roundToInt()
    }
}
