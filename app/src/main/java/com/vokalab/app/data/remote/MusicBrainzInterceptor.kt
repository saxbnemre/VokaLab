package com.vokalab.app.data.remote

import okhttp3.Interceptor
import okhttp3.Response

class MusicBrainzInterceptor(
    private val userAgent: String = "VokaLab/1.0.0 (egeyikcioglu@gmail.com)",
    private val minIntervalMs: Long = 1_100L
) : Interceptor {

    private val lock = Any()
    private var lastRequestAtMs: Long = 0L

    override fun intercept(chain: Interceptor.Chain): Response {
        waitForRateLimitSlot()

        val request = chain.request().newBuilder()
            .header("User-Agent", userAgent)
            .header("Accept", "application/json")
            .build()

        val firstResponse = chain.proceed(request)
        if (firstResponse.code == 503) {
            firstResponse.close()
            try {
                Thread.sleep(1_200L)
            } catch (_: InterruptedException) {
                Thread.currentThread().interrupt()
            }
            waitForRateLimitSlot()
            return chain.proceed(request)
        }
        return firstResponse
    }

    private fun waitForRateLimitSlot() {
        synchronized(lock) {
            val now = System.currentTimeMillis()
            val elapsed = now - lastRequestAtMs
            if (lastRequestAtMs > 0L && elapsed < minIntervalMs) {
                val sleepDuration = minIntervalMs - elapsed
                try {
                    Thread.sleep(sleepDuration)
                } catch (_: InterruptedException) {
                    Thread.currentThread().interrupt()
                }
            }
            lastRequestAtMs = System.currentTimeMillis()
        }
    }
}
