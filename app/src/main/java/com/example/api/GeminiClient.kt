package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun askGemini(prompt: String, systemPrompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "🌿 Halo! Saya Rempah AI, asisten kuliner dan pakar herbal rempah Anda dari Rempah Nusantara! ✨\n\n" +
                    "⚠️ *Catatan: Chat berjalan dalam Mode Offline karena API Key Gemini belum dikonfigurasi di tab Secrets AI Studio.*\n\n" +
                    "Meskipun begitu, saya secara offline merekomendasikan rempah autentik berikut:\n" +
                    "• **Masakan Rendang Padang**: Pastikan rimpang basah seperti Kunyit Organik Yogyakarta digeprek, dipadukan Lada Hitam Lampung giling, Pala Banda Neira bakar, serta Cengkeh Maluku Premium utuh. Ini melahirkan rasa legit gurih nan karamelistik harum!\n" +
                    "• **Masalah Sakit Gigi**: Secara tradisional, letakkan 1-2 kuncup Cengkeh Premium Maluku di gigi yang ngilu; kandungan khasiat eugenol dipercaya dapat meredakan sakit gigi sementara secara alami.\n" +
                    "• **Penyimpanan**: Simpan rempah kering dalam wadah kedap udara steril terlindung dari sinar matahari langsung agar minyak atsiri berkhasiatnya bertahan hingga 1 tahun!\n\n" +
                    "Ada masakan atau keluhan tubuh yang ingin Anda tanyakan bumbunya? Tuliskan, saya akan senang sekali memandu Anda! 🌶️✨"
        }

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemPrompt)))
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Maaf, Rempah AI tidak menerima respon yang valid saat ini."
        } catch (e: java.net.UnknownHostException) {
            "Rempah AI Offline Error: Koneksi internet tidak terdeteksi. Silakan aktifkan internet Anda dan coba lagi. 📱🌿"
        } catch (e: Exception) {
            "Rempah AI Error: ${e.localizedMessage}\n\nSilakan pastikan API Key Gemini dikonfigurasi dengan benar di tab Secrets AI Studio."
        }
    }
}
