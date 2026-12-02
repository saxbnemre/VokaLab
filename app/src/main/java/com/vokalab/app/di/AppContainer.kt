package com.vokalab.app.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.vokalab.app.data.remote.FrankfurterApi
import com.vokalab.app.data.remote.MusicBrainzApi
import com.vokalab.app.data.remote.MusicBrainzInterceptor
import com.vokalab.app.data.repository.AuthRepository
import com.vokalab.app.data.repository.CartRepository
import com.vokalab.app.data.repository.CurrencyRepository
import com.vokalab.app.data.repository.MusicBrainzRepository
import com.vokalab.app.data.repository.OrderRepository
import com.vokalab.app.data.repository.ProductRepository
import com.vokalab.app.data.repository.UserManagementRepository
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer {
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private val musicBrainzClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(MusicBrainzInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    private val frankfurterClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val musicBrainzApi: MusicBrainzApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://musicbrainz.org/ws/2/")
            .client(musicBrainzClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MusicBrainzApi::class.java)
    }

    private val frankfurterApi: FrankfurterApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.frankfurter.dev/")
            .client(frankfurterClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FrankfurterApi::class.java)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(firebaseAuth, firestore)
    }

    val productRepository: ProductRepository by lazy {
        ProductRepository(firestore)
    }

    val cartRepository: CartRepository by lazy {
        CartRepository(firestore)
    }

    val orderRepository: OrderRepository by lazy {
        OrderRepository(firestore)
    }

    val userManagementRepository: UserManagementRepository by lazy {
        UserManagementRepository(firestore)
    }

    val musicBrainzRepository: MusicBrainzRepository by lazy {
        MusicBrainzRepository(musicBrainzApi)
    }

    val currencyRepository: CurrencyRepository by lazy {
        CurrencyRepository(frankfurterApi)
    }
}
