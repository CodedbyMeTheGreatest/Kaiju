package com.kaiju.app.remote

import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

object BackendApiClient {
    //Cambiar 10.0.2.2 -> IP PUBLICA INSTANCIA BACKEND
    private const val baseUrl = "http://54.208.178.136:3000/api/v1/"

    private val lockRefresh = Any()

    private val cookieJarEnMemoria = object : CookieJar {
        private val almacen = ConcurrentHashMap<String, ConcurrentHashMap<String, Cookie>>()

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            val cookiesHost = almacen.getOrPut(url.host) { ConcurrentHashMap() }
            val ahora = System.currentTimeMillis()
            for (cookie in cookies) {
                if (cookie.expiresAt < ahora) {
                    cookiesHost.remove(cookie.name)
                } else {
                    cookiesHost[cookie.name] = cookie
                }
            }
        }

        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val cookiesHost = almacen[url.host] ?: return emptyList()
            val ahora = System.currentTimeMillis()
            cookiesHost.entries.removeIf { it.value.expiresAt < ahora }
            return cookiesHost.values.toList()
        }

        fun obtenerValorCookie(host: String, nombre: String): String? {
            return almacen[host]?.get(nombre)?.value
        }

        fun limpiar() {
            almacen.clear()
        }
    }

    // Cliente dedicado solo a /auth/refresh (comparte las mismas cookies HttpOnly)
    private val clienteRefresh: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cookieJar(cookieJarEnMemoria)
            .callTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private val interceptorRefresh = Interceptor { chain ->
        val requestOriginal = chain.request()
        val response = chain.proceed(requestOriginal)

        val path = requestOriginal.url.encodedPath
        val esRutaPublicaAuth =
            path.endsWith("/auth/login") ||
                    path.endsWith("/auth/registro") ||
                    path.endsWith("/auth/refresh") ||
                    path.endsWith("/auth/logout")

        val yaReintentado = requestOriginal.header("X-Auth-Retried") == "true"

        if (response.code == 401 && !esRutaPublicaAuth && !yaReintentado) {
            val host = requestOriginal.url.host
            val accessTokenPrevio = cookieJarEnMemoria.obtenerValorCookie(host, "access_token")

            val renovadoConExito = synchronized(lockRefresh) {
                val accessTokenActual = cookieJarEnMemoria.obtenerValorCookie(host, "access_token")
                // Si otro hilo ya rotó el token en Redis mientras esperábamos, reutilizamos el nuevo
                if (accessTokenActual != null && accessTokenActual != accessTokenPrevio) {
                    true
                } else {
                    ejecutarRefresh()
                }
            }

            if (renovadoConExito) {
                response.close()
                val requestReintento = requestOriginal.newBuilder()
                    .header("X-Auth-Retried", "true")
                    .build()
                return@Interceptor chain.proceed(requestReintento)
            } else {
                cookieJarEnMemoria.limpiar()
            }
        }

        response
    }

    private fun ejecutarRefresh(): Boolean {
        return try {
            val refreshRequest = Request.Builder()
                .url("${baseUrl}auth/refresh")
                .post("".toRequestBody(null))
                .build()

            clienteRefresh.newCall(refreshRequest).execute().use { refreshResponse ->
                refreshResponse.isSuccessful
            }
        } catch (_: Exception) {
            false
        }
    }

    val api: UsuarioApi by lazy {
        val clienteHttp = OkHttpClient.Builder()
            .cookieJar(cookieJarEnMemoria)
            .addInterceptor(interceptorRefresh)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(clienteHttp)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuarioApi::class.java)
    }
}