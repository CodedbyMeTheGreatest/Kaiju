package com.kaiju.app.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.kaiju.app.model.CategoriaProducto
import com.kaiju.app.model.EstadoBoton
import com.kaiju.app.model.TipoProducto
import com.kaiju.app.ui.components.BotonGuardarAnimado
import com.kaiju.app.ui.components.PokemonEasterEgg
import com.kaiju.app.viewmodel.FormularioProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaFormularioProductoEvento(
    viewModel: FormularioProductoViewModel,
    codProducto: String,
    onVolver: () -> Unit){
    val estado by viewModel.estadoFormulario.collectAsState()
    val pokemonEasterEgg by viewModel.pokemonEasterEgg.collectAsState()
    var menuCategoria by remember { mutableStateOf(false) }
    var menuTipo by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val estadoBoton by viewModel.estadoBoton.collectAsState()

    LaunchedEffect(codProducto) {
        if(codProducto.isNotBlank()){
            viewModel.cargarProducto(codProducto)
        }else {
            viewModel.limpiarFormulario()
        }
        if(estadoBoton == EstadoBoton.EXITOSO) haptic.performHapticFeedback(HapticFeedbackType.Confirm)
    }

    LaunchedEffect(estadoBoton) {
        if (estadoBoton == EstadoBoton.EXITOSO ) {
            haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (estado.esEdicion) "Editar Producto" else "Agregar Producto") },
                navigationIcon = {
                    IconButton(onClick = onVolver)  {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver")
                    }
                }
            )
        }
    ) {
        padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)

        ) {
            CampoProducto(
                valor = estado.codigo,
                onCambio = viewModel::actualizarCodigo,
                etiqueta = "Código",
                error = estado.errores.errorCodigo
            )

            CampoProducto(
                valor = estado.nombre,
                onCambio = viewModel::actualizarNombre,
                etiqueta = "Nombre",
                error = estado.errores.errorNombre
            )

            CampoProducto(
                valor = estado.descripcion,
                onCambio = viewModel::actualizarDescripcion,
                etiqueta = "Descripción",
                error = estado.errores.errorDescripcion
            )

            ExposedDropdownMenuBox(
                expanded = menuCategoria,
                onExpandedChange = { menuCategoria = !menuCategoria }
            ) {
                OutlinedTextField(
                    value = estado.categoria?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Categoría") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuCategoria) },
                    isError = estado.errores.errorCategoria != null,
                    supportingText = { estado.errores.errorCategoria?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuCategoria,
                    onDismissRequest = { menuCategoria = false }
                ) {
                    CategoriaProducto.entries.forEach { op ->
                        DropdownMenuItem(
                            text = { Text(op.name) },
                            onClick = {
                                viewModel.actualizarCategoria(op)
                                menuCategoria = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = menuTipo,
                onExpandedChange = { menuTipo = !menuTipo }
            ) {
                OutlinedTextField(
                    value = estado.tipo?.name ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipo") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuTipo) },
                    isError = estado.errores.errorTipoProducto != null,
                    supportingText = { estado.errores.errorTipoProducto?.let { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable, true)
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = menuTipo,
                    onDismissRequest = { menuTipo = false }
                ) {
                    TipoProducto.entries.forEach { op ->
                        DropdownMenuItem(
                            text = { Text(op.name) },
                            onClick = {
                                viewModel.actualizarTipo(op)
                                menuTipo = false
                            }
                        )
                    }
                }
            }

            CampoProducto(
                valor = estado.precio,
                onCambio = viewModel::actualizarPrecio,
                etiqueta = "Precio",
                error = estado.errores.errorPrecio,
                teclado = KeyboardType.Number
            )

            CampoProducto(
                valor = estado.stockActual,
                onCambio = viewModel::actualizarStockActual,
                etiqueta = "Stock Actual",
                error = estado.errores.errorStockActual,
                teclado = KeyboardType.Number
            )

            CampoProducto(
                valor = estado.stockMinimo,
                onCambio = viewModel::actualizarStockMinimo,
                etiqueta = "Stock Mínimo",
                error = estado.errores.errorStockMinimo,
                teclado = KeyboardType.Number
            )

            CampoProducto(
                valor = estado.detalle,
                onCambio = viewModel::actualizarDetalle,
                etiqueta = "Detalle",
                error = estado.errores.errorDetalle
            )

            BotonGuardarAnimado(
                estado = estadoBoton,
                onClick = {
                    val guardado = viewModel.guardarProducto()
                    if (!guardado) {
                        haptic.performHapticFeedback(HapticFeedbackType.Reject)
                    }
                },
                txtEjemplar = "Producto"
            )
        }
    }

    pokemonEasterEgg?.let { pokemon ->
        PokemonEasterEgg(
            pokemon = pokemon,
            onDismiss = { viewModel.cerrarEasterEgg() }
        )
    }
}

@Composable
private fun CampoProducto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String?,
    enabled: Boolean = true,
    teclado: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None
){
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = visualTransformation,
        modifier = Modifier.fillMaxWidth()
    )
}