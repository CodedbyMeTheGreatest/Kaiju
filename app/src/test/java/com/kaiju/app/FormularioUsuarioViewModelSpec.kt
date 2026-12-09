package com.kaiju.app

import com.kaiju.app.model.RolUsuario
import com.kaiju.app.model.Usuario
import com.kaiju.app.repository.UsuarioRepository
import com.kaiju.app.viewmodel.FormularioUsuarioViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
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
class FormularioUsuarioViewModelSpec : FunSpec({

    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    test("valida campos vacios, formato de RUN, dominio de correo, password y fecha futura") {
        val repo = mockk<UsuarioRepository>()
        val vm = FormularioUsuarioViewModel(repo)

        vm.validarFormulario() shouldBe false
        vm.estadoFormulario.value.errores.hayErrores shouldBe true
        vm.estadoFormulario.value.errores.errorRun shouldBe "El RUN es obligatorio"
        vm.estadoFormulario.value.errores.errorPassword shouldBe "La contraseña es obligatoria"

        vm.actualizarRun("12.345.678-9")
        vm.actualizarNombre("Ana")
        vm.actualizarApellidos("Soto")
        vm.actualizarEmail("ana@yahoo.com")
        vm.actualizarPassword("12")
        vm.actualizarTipo(RolUsuario.VENDEDOR)
        vm.actualizarFechaNacimiento("2099-01-01")

        vm.validarFormulario() shouldBe false
        val errores = vm.estadoFormulario.value.errores
        errores.errorRun shouldBe "RUN sin puntos ni guion (ej: 12345678K)"
        errores.errorEmail shouldBe "Dominio no permitido. Usa: @duoc.cl, @profesor.duoc.cl, @gmail.com"
        errores.errorPassword shouldBe "Entre 4 y 64 caracteres"
        errores.errorFechaNacimiento shouldBe "La fecha no puede ser futura"
    }

    test("guarda un usuario nuevo valido, resetea el formulario y ejecuta onExito") {
        val repo = mockk<UsuarioRepository>()
        val usuarioCreado = Usuario(
            id = 10,
            run = "12345678K",
            nombre = "Luis",
            apellidos = "Paz",
            email = "luis@gmail.com",
            password = null,
            tipo = RolUsuario.ENCARGADO_INVENTARIO,
            fechaNacimiento = "1998-03-15",
            activo = true
        )
        coEvery { repo.crearUsuario("tok", any()) } returns Result.success(usuarioCreado)

        runTest(dispatcher) {
            val vm = FormularioUsuarioViewModel(repo)
            var exitoLlamado = false

            vm.actualizarRun("12345678K")
            vm.actualizarNombre("Luis")
            vm.actualizarApellidos("Paz")
            vm.actualizarEmail("luis@gmail.com")
            vm.actualizarPassword("clave123")
            vm.actualizarTipo(RolUsuario.ENCARGADO_INVENTARIO)
            vm.actualizarFechaNacimiento("1998-03-15")
            vm.actualizarActivo(true)

            vm.guardarUsuario("tok") { exitoLlamado = true }
            advanceUntilIdle()

            exitoLlamado shouldBe true
            vm.estadoFormulario.value.run shouldBe ""
            coVerify(exactly = 1) { repo.crearUsuario("tok", any()) }
        }
    }

    test("carga usuario existente, permite editar sin cambiar password y maneja error al guardar") {
        val repo = mockk<UsuarioRepository>()
        val existente = Usuario(
            id = 5,
            run = "11222333K",
            nombre = "Marta",
            apellidos = "Rojas",
            email = "marta@duoc.cl",
            password = null,
            tipo = RolUsuario.ADMINISTRADOR,
            fechaNacimiento = "1995-08-20T00:00:00.000Z",
            activo = true
        )
        coEvery { repo.obtenerUsuario("tok", 5) } returns Result.success(existente)
        coEvery { repo.actualizarUsuario("tok", 5, any()) } returns Result.failure(Exception("Error servidor"))

        runTest(dispatcher) {
            val vm = FormularioUsuarioViewModel(repo)
            vm.cargarUsuario("tok", 5)
            advanceUntilIdle()

            vm.estadoFormulario.value.esEdicion shouldBe true
            vm.estadoFormulario.value.fechaNacimiento shouldBe "1995-08-20"

            vm.actualizarNombre("Marta Editada")
            vm.guardarUsuario("tok") {}
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repo.actualizarUsuario("tok", 5, match { it.nombre == "Marta Editada" && it.password == null })
            }
            vm.mensajeError.value shouldBe "Error servidor"

            vm.limpiarError()
            vm.mensajeError.value.shouldBeNull()
        }
    }
})