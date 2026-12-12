package com.kaiju.app.navigation


import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kaiju.app.model.puedeGestionarProductos
import com.kaiju.app.model.puedeGestionarUsuarios
import com.kaiju.app.model.puedeVerAlertas
import com.kaiju.app.model.tiposMovimientoPermitidos
import com.kaiju.app.ui.screen.PantallaAlertas
import com.kaiju.app.ui.screen.PantallaDetalleProducto
import com.kaiju.app.ui.screen.PantallaDetalleUsuario
import com.kaiju.app.ui.screen.PantallaFormularioProductoEvento
import com.kaiju.app.ui.screen.PantallaFormularioUsuario
import com.kaiju.app.ui.screen.PantallaInicioSesionEvento
import com.kaiju.app.ui.screen.PantallaListaProductos
import com.kaiju.app.ui.screen.PantallaListaUsuarios
import com.kaiju.app.ui.screen.PantallaMovimiento
import com.kaiju.app.viewmodel.AlertasViewModel
import com.kaiju.app.viewmodel.AlertasViewModelFactory
import com.kaiju.app.viewmodel.DetalleProductoViewModel
import com.kaiju.app.viewmodel.DetalleProductoViewModelFactory
import com.kaiju.app.viewmodel.DetalleUsuarioViewModel
import com.kaiju.app.viewmodel.DetalleUsuarioViewModelFactory
import com.kaiju.app.viewmodel.FormularioMovimientoViewModel
import com.kaiju.app.viewmodel.FormularioMovimientoViewModelFactory
import com.kaiju.app.viewmodel.FormularioProductoViewModel
import com.kaiju.app.viewmodel.FormularioProductoViewModelFactory
import com.kaiju.app.viewmodel.FormularioUsuarioViewModel
import com.kaiju.app.viewmodel.FormularioUsuarioViewModelFactory
import com.kaiju.app.viewmodel.InicioSesionViewModel
import com.kaiju.app.viewmodel.InicioSesionViewModelFactory
import com.kaiju.app.viewmodel.ListaProductosViewModel
import com.kaiju.app.viewmodel.ListaProductosViewModelFactory
import com.kaiju.app.viewmodel.ListaUsuariosViewModel
import com.kaiju.app.viewmodel.ListaUsuariosViewModelFactory
import com.kaiju.app.viewmodel.SesionViewModel
import com.kaiju.app.viewmodel.SesionViewModelFactory

@Composable
fun AppNavHost(
    viewModelInicioSesion: InicioSesionViewModel = viewModel(factory = InicioSesionViewModelFactory(LocalContext.current)),
    sesion: SesionViewModel = viewModel(factory = SesionViewModelFactory(LocalContext.current)),
    viewModelFormularioProducto: FormularioProductoViewModel = viewModel(factory = FormularioProductoViewModelFactory(LocalContext.current)),
    viewModelFormularioMovimiento: FormularioMovimientoViewModel =
        viewModel(factory = FormularioMovimientoViewModelFactory(LocalContext.current)),
    viewModelListaProductos: ListaProductosViewModel = viewModel(factory = ListaProductosViewModelFactory(LocalContext.current)),
    viewModelAlertas: AlertasViewModel = viewModel(factory = AlertasViewModelFactory(
        LocalContext.current))

    ) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    val token by sesion.token.collectAsState()
    val usuario by sesion.usuarioActivo.collectAsState()
    val rol = usuario?.tipo

    val destinoInicial = remember {
        if (sesion.usuarioActivo.value != null) Rutas.Catalogo.ruta else Rutas.InicioSesion.ruta
    }

    LaunchedEffect(usuario, rutaActual) {
        if (usuario == null && rutaActual != null && rutaActual != Rutas.InicioSesion.ruta) {
            navController.navigate(Rutas.InicioSesion.ruta) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    fun irAPestana(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(Rutas.Catalogo.ruta) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val rutasConBarras = listOf(
        Rutas.Catalogo.ruta,
        Rutas.GestionMovimiento.ruta,
        Rutas.Alertas.ruta,
        Rutas.ListaUsuarios.ruta
    )
    val mostrarBarra = rutaActual in rutasConBarras

    Scaffold(
        bottomBar = {
            if (rol != null && mostrarBarra) {
                NavigationBar {
                    NavigationBarItem(
                        selected = rutaActual == Rutas.Catalogo.ruta,
                        onClick = { irAPestana(Rutas.Catalogo.ruta) },
                        icon = {Icon(Icons.AutoMirrored.Filled.List, contentDescription = null)},
                        label = {Text("Catalogo")}
                    )
                    NavigationBarItem(
                        selected = rutaActual == Rutas.GestionMovimiento.ruta,
                        onClick = { irAPestana(Rutas.GestionMovimiento.ruta) },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        label = { Text("Movimiento") }
                    )
                    if (rol.puedeVerAlertas()) {
                        NavigationBarItem(
                            selected = rutaActual == Rutas.Alertas.ruta,
                            onClick = { irAPestana(Rutas.Alertas.ruta) },
                            icon = { Icon(Icons.Default.Warning, contentDescription = null) },
                            label = { Text("Alertas") }
                        )
                    }
                    if (rol.puedeGestionarUsuarios()) {
                        NavigationBarItem(
                            selected = rutaActual == Rutas.ListaUsuarios.ruta,
                            onClick = { irAPestana(Rutas.ListaUsuarios.ruta) },
                            icon = { Icon(Icons.Default.Person, contentDescription = null) },
                            label = { Text("Usuarios") }
                        )
                    }
                    NavigationBarItem(
                        selected = false,
                        onClick = {
                            sesion.cerrarSesion()
                            viewModelFormularioMovimiento.reiniciarFormulario()
                        },
                        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
                        label = { Text("Salir") }
                    )

                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = destinoInicial,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Rutas.InicioSesion.ruta) {
                PantallaInicioSesionEvento(
                    viewModel = viewModelInicioSesion,
                    onLoginExitoso = { tokenJwt, u ->
                        sesion.iniciar(tokenJwt, u)
                        navController.navigate(Rutas.Catalogo.ruta) {
                            popUpTo(Rutas.InicioSesion.ruta) { inclusive = true }
                        }
                    }
                )
            }
            composable(Rutas.Catalogo.ruta){
                val alAgregar: (() -> Unit)? =
                    if (rol?.puedeGestionarProductos()==true){
                        {navController.navigate(Rutas.GestionProducto.crearRuta())}
                    } else null
                PantallaListaProductos(
                    viewModel =  viewModelListaProductos,
                    onAgregarProducto = alAgregar,
                    onProductoClick = { codigoProducto -> navController.navigate(Rutas.DetalleProducto.crearRuta(codigoProducto)) }
                )
            }
            composable(
                route = Rutas.GestionProducto.ruta,
                arguments = listOf(
                    navArgument("codProducto") {
                        type = NavType.StringType
                        defaultValue = ""
                    }
                )
                ){ backStack ->
                val codProducto = backStack.arguments?.getString("codProducto") ?: ""
                if (rol?.puedeGestionarProductos()==true){
                    PantallaFormularioProductoEvento(
                        viewModelFormularioProducto,
                        onVolver = { navController.popBackStack() },
                        codProducto = codProducto
                    )
                } else {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                }
            }
            composable(Rutas.GestionMovimiento.ruta){
                val u = usuario ?: return@composable
                PantallaMovimiento(
                viewModel = viewModelFormularioMovimiento,
                nombreUsuario = u.nombre,
                tiposPermitidos = u.tipo.tiposMovimientoPermitidos(),
                notificarAlertas = u.tipo.puedeVerAlertas()
                )
            }
            composable(
                route = Rutas.DetalleProducto.ruta,
                arguments = listOf(navArgument("codigoProducto") { type = NavType.StringType })
            ) {
                backStack ->
                val codigoProducto = backStack.arguments?.getString("codigoProducto")
                val detalleViewModel: DetalleProductoViewModel = viewModel(factory = DetalleProductoViewModelFactory(context, codigoProducto!!))

                val alEditar: (() -> Unit)? = if (rol?.puedeGestionarProductos() == true) {
                    { navController.navigate(Rutas.GestionProducto.crearRuta(codigoProducto)) }
                } else null

                PantallaDetalleProducto(
                    viewModel = detalleViewModel,
                    onEditar = alEditar,
                    onVolver = { navController.popBackStack() })
            }
            composable(Rutas.Alertas.ruta) {
                if (rol?.puedeVerAlertas() == true){
                    PantallaAlertas(viewModel = viewModelAlertas)
                }
            }
            composable(Rutas.ListaUsuarios.ruta) {
                val tokenActual = token ?: return@composable
                if (rol?.puedeGestionarUsuarios() == true) {
                    val listaVm: ListaUsuariosViewModel = viewModel(factory = ListaUsuariosViewModelFactory())
                    PantallaListaUsuarios(
                        viewModel = listaVm,
                        token = tokenActual,
                        onNavegarAAgregar = { navController.navigate(Rutas.FormularioUsuario.crearRuta()) },
                        onNavegarADetalle = { id -> navController.navigate(Rutas.DetalleUsuario.crearRuta(id)) }
                    )
                }
            }
            composable(
                route = Rutas.DetalleUsuario.ruta,
                arguments = listOf(navArgument("idUsuario") { type = NavType.IntType })
            ) { backStack ->
                val tokenActual = token ?: return@composable
                val id = backStack.arguments?.getInt("idUsuario") ?: return@composable
                if (rol?.puedeGestionarUsuarios() == true) {
                    val detalleVm: DetalleUsuarioViewModel = viewModel(factory = DetalleUsuarioViewModelFactory())
                    PantallaDetalleUsuario(
                        viewModel = detalleVm,
                        token = tokenActual,
                        idUsuario = id,
                        onEditar = { navController.navigate(Rutas.FormularioUsuario.crearRuta(it)) },
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
            composable(
                route = Rutas.FormularioUsuario.ruta,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = 0 })
            ) { backStack ->
                val tokenActual = token ?: return@composable
                val id = backStack.arguments?.getInt("id") ?: 0
                if (rol?.puedeGestionarUsuarios() == true) {
                    val formVm: FormularioUsuarioViewModel = viewModel(factory = FormularioUsuarioViewModelFactory())
                    PantallaFormularioUsuario(
                        viewModel = formVm,
                        token = tokenActual,
                        idUsuario = id,
                        onVolver = { navController.popBackStack() }
                    )
                }
            }
        }

    }
}
