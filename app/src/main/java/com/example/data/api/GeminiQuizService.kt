package com.example.data.api

import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Question
import com.example.data.model.QuizCategory
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(val text: String? = null)

@JsonClass(generateAdapter = true)
data class GeminiContent(val parts: List<GeminiPart>)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(val responseMimeType: String? = null)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(val content: GeminiContent)

@JsonClass(generateAdapter = true)
data class GeminiResponse(val candidates: List<GeminiCandidate>?)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiQuizService {
    private const val TAG = "GeminiQuizService"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    /**
     * Generates 5 high-quality quiz questions dynamically using the Gemini API.
     * Backs up to standard high-quality questions if the API key is not set, or on request failure.
     */
    suspend fun generateCategoryQuestions(category: QuizCategory): List<Question> {
        val apiKey = BuildConfig.GEMINI_API_KEY
        // Check if API key is not configured or is the default template placeholder
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey.contains("placeholder", ignoreCase = true)) {
            Log.w(TAG, "Gemini API key is not set, returning fallback trivia.")
            return FallbackTrivia.getQuestionsForCategory(category.id)
        }

        val prompt = """
            تعداد ۵ سوال چهار گزینه‌ای بسیار جذاب، هیجان‌انگیز، علمی و عمومی در دسته '${category.titlePersian}' (به انگلیسی '${category.titleEnglish}') به زبان فارسی بساز. 
            سطح سوالات متنوع باشد (از متوسط تا چالش‌برانگیز). برای هر سوال حتماً یک دانستنی علمی یا تاریخی کوتاه و شگفت‌انگیز مرتبط در بخش 'fact' قرار بده تا کاربر اطلاعات جالبی کسب کند.
            
            فرمت خروجی باید حتماً و بدون هیچ استثناء یک آرایه JSON خام و معتبر مشابه الگوی زیر باشد:
            [
              {
                "questionText": "متن سوال جذاب در دسته ${category.titlePersian}؟",
                "options": ["پاسخ اول", "پاسخ دوم", "پاسخ سوم (پاسخ صحیح)", "پاسخ چهارم"],
                "correctAnswerIndex": 2,
                "category": "${category.id}",
                "difficulty": "medium",
                "fact": "یک دانستنی کوتاه، خواندنی و جذاب درباره موضوع سوال"
              }
            ]
            
            نکته مهم: خروجی باید کاملاً معتبر و قابل پارس با کتابخانه Moshi باشد. هیچ متن توضیحی، کلمه‌ای قبل یا بعد از آرایه جی‌سان ننویس و فورا جواب را شروع کن.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt))
                )
            ),
            generationConfig = GeminiGenerationConfig(responseMimeType = "application/json")
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                val cleanedJson = cleanMarkdownJson(jsonText)
                val listType = Types.newParameterizedType(List::class.java, Question::class.java)
                val adapter = moshi.adapter<List<Question>>(listType)
                adapter.fromJson(cleanedJson) ?: throw Exception("Moshi returned null questions list")
            } else {
                throw Exception("Received empty response from Gemini API")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error generating questions with Gemini, using fallback trivia: ${e.message}", e)
            FallbackTrivia.getQuestionsForCategory(category.id)
        }
    }

    private fun cleanMarkdownJson(rawJson: String): String {
        var clean = rawJson.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }
}
