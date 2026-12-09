package com.kaiju.app

import com.kaiju.app.model.RolUsuario
import com.kaiju.app.model.UsuarioResumen
import com.kaiju.app.repository.AlmacenSesion
import com.kaiju.app.viewmodel.SesionViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class SesionViewModelSpec: FunSpec({
    val usuarioEjemplo = UsuarioResumen(
        id = 1,
        nombre = "Admin Kaiju",
        tipo = RolUsuario.ADMINISTRADOR
    )

    test("al iniciar, carga el token del usuario previamente guardado en el almacen ") {
        val almacen = mockk<AlmacenSesion>()
        every { almacen.leerUsuario() } returns usuarioEjemplo
        every { almacen.leerToken() } returns "jwt-guardado-999"

        val vm = SesionViewModel(almacen)

        vm.usuarioActivo.value shouldBe usuarioEjemplo
        vm.token.value shouldBe "jwt-guardado-999"
    }

    test("iniciar actualiza los flujos activos, persistencia de token y usuario en el almacen") {
        val almacen = mockk<AlmacenSesion>(relaxed = true)
        every { almacen.leerUsuario() } returns null
        every { almacen.leerToken() } returns null

        val vm = SesionViewModel(almacen)
        vm.iniciar("jwt-nuevo-123", usuarioEjemplo)

        vm.token.value shouldBe "jwt-nuevo-123"
        vm.usuarioActivo.value shouldBe usuarioEjemplo
        verify(exactly = 1) { almacen.guardarSesion("jwt-nuevo-123", usuarioEjemplo) }
    }

    test("cerrarSesion limpia token, pone usuario a null y borra el almacen") {
        val almacen = mockk<AlmacenSesion>(relaxed = true)
        every { almacen.leerUsuario() } returns usuarioEjemplo
        every { almacen.leerToken() } returns "jwt-activo"

        val vm = SesionViewModel(almacen)
        vm.cerrarSesion()

        vm.token.value.shouldBeNull()
        vm.usuarioActivo.value.shouldBeNull()
        verify(exactly = 1) { almacen.borrar() }
    }
})