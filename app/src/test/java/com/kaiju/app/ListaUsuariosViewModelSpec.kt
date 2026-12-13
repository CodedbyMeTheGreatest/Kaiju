package com.kaiju.app

import com.google.gson.Gson
import com.kaiju.app.model.RolUsuario
import com.kaiju.app.model.Usuario
import com.kaiju.app.repository.UsuarioRepository
import com.kaiju.app.viewmodel.ListaUsuariosViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ListaUsuariosViewModelSpec : FunSpec({

    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    val admin = Usuario(
        id = 1,
        run = "12345678K",
        nombre = "John",
        apellidos = "Doe",
        email = "jo.doe@duoc.cl",
        password = null,
        tipo = RolUsuario.ADMINISTRADOR,
        fechaNacimiento = "2000-05-10",
        activo = true
    )
    val vendedor = admin.copy(
        id = 2,
        run = "876543210",
        nombre = "Jane",
        apellidos = "Done",
        email = "ja.done@duoc.cl",
        tipo = RolUsuario.VENDEDOR,
        activo = true
    )
    val inactivo = admin.copy(id = 3, nombre = "Inactivo", activo = false)
    val gson = Gson()
    val clienteExterno = gson.fromJson(
        gson.toJson(admin.copy(id = 4, nombre = "Cliente", activo = true))
            .replace("Administrador", "Cliente"),
        Usuario::class.java
    )

    test("cargarUsuarios filtra roles nulos y conserva inactivos, y usuariosFiltrados aplica busqueda y rol") {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listarUsuarios("token-123") } returns Result.success(
            listOf(admin, vendedor, inactivo, clienteExterno)
        )

        runTest(dispatcher) {
            val vm = ListaUsuariosViewModel(repo)
            val job = launch { vm.usuariosFiltrados.collect {} }

            vm.cargarUsuarios("token-123")
            advanceUntilIdle()

            vm.cargando.value shouldBe false
            vm.usuariosFiltrados.value.shouldContainExactly(admin, vendedor, inactivo)

            // Filtro apellido
            vm.alCambiarQueryBusqueda("done")
            advanceUntilIdle()
            vm.usuariosFiltrados.value.shouldContainExactly(vendedor)

            // Filtro rol
            vm.alCambiarQueryBusqueda("")
            vm.alCambiarFiltroTipo(RolUsuario.ADMINISTRADOR)
            advanceUntilIdle()
            vm.usuariosFiltrados.value.shouldContainExactly(admin, inactivo)

            vm.alCambiarFiltroTipo(null)
            coEvery { repo.listarUsuarios("token-123") } returns Result.success(
                listOf(admin.copy(nombre = "John Editado"), vendedor.copy(activo = false))
            )
            vm.cargarUsuarios("token-123")
            advanceUntilIdle()

            vm.usuariosFiltrados.value.size shouldBe 2
            vm.usuariosFiltrados.value.first().nombre shouldBe "John Editado"

            job.cancel()
        }
    }

    test("si falla cargarUsuarios guarda el mensaje de error y limpiarError lo borra") {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.listarUsuarios(any()) } returns Result.failure(Exception("Token expirado"))

        runTest(dispatcher) {
            val vm = ListaUsuariosViewModel(repo)
            vm.cargarUsuarios("token-malo")
            advanceUntilIdle()

            vm.cargando.value shouldBe false
            vm.mensajeError.value shouldBe "Token expirado"

            vm.limpiarError()
            vm.mensajeError.value.shouldBeNull()
        }
    }
})