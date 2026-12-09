package com.kaiju.app

import com.kaiju.app.database.MovimientoDao
import com.kaiju.app.database.ProductoDao
import com.kaiju.app.model.CategoriaProducto
import com.kaiju.app.model.Movimiento
import com.kaiju.app.model.Producto
import com.kaiju.app.model.TipoProducto
import com.kaiju.app.repository.MovimientoRepository
import com.kaiju.app.repository.ProductoRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest

class ProductoYMovimientoRepositorySpec: FunSpec( {
    val prod = Producto(
        id = 1,
        codigo = "P001",
        nombre = "Polera Gengar",
        descripcion = "Negra",
        categoria = CategoriaProducto.UNISEX,
        tipo = TipoProducto.POLERA,
        precio = 14990,
        stockActual = 8,
        stockMinimo = 2,
        detalle = "L"
    )

    test("ProductoRepository delega correctamente sus operaciones en ProductoDao") {
        val dao = mockk<ProductoDao>()
        every { dao.obtenerTodos() } returns flowOf(listOf(prod))
        every { dao.obtenerPorCodigo("P001") } returns flowOf(prod)
        every { dao.buscarProducto("Gengar") } returns flowOf(listOf(prod))
        coEvery { dao.insertar(prod) } returns Unit

        runTest {
            val repo = ProductoRepository(dao)
            repo.productos.first() shouldBe listOf(prod)
            repo.obtenerPorCodigo("P001").first() shouldBe prod
            repo.buscarProducto("Gengar").first() shouldBe listOf(prod)

            repo.guardar(prod)
            coVerify(exactly = 1) { dao.insertar(prod) }
        }
    }

    test("MovimientoRepository delega correctamente sus operaciones en MovimientoDao") {
        val dao = mockk<MovimientoDao>()
        val mov = mockk<Movimiento>()
        every { dao.obtenerMovimientos() } returns flowOf(listOf(mov))
        every { dao.obtenerHistorial("P001") } returns flowOf(listOf(mov))
        coEvery { dao.registrarMovimiento(mov, 5) } returns Unit

        runTest {
            val repo = MovimientoRepository(dao)
            repo.movimientos.first() shouldBe listOf(mov)
            repo.obtenerPorProducto("P001").first() shouldBe listOf(mov)

            repo.registrarMovimiento(mov, 5)
            coVerify(exactly = 1) { dao.registrarMovimiento(mov, 5) }
        }
    }
})