package com.nanduky.mycontrolflix.view.screens.documents.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.nanduky.mycontrolflix.ui.theme.MyTheme


/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentComponents.kt
 * Fecha de creación: 13/12/2025 a las 19:09
 *
 */


/**
 * Barra de acciones contextual que aparece en la parte inferior al seleccionar
 * elementos en una lista de documentos.
 *
 * @param fechasSeleccionadas Lista de las fechas de los días seleccionados.
 * @param totalDias El número total de días que se pueden seleccionar.
 * @param onSelectAllClick Lambda para la acción de seleccionar/deseleccionar to.do.
 * @param onDeleteClick Lambda para la acción de borrar.
 * @param onEditClick Lambda para la acción de editar.
 * @param onCancelClick Lambda para la acción de cancelar el modo selección.
 */
@Composable
fun DocumentActionsBottomBar(
    fechasSeleccionadas: List<String>,
    totalDias: Int,
    onSelectAllClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit
) {
    val seleccionadasCount = fechasSeleccionadas.size
    val esTodoSeleccionado = seleccionadasCount == totalDias && totalDias > 0

    BottomAppBar(
        containerColor = MyTheme.colors.surface,
        contentColor = MyTheme.colors.onSurface
    ) {
        // 1. Icono de Seleccionar/Deseleccionar To.do
        IconButton(onClick = onSelectAllClick) {
            Icon(
                imageVector = if (esTodoSeleccionado) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription = "Seleccionar Todo"
            )
        }

        // 2. Contador
        Text(
            text = "$seleccionadasCount / $totalDias",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold
        )

        // 3. Icono de Papelera
        IconButton(onClick = onDeleteClick) {
            Icon(Icons.Default.Delete, contentDescription = "Borrar")
        }

        // 4. Icono de Lápiz (visible solo con 1 selección)
        if (seleccionadasCount == 1) {
            IconButton(onClick = onEditClick) {
                Icon(Icons.Default.Edit, contentDescription = "Editar")
            }
        }

        // 5. Icono de Cancelar (X)
        IconButton(onClick = onCancelClick) {
            Icon(Icons.Default.Close, contentDescription = "Cancelar Selección")
        }
    }
}



