<!--
    Archivo: TASKS.md
    Fecha de creación: 06/12/2026
    Última actualización: 13/12/2026
-->

# Lista de Tareas Pendientes - MyControlFlix

## 📋 Tareas Pendientes

- `[ ]` **Nombre de Usuario/Conductor en Ajustes y PDF:**
  - Añadir campo en `SettingsScreen` para configurar el nombre del usuario/conductor (guardado en DataStore).
  - Incluir el nombre del conductor en la cabecera de la Hoja Mensual (`DocumentScreen`) y en el informe exportado por `MonthlyPdfGenerator`.

- `[ ]` **Copia de Seguridad y Restauración de Datos (Backup & Restore):**
  - Exportar todas las jornadas de la base de datos a un archivo JSON seguro (`mycontrolflix_backup.json`) desde `SettingsScreen`.
  - Restaurar e importar un archivo de copia de seguridad previa con confirmación y prevención de pérdida de datos.

- `[ ]` **Selector de Tema (Claro / Oscuro / Seguir Sistema) en Ajustes:**
  - Añadir selector en `SettingsScreen` para elegir entre Modo Oscuro, Modo Claro o Seguir al Sistema (persistido en DataStore).
  - Conectar la preferencia a `MyControlFlixTheme(darkTheme = ...)` en `MainActivity` para desacoplarlo definitivamente del SO.
  - Diseñar un degradado o color visible para los bordes dinámicos en tema claro en `MyAppDynamicBrush` (`myBrushLight`).

- `[/]` **Gestión de Otras Actividades (Días no productivos):**
  - `[ ]` **Baja:** Registro de períodos de baja laboral y tratamiento en el cómputo mensual.
  - `[ ]` **Asuntos Propios:** Registro de días por asuntos propios y ajuste en el cómputo de la jornada.
  - `[ ]` **Sanciones:** Registro de días de sanción / suspenso de empleo y sueldo.
  - `[ ]` **Fin de Semana:** Tratamiento específico para jornadas o incidencias de fin de semana no estándar.
  - `[ ]` **Otras:** Registro genérico para cualquier otro motivo no contemplado con opción de descripción personalizada.

---

## 📑 Historial de Tareas Completadas

- `[x]` **Novedades y Registro de Cambios In-App:** Detección automática de nueva versión al iniciar la app con diálogo emergente de novedades, persistencia de versión vista en DataStore y acceso permanente al historial completo en SettingsScreen.
- `[x]` **Insertar Extras Manualmente en HomeScreen:** Fila `ExtrasInputRow` en `HomeScreen` con teclado decimal, validación de formato español, cargado automático al editar, diálogo de fusión de extras y respeto de valores manuales en fin de semana.
- `[x]` **Feedback al Guardar Jornada (HomeScreen):** Banner flotante animado superior de confirmación con fecha del día guardado/actualizado y autocierre de 2.5s.
- `[x]` **Festivo (Otras Actividades):** Registro de festivos (Fiesta Nacional, Festivo Local, Fiesta Empresa u Otro personalizado), descarte automático en el selector de vacaciones y renderizado fusionado en rojo en tabla Canvas y PDF.
- `[x]` **Diseño y Márgenes del Canvas (DocumentScreen):** Ajuste de anchos de columna en anchosDp, auto-escalado dinámico de texto para evitar recortes y márgenes horizontales simétricos (16dp).
- `[x]` **Visibilidad de Otras Actividades:** Ocultar elementos no implementados en `EnumOthersActivityOptions` para mostrar únicamente los botones activos de Vacaciones y Festivo en `OthersActivityScreen`.
- `[x]` **Vacaciones (Otras Actividades):** Registro por rango de días laborables, exclusión automática de fines de semana, vista previa desmarcable, descuento de 7h/día a la base mensual de 160h y texto "Vacaciones" fusionado en tabla/PDF.
