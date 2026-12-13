package com.kaiju.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.kaiju.app.model.Producto

@Composable
fun TarjetaAlerta(producto: Producto, modifier: Modifier = Modifier) {
    val agotado = producto.stockActual == 0
    val color = if (agotado) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary
    val estado = if (agotado) "Agotado" else "Stock bajo"

    val duracion = if (agotado) 500 else 1000
    val transicion = rememberInfiniteTransition(label = "alertaStock")
    val escalaIcono by transicion.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(duracion, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escalaIcono"
    )
    val brilloBorde by transicion.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(duracion, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "brilloBorde"
    )

    Card(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        border = BorderStroke(2.dp, color.copy(alpha = brilloBorde))
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Default.Warning,
                contentDescription = estado,
                tint = color,
                modifier = Modifier.scale(escalaIcono)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(producto.nombre, style = MaterialTheme.typography.titleMedium)
                Text("Código: ${producto.codigo}", style = MaterialTheme.typography.bodySmall)
                Text(
                    "Stock: ${producto.stockActual} · Mínimo: ${producto.stockMinimo}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Text(estado, style = MaterialTheme.typography.labelLarge, color = color)
        }
    }
}