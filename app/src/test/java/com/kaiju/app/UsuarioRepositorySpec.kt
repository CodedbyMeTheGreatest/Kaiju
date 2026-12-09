package com.kaiju.app

import com.kaiju.app.model.LoginRequest
import com.kaiju.app.model.LoginResponse
import com.kaiju.app.model.RolUsuario
import com.kaiju.app.model.Usuario
import com.kaiju.app.model.UsuarioResumen
import com.kaiju.app.remote.UsuarioApi
import com.kaiju.app.repository.UsuarioRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody
import retrofit2.Response

class UsuarioRepositorySpec : FunSpec({

    val usuarioEjemplo = Usuario(
        id = 1,
        run = "12345678K",
        nombre = "Admin",
        apellidos = "Kaiju",
        email = "admin@duoc.cl",
        password = null,
        tipo = RolUsuario.ADMINISTRADOR,
        fechaNacimiento = "2000-01-01",
        activo = true
    )

    test("login retorna exito si tiene rol valido y falla si el perfil no tiene acceso") {
        val api = mockk<UsuarioApi>()
        val resumenValido = UsuarioResumen(1, "Admin", RolUsuario.ADMINISTRADOR)
        val resumenSinRol = com.google.gson.Gson().fromJson(
            """{"id":2,"nombre":"Cliente","tipo":"Cliente"}""",
            UsuarioResumen::class.java
        )
        coEvery { api.login(LoginRequest("ok@duoc.cl", "1234")) } returns Response.success(
            LoginResponse("OK", "jwt-1", resumenValido)
        )
        coEvery { api.login(LoginRequest("cliente@gmail.com", "1234")) } returns Response.success(
            LoginResponse("OK", "jwt-2", resumenSinRol)
        )

        runTest {
            val repo = UsuarioRepository(api)

            val resOk = repo.login(LoginRequest("ok@duoc.cl", "1234"))
            resOk.isSuccess shouldBe true
            resOk.getOrNull()?.token shouldBe "jwt-1"

            val resBloqueado = repo.login(LoginRequest("cliente@gmail.com", "1234"))
            resBloqueado.isFailure shouldBe true
            resBloqueado.exceptionOrNull()?.message shouldBe "Este perfil no tiene acceso a Kaiju"
        }
    }

    test("CRUD de usuarios envia Bearer token y maneja respuestas exitosas y errores del backend") {
        val api = mockk<UsuarioApi>()
        val errorBodyJson = mockk<ResponseBody> {
            every { string() } returns """{"error":"RUN ya registrado"}"""
        }
        val respuestaError = mockk<Response<Usuario>> {
            every { isSuccessful } returns false
            every { code() } returns 400
            every { errorBody() } returns errorBodyJson
        }

        coEvery { api.listarUsuarios("Bearer tok") } returns Response.success(listOf(usuarioEjemplo))
        coEvery { api.obtenerUsuario("Bearer tok", 1) } returns Response.success(usuarioEjemplo)
        coEvery { api.crearUsuario("Bearer tok", usuarioEjemplo) } returns Response.success(usuarioEjemplo)
        coEvery { api.actualizarUsuario("Bearer tok", 1, usuarioEjemplo) } returns respuestaError
        coEvery { api.eliminarUsuario("Bearer tok", 1) } returns Response.success(Unit)

        runTest {
            val repo = UsuarioRepository(api)

            repo.listarUsuarios("tok").getOrNull() shouldBe listOf(usuarioEjemplo)
            repo.obtenerUsuario("tok", 1).getOrNull() shouldBe usuarioEjemplo
            repo.crearUsuario("tok", usuarioEjemplo).isSuccess shouldBe true

            val resActualizar = repo.actualizarUsuario("tok", 1, usuarioEjemplo)
            resActualizar.isFailure shouldBe true
            resActualizar.exceptionOrNull()?.message shouldBe "RUN ya registrado"

            repo.eliminarUsuario("tok", 1).isSuccess shouldBe true
        }
    }
})