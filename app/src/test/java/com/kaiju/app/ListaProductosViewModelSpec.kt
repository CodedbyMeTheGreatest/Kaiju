package com.kaiju.app

import com.kaiju.app.model.CategoriaProducto
import com.kaiju.app.model.Producto
import com.kaiju.app.model.TipoProducto
import com.kaiju.app.repository.ProductoRepository
import com.kaiju.app.viewmodel.ListaProductosViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class ListaProductosViewModelSpec: FunSpec( {
    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    val prod1 = Producto(
        id = 1,
        codigo = "P001",
        nombre = "Polera Pikachu",
        descripcion = "Amarilla",
        categoria = CategoriaProducto.UNISEX,
        tipo = TipoProducto.POLERA,
        precio = 15000,
        stockActual = 10,
        stockMinimo = 2,
        detalle = "M"
    )
    val prod2 = prod1.copy(id = 2, codigo = "P002", nombre = "Poleron Snorlax", precio = 29990)

    test("muestra todos los productos con query vacia, filtra al buscar y refleja ediciones") {
        val repo = mockk<ProductoRepository>()
        val flujoProductos = MutableStateFlow(listOf(prod1, prod2))

        every { repo.productos } returns flujoProductos
        every { repo.buscarProducto("Snorlax") } returns flowOf(listOf(prod2))

        runTest(dispatcher) {
            val vm = ListaProductosViewModel(repo)
            val job = launch { vm.products.collect {} }
            advanceUntilIdle()

            //Lista
            vm.products.value shouldBe listOf(prod1, prod2)

            //Busqueda
            vm.alCambiarQueryBusqueda("Snorlax")
            advanceUntilIdle()
            vm.queryBusqueda.value shouldBe "Snorlax"
            vm.products.value shouldBe listOf(prod2)

            //Cambio post Edicion
            vm.alCambiarQueryBusqueda("")
            val prod1Editado = prod1.copy(precio = 17500)
            flujoProductos.value = listOf(prod1Editado, prod2)
            advanceUntilIdle()

            vm.products.value.first().precio shouldBe 17500
            job.cancel()
        }
    }
})