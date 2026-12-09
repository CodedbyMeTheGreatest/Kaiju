package com.kaiju.app

import com.kaiju.app.model.CategoriaProducto
import com.kaiju.app.model.Producto
import com.kaiju.app.model.TipoProducto
import com.kaiju.app.repository.ProductoRepository
import com.kaiju.app.viewmodel.AlertasViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class AlertasViewModelSpec: FunSpec( {
    val dispatcher = StandardTestDispatcher()

    beforeTest { Dispatchers.setMain(dispatcher) }
    afterTest { Dispatchers.resetMain() }

    fun producto(codigo: String, actual: Int, minimo: Int) = Producto(
        id = codigo.hashCode(),
        codigo = codigo,
        nombre = "Prod $codigo",
        descripcion = "Desc",
        categoria = CategoriaProducto.UNISEX,
        tipo = TipoProducto.POLERA,
        precio = 10000,
        stockActual = actual,
        stockMinimo = minimo,
        detalle = "Detalle"
    )

    test("filtra productos con stock igual o menor al minimo y los ordena por criticidad") {
        val repo = mockk<ProductoRepository>()
        val ok = producto("P1", actual = 10, minimo = 5)
        val alLimite = producto("P2", actual = 5, minimo = 5)
        val critico = producto("P3", actual = 1, minimo = 6)

        every { repo.productos } returns flowOf(listOf(ok, alLimite, critico))

        runTest(dispatcher) {
            val vm = AlertasViewModel(repo)
            advanceUntilIdle()

            vm.productosEnAlerta.value.shouldContainExactly(critico, alLimite)
        }
    }
})