package com.example.ucp2.repositori

import android.app.Application
import android.content.Context
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.example.ucp2.apiservice.AuthInterceptor
import com.example.ucp2.apiservice.ServiceApiTernak
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit

interface ContainerApp {
    val session: SessionManager
    val repositoriAuth: RepositoriAuth
    val repositoriHewan: RepositoriHewan
}

class DefaultContainerApp(context: Context) : ContainerApp {
    // Emulator: 10.0.2.2 = localhost laptop. HP fisik: ganti dengan IP laptop.
    private val baseurl = "http://10.0.2.2:3000/api/v1/"

    override val session = SessionManager(context)

    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(session))
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .client(client)
        .addConverterFactory(
            Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType())
        )
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    override val repositoriAuth by lazy { RepositoriAuth(retrofitService, session) }
    override val repositoriHewan by lazy { RepositoriHewan(retrofitService) }
}

class AplikasiTernak : Application() {
    lateinit var container: ContainerApp

    override fun onCreate() {
        super.onCreate()
        container = DefaultContainerApp(this)
    }
}