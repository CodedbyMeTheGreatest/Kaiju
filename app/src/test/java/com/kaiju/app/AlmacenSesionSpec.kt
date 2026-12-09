package com.kaiju.app

import android.content.Context
import android.content.SharedPreferences
import com.kaiju.app.model.RolUsuario
import com.kaiju.app.model.UsuarioResumen
import com.kaiju.app.repository.AlmacenSesion
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify

class AlmacenSesionSpec: FunSpec( {
    fun crearAlmacenConMocks(): Triple<AlmacenSesion, SharedPreferences, SharedPreferences.Editor> {
        val context = mockk<Context>()
        val prefs = mockk<SharedPreferences>()
        val editor = mockk<SharedPreferences.Editor>(relaxed = true)

        every { context.applicationContext } returns context
        every { context.getSharedPreferences("sesion", Context.MODE_PRIVATE) } returns prefs
        every { prefs.edit() } returns editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.putInt(any(), any()) } returns editor
        every { editor.clear() } returns editor

        return Triple(AlmacenSesion(context), prefs, editor)
    }

    test("leerToken devuelve el token almacenado o null si no existe") {
        val (almacen, prefs, _) = crearAlmacenConMocks()
        every { prefs.getString("jwt_token", null) } returns "token-abc"

        almacen.leerToken() shouldBe "token-abc"
    }

    test("leerUsuario reconstruye UsuarioResumen cuando todos los datos son validos") {
        val (almacen, prefs, _) = crearAlmacenConMocks()
        every { prefs.getInt("usuario_id", -1) } returns 5
        every { prefs.getString("usuario_nombre", null) } returns "John Doe"
        every { prefs.getString("usuario_tipo", null) } returns "VENDEDOR"

        almacen.leerUsuario() shouldBe UsuarioResumen(5, "John Doe", RolUsuario.VENDEDOR)
    }

    test("leerUsuario devuelve null si falta informacion o el rol guardado es invalido") {
        val (almacen, prefs, _) = crearAlmacenConMocks()
        every { prefs.getInt("usuario_id", -1) } returns 5
        every { prefs.getString("usuario_nombre", null) } returns "Corina"
        every { prefs.getString("usuario_tipo", null) } returns "ROL_INEXISTENTE"

        almacen.leerUsuario().shouldBeNull()
    }

    test("guardarSesion y borrar ejecutan las operaciones esperadas en SharedPreferences") {
        val (almacen, _, editor) = crearAlmacenConMocks()
        val usuario = UsuarioResumen(2, "John Doe", RolUsuario.ADMINISTRADOR)

        almacen.guardarSesion("jwt-xyz", usuario)
        verify {
            editor.putString("jwt_token", "jwt-xyz")
            editor.putInt("usuario_id", 2)
            editor.putString("usuario_nombre", "John Doe")
            editor.putString("usuario_tipo", "ADMINISTRADOR")
            editor.apply()
        }

        almacen.borrar()
        verify {
            editor.clear()
            editor.apply()
        }
    }
})