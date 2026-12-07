<!--
    Archivo: TASKS.md
    Fecha de creación: 06/12/2026
    Última actualización: 06/12/2026
-->

# Lista de Tareas Pendientes - MyControlFlix

## 📋 Tareas Pendientes

- `[ ]` **Nombre de Usuario/Conductor en Ajustes y PDF:**
  - Añadir campo en `SettingsScreen` para configurar el nombre del usuario/conductor (guardado en DataStore).
  - Incluir el nombre del conductor en la cabecera de la Hoja Mensual (`DocumentScreen`) y en el informe exportado por `MonthlyPdfGenerator`.

- `[ ]` **Indicador/Desactivación de Botones en Otras Actividades:**
  - Para los botones de actividades aún no implementadas (`Baja`, `Asuntos Propios`, `Festivo`, `Sanciones`, `Fin de Semana`, `Otras`), desactivar el botón o mostrar un aviso de "En construcción / Próximamente" al pulsarlos.

- `[ ]` **Copia de Seguridad y Restauración de Datos (Backup & Restore):**
  - Exportar todas las jornadas de la base de datos a un archivo JSON seguro (`mycontrolflix_backup.json`) desde `SettingsScreen`.
  - Restaurar e importar un archivo de copia de seguridad previa con confirmación y prevención de pérdida de datos.

- `[ ]` **Novedades y Registro de Cambios In-App:**
  - Implementar una sección o diálogo dentro de la app que informe de las novedades/cambios (Changelog).
  - *Pendiente de decidir ubicación:* Evaluar si añadir la opción dentro de `Ajustes` (`SettingsScreen`) o mediante un nuevo botón/icono dedicado.

- `[/]` **Gestión de Otras Actividades (Días no productivos):**
  - `[ ]` **Baja:** Registro de períodos de baja laboral y tratamiento en el cómputo mensual.
  - `[ ]` **Asuntos Propios:** Registro de días por asuntos propios y ajuste en el cómputo de la jornada.
  - `[ ]` **Festivo:** Marcado de festivos (locales/nacionales) para excluirlos de vacaciones y de jornadas de trabajo estándar.
  - `[ ]` **Sanciones:** Registro de días de sanción / suspenso de empleo y sueldo.
  - `[ ]` **Fin de Semana:** Tratamiento específico para jornadas o incidencias de fin de semana no estándar.
  - `[ ]` **Otras:** Registro genérico para cualquier otro motivo no contemplado con opción de descripción personalizada.

---

## 📑 Historial de Tareas Completadas

- `[x]` **Vacaciones (Otras Actividades):** Registro por rango de días laborables, exclusión automática de fines de semana, vista previa desmarcable, descuento de 7h/día a la base mensual de 160h y texto "Vacaciones" fusionado en tabla/PDF.
