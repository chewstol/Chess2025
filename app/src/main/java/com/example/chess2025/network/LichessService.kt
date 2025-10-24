package com.example.chess2025.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object LichessService {

    /**  Lichess Cloud Evaluation API에서 추천 수 요청 */
    suspend fun fetchBestMove(fen: String): String? = withContext(Dispatchers.IO) {
        try {
            //  FEN을 URL 인코딩 후 GET 요청
            val encodedFen = URLEncoder.encode(fen, "UTF-8")
            val url = URL("https://lichess.org/api/cloud-eval?fen=$encodedFen")

            val conn = url.openConnection() as HttpURLConnection
            conn.requestMethod = "GET"
            conn.connectTimeout = 5000
            conn.readTimeout = 5000

            val code = conn.responseCode
            if (code != 200) {
                println("⚠️ Lichess returned HTTP $code")
                return@withContext null
            }

            val response = conn.inputStream.bufferedReader().readText()
            val json = JSONObject(response)

            val pvs = json.optJSONArray("pvs") ?: return@withContext null
            if (pvs.length() == 0) return@withContext null

            val moves = pvs.getJSONObject(0)
                .getString("moves")
                .split(" ")

            return@withContext moves.firstOrNull()
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext null
        }
    }
}
