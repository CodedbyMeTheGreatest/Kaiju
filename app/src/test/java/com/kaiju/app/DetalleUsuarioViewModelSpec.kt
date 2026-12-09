package com.kaiju.app

import com.kaiju.app.model.RolUsuario
import com.kaiju.app.model.Usuario
import com.kaiju.app.repository.UsuarioRepository
import com.kaiju.app.viewmodel.DetalleUsuarioViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleUsuarioViewModelSpec : FunSpec({

    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    val usuarioEjemplo = Usuario(
        id = 7,
        run = "156789012",
        nombre = "Diego",
        apellidos = "Silva",
        email = "diego@profesor.duoc.cl",
        password = null,
        tipo = RolUsuario.ADMINISTRADOR,
        fechaNacimiento = "1990-01-01",
        activo = true
    )

    test("cargar obtiene la informacion detallada del usuario y actualiza estado") {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.obtenerUsuario("tok", 7) } returns Result.success(usuarioEjemplo)

        runTest(dispatcher) {
            val vm = DetalleUsuarioViewModel(repo)
            vm.cargar("tok", 7)
            advanceUntilIdle()

            vm.cargando.value shouldBe false
            vm.usuario.value shouldBe usuarioEjemplo
        }
    }

    test("eliminar invoca al repositorio y ejecuta onExito, o registra error si falla") {
        val repo = mockk<UsuarioRepository>()
        coEvery { repo.eliminarUsuario("tok", 7) } returns Result.success(Unit)
        coEvery { repo.eliminarUsuario("tok", 99) } returns Result.failure(Exception("No autorizado"))

        runTest(dispatcher) {
            val vm = DetalleUsuarioViewModel(repo)
            var eliminado = false

            vm.eliminar("tok", 7) { eliminado = true }
            advanceUntilIdle()

            eliminado shouldBe true
            coVerify(exactly = 1) { repo.eliminarUsuario("tok", 7) }

            vm.eliminar("tok", 99) {}
            advanceUntilIdle()
            vm.mensajeError.value shouldBe "No autorizado"
        }
    }
})