package com.kaiju.app

import com.kaiju.app.model.CategoriaProducto
import com.kaiju.app.model.PokemonCoincidencia
import com.kaiju.app.model.Producto
import com.kaiju.app.model.TipoProducto
import com.kaiju.app.repository.PokemonRepository
import com.kaiju.app.repository.ProductoRepository
import com.kaiju.app.viewmodel.FormularioProductoViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class FormularioProductoViewModelSpec: FunSpec( {
    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    val productoExistente = Producto(
        id = 1,
        codigo = "P001",
        nombre = "Polera Pikachu",
        descripcion = "Polera algodón",
        categoria = CategoriaProducto.UNISEX,
        tipo = TipoProducto.POLERA,
        precio = 15990,
        stockActual = 10,
        stockMinimo = 3,
        detalle = "Talla M"
    )

    test("si el formulario entra vacio, marca todos los errores y no guarda") {
        val prodRepo = mockk<ProductoRepository>()
        val pokeRepo = mockk<PokemonRepository>()
        every { prodRepo.productos } returns flowOf(emptyList())

        runTest(dispatcher) {
            val vm = FormularioProductoViewModel(prodRepo, pokeRepo)
            advanceUntilIdle()

            val resultado = vm.guardarProducto()

            resultado shouldBe false
            val errores = vm.estadoFormulario.value.errores
            errores.hayErrores shouldBe true
            errores.errorCodigo shouldBe "El código es obligatorio"
            errores.errorNombre shouldBe "El nombre es obligatorio"
            errores.errorDescripcion shouldBe "La descripción es obligatoria"
            errores.errorCategoria shouldBe "La categoría es obligatoria"
            errores.errorTipoProducto shouldBe "El tipo de producto es obligatorio"
            errores.errorPrecio shouldBe "El precio es obligatorio"
            errores.errorStockActual shouldBe "El stock actual es obligatorio"
            errores.errorStockMinimo shouldBe "El stock mínimo es obligatorio"
            errores.errorDetalle shouldBe "El detalle es obligatorio"
            coVerify(exactly = 0) { prodRepo.guardar(any()) }
        }
    }

    test("filtra caracteres no numericos en precio y stock, y detecta codigo duplicado") {
        val prodRepo = mockk<ProductoRepository>()
        val pokeRepo = mockk<PokemonRepository>()
        every { prodRepo.productos } returns flowOf(listOf(productoExistente))

        runTest(dispatcher) {
            val vm = FormularioProductoViewModel(prodRepo, pokeRepo)
            advanceUntilIdle()

            vm.actualizarCodigo("P001")
            vm.actualizarPrecio("12a990$")
            vm.actualizarStockActual("5x")
            vm.actualizarStockMinimo("2!")

            vm.estadoFormulario.value.precio shouldBe "12990"
            vm.estadoFormulario.value.stockActual shouldBe "5"
            vm.estadoFormulario.value.stockMinimo shouldBe "2"

            vm.validarFormulario() shouldBe false
            vm.estadoFormulario.value.errores.errorCodigo shouldBe "El código ya existe"
        }
    }

    test("guarda un producto nuevo valido, activa easter egg si detecta pokemon y reinicia") {
        val prodRepo = mockk<ProductoRepository>()
        val pokeRepo = mockk<PokemonRepository>()
        every { prodRepo.productos } returns flowOf(emptyList())
        coEvery { pokeRepo.detectarEnTexto("Polera Gengar") } returns PokemonCoincidencia(
            "gengar",
            94
        )
        coEvery { pokeRepo.detectarEnTexto(not("Polera Gengar")) } returns null
        coEvery { prodRepo.guardar(any()) } returns Unit

        runTest(dispatcher) {
            val vm = FormularioProductoViewModel(prodRepo, pokeRepo)
            advanceUntilIdle()

            vm.actualizarCodigo("P002")
            vm.actualizarNombre("Polera Gengar")
            vm.actualizarDescripcion("Estampado morado")
            vm.actualizarCategoria(CategoriaProducto.UNISEX)
            vm.actualizarTipo(TipoProducto.POLERA)
            vm.actualizarPrecio("18000")
            vm.actualizarStockActual("12")
            vm.actualizarStockMinimo("4")
            vm.actualizarDetalle("Talla L")

            val guardado = vm.guardarProducto()
            guardado shouldBe true

            advanceUntilIdle()

            coVerify(exactly = 1) {
                prodRepo.guardar(match { it.id == 0 && it.codigo == "P002" && it.pokemonNombre == "gengar" })
            }
            vm.pokemonEasterEgg.value shouldBe PokemonCoincidencia("gengar", 94)
            vm.estadoFormulario.value.codigo shouldBe ""

            vm.cerrarEasterEgg()
            vm.pokemonEasterEgg.value.shouldBeNull()
        }
    }

    test("en modo edicion carga el producto, permite mantener su codigo y actualiza con el mismo id") {
        val prodRepo = mockk<ProductoRepository>()
        val pokeRepo = mockk<PokemonRepository>()
        every { prodRepo.productos } returns flowOf(listOf(productoExistente))
        every { prodRepo.obtenerPorCodigo("P001") } returns flowOf(productoExistente)
        coEvery { pokeRepo.detectarEnTexto(any()) } returns null
        coEvery { prodRepo.guardar(any()) } returns Unit

        runTest(dispatcher) {
            val vm = FormularioProductoViewModel(prodRepo, pokeRepo)
            advanceUntilIdle()

            vm.cargarProducto("P001")
            advanceUntilIdle()

            vm.estadoFormulario.value.esEdicion shouldBe true
            vm.estadoFormulario.value.id shouldBe 1

            vm.actualizarPrecio("19990")
            val guardado = vm.guardarProducto()
            guardado shouldBe true

            advanceUntilIdle()

            coVerify(exactly = 1) {
                prodRepo.guardar(match { it.id == 1 && it.codigo == "P001" && it.precio == 19990 })
            }
        }
    }
})