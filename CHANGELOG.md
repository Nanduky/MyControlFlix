# Historial de cambios (Changelog)

Todos los cambios notables de **MyControlFlix** quedarán documentados en este archivo.

## Versión 1.4.0 - 26/12/2026
### Añadido
- **Baja Médica (Otras Actividades):** Registro completo de períodos de baja laboral por rango de fechas (lunes a domingo, incluidos fines de semana), exclusión de días trabajados en las consultas del archivo y renderizado unificado de celdas con el texto "Baja Médica" tanto en la tabla interactiva de `DocumentScreen` como en el informe PDF A4 exportado.
- **Protección de Datos al Registrar Baja:** Desmarcado automático en el diálogo de candidatos de baja de aquellos días que ya contengan horas trabajadas u otra actividad previa, evitando sobreescrituras accidentales.

---

## Versión 1.3.0 - 2026-12-25
### Añadido
- **Copias de Seguridad (Backup & Restore):** Guardado y recuperación manual de todas las jornadas registradas a un archivo JSON seguro desde Ajustes con el selector de archivos nativo de Android (SAF), diálogo de confirmación con resumen de datos y lenguaje cotidiano.

---

## Versión 1.2.2 - 2026-12-20
### Añadido
- **Perfil del conductor:** Configuración del nombre del usuario/conductor desde Ajustes, visualización en la cabecera del menú lateral y emisión en la cabecera del PDF exportado.

---

## Versión 1.2.1 - 2026-12-13
### Corregido
- **Diseño y Tema:** Solución al problema de bordes dinámicos invisibles en botones y menús en dispositivos con modo claro del sistema activo al desacoplar el pincel con `LocalIsDarkTheme`.

---

## Versión 1.2.0 - 2026-12-13
### Añadido
- **Inicio (HomeScreen):** Campo de entrada manual de extras (`ExtrasInputRow`) con teclado decimal, validación de formato español, cargado automático al editar y diálogo de fusión de extras existentes.
- **Hoja Mensual:** Respeto de los extras introducidos manualmente en fin de semana sin sobrescribir por pluses automáticos.
- **Novedades In-App:** Detección automática de nuevas versiones al iniciar la app con diálogo emergente de novedades, persistencia en DataStore y acceso permanente al historial completo desde la pantalla de Ajustes.

---

## Versión 1.1.2 - 2026-12-08
### Añadido
- **Festivos:** Registro de festivos (Fiesta Nacional, Festivo Local, Fiesta Empresa o personalizado), descarte automático en el selector de vacaciones y renderizado fusionado en rojo en tabla Canvas y PDF.
- **Inicio (HomeScreen):** Banner flotante animado superior de confirmación con la fecha del día guardado/actualizado y autocierre a los 2,5 s.
### Cambiado
- **Otras Actividades:** Ocultar temporalmente las opciones de actividades no implementadas mostrando exclusivamente los botones activos de Vacaciones y Festivo.
- **Hoja Mensual Canvas:** Ajuste de anchos de columna, auto-escalado dinámico de texto y márgenes horizontales simétricos de 16dp para evitar recortes.
- **Exportación PDF:** Auto-escalado dinámico de fuente en `MonthlyPdfGenerator` para evitar recortes de texto en celdas.

---

## Versión 1.1.1 - 2026-12-07
### Cambiado
- **Otras Actividades:** Ocultar temporalmente las opciones de actividades no implementadas mostrando exclusivamente el botón activo de Vacaciones.

---

## Versión 1.1.0 - 2026-12-06
### Añadido
- Tarifas oficiales de dietas para los años 2027 y 2028 en todos los ámbitos (Plaza, Nacional, ADR, TIR, Italiana y Alemana).
- **Base de datos:** Soporte en el modelo de datos (migración v1 → v2) para registrar actividades no productivas en la hoja mensual (vacaciones, bajas, festivos, asuntos propios, etc.).
- **Vacaciones:** Registro de vacaciones por rango de fechas laborales con filtro automático de fines de semana y lista previa editable para desmarcar festivos. 
- **Actualizaciones In-App:** Integración de la API de Google Play en modo flexible (`FlexibleInAppUpdateHandler`) en `MainActivity` para notificar al usuario cuando haya una nueva versión lista para instalar.
### Cambiado
- **Cálculo de horas extra:** Actualización de los baremos de tramos por exceso sobre 160 horas mensuales en la hoja mensual y en la exportación PDF.
- **Consultas de archivo y base de datos:** Ajuste en `DiaDao` y `ArchiveMonthDetailViewModel` para incluir días con actividad registrada (`tipo_actividad != ''`) en la fecha más reciente, detalle de archivo y detección de duplicados.

---

## Versión 1.0.1 - 2026-12-04
### Corregido
- **Base de datos:** Solución al error de duplicidad de registros de dietas al iniciar la aplicación por primera vez.
- **Build:** Incremento a `versionCode = 2` (`versionName = "1.0.1"`) para actualización de parche en Google Play Store.

---

## Versión 1.0.0 - 2026-12-04
### Añadido
- **Inicio (`HomeScreen`):** Registro diario de fecha, hora de inicio y fin de jornada, ámbito de servicio (Nacional, Internacional, ADR, Plaza) y selección de dietas (desayuno, comida, cena, dormir).
- **Cálculo automático:** Cómputo de minutos trabajados, importes de dietas por año, pluses de fin de semana y horas extra mensuales (> 160 h).
- **Mes actual (`DocumentScreen`):** Tabla mensual interactiva en Canvas con zoom persistente, fila de totales, edición rápida y borrado con opción de deshacer.
- **Archivo (`ArchiveScreen`):** Navegación por años y cuadrícula de los 12 meses con conteo real de días trabajados, vista de detalle mensual y exportación a PDF A4 apaisado en `Documentos/TransFlix/`.
- **Precios de dietas (`SelectedDietsScreen`):** Consulta detallada de tarifas oficiales por año (2023–2026).
- **Ajustes (`SettingsScreen`):** Pantalla inicial con estado «Próximamente».
- **Pruebas:** Suite completa de 143 tests unitarios y visuales Roborazzi.
