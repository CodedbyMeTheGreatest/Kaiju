package com.kaiju.app

import com.kaiju.app.model.CategoriaProducto
import com.kaiju.app.model.Movimiento
import com.kaiju.app.model.Producto
import com.kaiju.app.model.TipoProducto
import com.kaiju.app.remote.PokemonDto
import com.kaiju.app.repository.MovimientoRepository
import com.kaiju.app.repository.PokemonRepository
import com.kaiju.app.repository.ProductoRepository
import com.kaiju.app.viewmodel.DetalleProductoViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleProductoViewModelSpec : FunSpec({

    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    val productoConPokemon = Producto(
        id = 1,
        codigo = "P001",
        nombre = "Polera Pikachu",
        descripcion = "Café",
        categoria = CategoriaProducto.UNISEX,
        tipo = TipoProducto.POLERA,
        precio = 16000,
        stockActual = 7,
        stockMinimo = 2,
        detalle = "S",
        pokemonNombre = "pikachu"
    )

    test("combina detalle del producto, historial de movimientos y ficha pokemon") {
        val prodRepo = mockk<ProductoRepository>()
        val movRepo = mockk<MovimientoRepository>()
        val pokeRepo = mockk<PokemonRepository>()
        val movEjemplo = mockk<Movimiento>()
        val dtoEjemplo = mockk<PokemonDto>()

        every { prodRepo.obtenerPorCodigo("P001") } returns flowOf(productoConPokemon)
        every { movRepo.obtenerPorProducto("P001") } returns flowOf(listOf(movEjemplo))
        coEvery { pokeRepo.buscar("pikachu") } returns dtoEjemplo

        runTest(dispatcher) {
            val vm = DetalleProductoViewModel("P001", prodRepo, movRepo, pokeRepo)
            val job = launch { vm.estadoDetalleProducto.collect {} }
            advanceUntilIdle()

            val estado = vm.estadoDetalleProducto.value
            estado.cargando shouldBe false
            estado.producto shouldBe productoConPokemon
            estado.movimientos shouldBe listOf(movEjemplo)
            estado.pokemon shouldBe dtoEjemplo
            estado.errorConexionPokemon shouldBe false

            job.cancel()
        }
    }

    test("si falla la conexion a PokeAPI marca error y reintentarPokemon vuelve a consultar") {
        val prodRepo = mockk<ProductoRepository>()
        val movRepo = mockk<MovimientoRepository>()
        val pokeRepo = mockk<PokemonRepository>()
        val dtoRecuperado = mockk<PokemonDto>()

        every { prodRepo.obtenerPorCodigo("P001") } returns flowOf(productoConPokemon)
        every { movRepo.obtenerPorProducto("P001") } returns flowOf(emptyList())
        coEvery { pokeRepo.buscar("pikachu") } throws RuntimeException("Sin internet") andThen dtoRecuperado

        runTest(dispatcher) {
            val vm = DetalleProductoViewModel("P001", prodRepo, movRepo, pokeRepo)
            val job = launch { vm.estadoDetalleProducto.collect {} }
            advanceUntilIdle()

            vm.estadoDetalleProducto.value.errorConexionPokemon shouldBe true
            vm.estadoDetalleProducto.value.pokemon.shouldBeNull()

            vm.reintentarPokemon()
            advanceUntilIdle()

            vm.estadoDetalleProducto.value.errorConexionPokemon shouldBe false
            vm.estadoDetalleProducto.value.pokemon shouldBe dtoRecuperado

            job.cancel()
        }
    }
})