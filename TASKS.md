<!--
    Archivo: TASKS.md
    Fecha de creación: 06/12/2026
    Última actualización: 07/12/2026
-->

# Lista de Tareas Pendientes - MyControlFlix

## 📋 Tareas Pendientes

- `[ ]` **Insertar Extras Manualmente en HomeScreen:**
  - Añadir un campo u opción en el formulario de registro diario (`HomeScreen`) para permitir introducir importes de extras manualmente de forma flexible.

- `[ ]` **Feedback de Confirmación al Guardar Jornada en HomeScreen:**
  - Mostrar una confirmación visual más clara y destacada (Toast del sistema, banner flotante o diálogo de éxito) al guardar un día correctamente en lugar de solo limpiar el formulario.

- `[ ]` **Nombre de Usuario/Conductor en Ajustes y PDF:**
  - Añadir campo en `SettingsScreen` para configurar el nombre del usuario/conductor (guardado en DataStore).
  - Incluir el nombre del conductor en la cabecera de la Hoja Mensual (`DocumentScreen`) y en el informe exportado por `MonthlyPdfGenerator`.

- `[ ]` **Copia de Seguridad y Restauración de Datos (Backup & Restore):**
  - Exportar todas las jornadas de la base de datos a un archivo JSON seguro (`mycontrolflix_backup.json`) desde `SettingsScreen`.
  - Restaurar e importar un archivo de copia de seguridad previa con confirmación y prevención de pérdida de datos.

- `[ ]` **Novedades y Registro de Cambios In-App:**
  - Implementar una sección o diálogo dentro de la app que informe de las novedades/cambios (Changelog).
  - *Pendiente de decidir ubicación:* Evaluar si añadir la opción dentro de `Ajustes` (`SettingsScreen`) o mediante un nuevo botón/icono dedicado.

- `[/]` **Gestión de Otras Actividades (Días no productivos):**
  - `[ ]` **Baja:** Registro de períodos de baja laboral y tratamiento en el cómputo mensual.
  - `[ ]` **Asuntos Propios:** Registro de días por asuntos propios y ajuste en el cómputo de la jornada.
  - `[ ]` **Sanciones:** Registro de días de sanción / suspenso de empleo y sueldo.
  - `[ ]` **Fin de Semana:** Tratamiento específico para jornadas o incidencias de fin de semana no estándar.
  - `[ ]` **Otras:** Registro genérico para cualquier otro motivo no contemplado con opción de descripción personalizada.

---

## 📑 Historial de Tareas Completadas

- `[x]` **Festivo (Otras Actividades):** Registro de festivos (Fiesta Nacional, Festivo Local, Fiesta Empresa u Otro personalizado), descarte automático en el selector de vacaciones y renderizado fusionado en rojo en tabla Canvas y PDF.
- `[x]` **Diseño y Márgenes del Canvas (DocumentScreen):** Ajuste de anchos de columna en anchosDp, auto-escalado dinámico de texto para evitar recortes y márgenes horizontales simétricos (16dp).
- `[x]` **Visibilidad de Otras Actividades:** Ocultar elementos no implementados en `EnumOthersActivityOptions` para mostrar únicamente los botones activos de Vacaciones y Festivo en `OthersActivityScreen`.
- `[x]` **Vacaciones (Otras Actividades):** Registro por rango de días laborables, exclusión automática de fines de semana, vista previa desmarcable, descuento de 7h/día a la base mensual de 160h y texto "Vacaciones" fusionado en tabla/PDF.
