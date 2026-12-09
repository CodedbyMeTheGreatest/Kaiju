package com.kaiju.app

import com.kaiju.app.model.PokemonCoincidencia
import com.kaiju.app.remote.PokeApi
import com.kaiju.app.remote.PokemonDto
import com.kaiju.app.repository.PokemonRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import retrofit2.Response

class PokemonRepositorySpec : FunSpec({

    test("buscar normaliza el nombre, devuelve el DTO y usa cache en consultas repetidas") {
        val api = mockk<PokeApi>()
        val dto = mockk<PokemonDto>()
        val respuestaOk = mockk<Response<PokemonDto>> {
            every { isSuccessful } returns true
            every { body() } returns dto
        }
        coEvery { api.obtenerPokemon("pikachu") } returns respuestaOk

        runTest {
            val repo = PokemonRepository(api)

            val primero = repo.buscar("  PiKaChU ")
            val segundo = repo.buscar("pikachu")

            primero shouldBe dto
            segundo shouldBe dto
            coVerify(exactly = 1) { api.obtenerPokemon("pikachu") }
        }
    }

    test("buscar devuelve null cuando la API responde sin exito") {
        val api = mockk<PokeApi>()
        val respuesta404 = mockk<Response<PokemonDto>> {
            every { isSuccessful } returns false
            every { body() } returns null
        }
        coEvery { api.obtenerPokemon("noexiste") } returns respuesta404

        runTest {
            val repo = PokemonRepository(api)
            repo.buscar("noexiste").shouldBeNull()
        }
    }

    test("detectarEnTexto limpia puntuacion, omite palabras cortas y retorna la primera coincidencia") {
        val api = mockk<PokeApi>()
        val dtoCharmander = mockk<PokemonDto> {
            every { name } returns "charmander"
            every { id } returns 4
        }
        val respuesta404 = mockk<Response<PokemonDto>> {
            every { isSuccessful } returns false
            every { body() } returns null
        }
        val respuestaOk = mockk<Response<PokemonDto>> {
            every { isSuccessful } returns true
            every { body() } returns dtoCharmander
        }

        coEvery { api.obtenerPokemon("polera") } returns respuesta404
        coEvery { api.obtenerPokemon("charmander") } returns respuestaOk

        runTest {
            val repo = PokemonRepository(api)
            val coincidencia = repo.detectarEnTexto("De Polera ¡Charmander! XL")

            coincidencia shouldBe PokemonCoincidencia(nombre = "charmander", id = 4)
            coVerify(exactly = 0) { api.obtenerPokemon("de") }
            coVerify(exactly = 0) { api.obtenerPokemon("xl") }
        }
    }
})