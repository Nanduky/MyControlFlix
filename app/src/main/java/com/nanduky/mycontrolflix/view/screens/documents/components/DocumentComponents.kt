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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.ui.components.MyAppText
import com.nanduky.mycontrolflix.ui.theme.MyControlFlixTheme
import com.nanduky.mycontrolflix.ui.theme.MyTheme

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DocumentComponents.kt
 * Fecha de creación: 13/12/2025 a las 19:09
 * Fecha de revisión: 26/11/2026
 *
 */

/**
 * Barra de acciones contextual que aparece en la parte inferior al seleccionar
 * elementos en una lista de documentos.
 *
 * @param selectedCount Número de elementos seleccionados.
 * @param totalDias El número total de días que se pueden seleccionar.
 * @param onSelectAllClick Callback para la acción de seleccionar/deseleccionar to.do.
 * @param onDeleteClick Callback para la acción de borrar.
 * @param onEditClick Callback para la acción de editar (visible solo cuando hay 1 elemento seleccionado).
 * @param onCancelClick Callback para la acción de cancelar el modo selección.
 * @param modifier Modificador de Compose para el contenedor raíz.
 */
@Composable
fun DocumentActionsBottomBar(
    selectedCount: Int,
    totalDias: Int,
    onSelectAllClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val esTodoSeleccionado = selectedCount == totalDias && totalDias > 0

    BottomAppBar(
        modifier = modifier,
        containerColor = MyTheme.colors.surface,
        contentColor = MyTheme.colors.onSurface,
    ) {
        // 1. Icono de Seleccionar/Deseleccionar Todo
        IconButton(onClick = onSelectAllClick) {
            Icon(
                imageVector = if (esTodoSeleccionado) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                contentDescription =
                    stringResource(
                        if (esTodoSeleccionado) {
                            R.string.document_actions_deselect_all
                        } else {
                            R.string.document_actions_select_all
                        },
                    ),
            )
        }

        // 2. Contador
        MyAppText(
            text = stringResource(R.string.document_actions_counter, selectedCount, totalDias),
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold,
        )

        // 3. Icono de Papelera
        IconButton(onClick = onDeleteClick) {
            Icon(
                Icons.Default.Delete,
                contentDescription = stringResource(R.string.document_actions_delete),
            )
        }

        // 4. Icono de Lápiz (visible solo con 1 selección)
        if (selectedCount == 1) {
            IconButton(onClick = onEditClick) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = stringResource(R.string.document_actions_edit),
                )
            }
        }

        // 5. Icono de Cancelar (X)
        IconButton(
            onClick = onCancelClick,
        ) {
            Icon(
                Icons.Default.Close,
                contentDescription = stringResource(R.string.document_actions_cancel),
            )
        }
    }
}

@Preview(showBackground = true, name = "DocumentActionsBottomBar - 1 selección")
@Composable
private fun DocumentActionsBottomBarSingleSelectionPreview() {
    MyControlFlixTheme(darkTheme = true) {
        DocumentActionsBottomBar(
            selectedCount = 1,
            totalDias = 31,
            onSelectAllClick = {},
            onDeleteClick = {},
            onEditClick = {},
            onCancelClick = {},
        )
    }
}

@Preview(showBackground = true, name = "DocumentActionsBottomBar - Todo seleccionado")
@Composable
private fun DocumentActionsBottomBarAllSelectedPreview() {
    MyControlFlixTheme(darkTheme = true) {
        DocumentActionsBottomBar(
            selectedCount = 31,
            totalDias = 31,
            onSelectAllClick = {},
            onDeleteClick = {},
            onEditClick = {},
            onCancelClick = {},
        )
    }
}
