package com.kaiju.app.navigation

sealed class Rutas(val ruta: String) {
    object InicioSesion: Rutas("Inicio Sesión")
    object Catalogo: Rutas("Catálogo")
    data object GestionProducto : Rutas("gestion_producto?codProducto={codProducto}") {
        fun crearRuta(codProducto: String = "") = "gestion_producto?codProducto=$codProducto"
    }
    object GestionMovimiento: Rutas("Gestión Movimiento")

    object DetalleProducto : Rutas("DetalleProducto/{codigoProducto}") {
        fun crearRuta(codigoProducto: String) = "DetalleProducto/$codigoProducto"
    }
    object Alertas : Rutas("alertas")

    object ListaUsuarios : Rutas("usuarios")

    object DetalleUsuario : Rutas("usuario/{idUsuario}") {
        fun crearRuta(id: Int) = "usuario/$id"
    }

    object FormularioUsuario : Rutas("formularioUsuario?id={id}") {
        fun crearRuta(id: Int = 0) = "formularioUsuario?id=$id"   // 0 = usuario nuevo
    }
}
