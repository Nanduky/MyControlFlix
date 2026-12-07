# MyControlFlix 🚛📱

**MyControlFlix** es una aplicación Android nativa desarrollada en Kotlin y Jetpack Compose diseñada para conductores y profesionales del transporte. Permite registrar jornadas laborales, calcular horas trabajadas, gestionar importes de dietas según normativas oficiales y exportar partes mensuales en formato PDF.

---

## 🚀 Funcionalidades Principales

* 📝 **Registro Diario de Jornadas (`HomeScreen`):**
    * Captura de fecha, hora de inicio y fin de trabajo.
    * Selección de ámbito de servicio (Plaza, Nacional, ADR, TIR, Italiana, Alemana).
    * Selección de dietas diarias (Desayuno, Comida, Cena, Pernocta).

* 🌴 **Gestión de Vacaciones y Días No Productivos (`OthersActivityScreen`):**
    * Selección de vacaciones por rango de fechas de días laborables.
    * Exclusión automática de fines de semana y lista previa editable para desmarcar festivos.
    * Descuento automático de 7 horas diarias a la base mensual de 160 h por cada día laboral de vacaciones.

* 📊 **Hoja Mensual Interactiva (`DocumentScreen`):**
    * Tabla dibujada mediante **Canvas personalizado** de alto rendimiento.
    * Zoom táctil persistente en DataStore.
    * Fila de totales y desglose de tramos por exceso de horas mensuales (> 160 h).
    * Modo de edición rápida y borrado con opción de deshacer (*Undo Snackbar*).
    * Celdas unidas con texto *"Vacaciones"* para días no trabajados.

* 📄 **Exportación a PDF A4 Apaisado (`MonthlyPdfGenerator`):**
    * Generación nativa de partes mensuales listos para imprimir o compartir.
    * Almacenamiento organizado en `Documentos/TransFlix/<Año>/<MM mes AAAA>.pdf`.

* 📂 **Histórico y Archivo (`ArchiveScreen`):**
    * Consulta por años y cuadrícula de los 12 meses con conteo de días registrados.

* 💶 **Tarifas Oficiales de Dietas (`SelectedDietsScreen`):**
    * Consulta detallada de importes por ámbito y año (cobertura de 2023 a 2028).

* 🔄 **Actualizaciones In-App Flexibles (`MainActivity`):**
    * Detección en tiempo real de nuevas versiones desde Google Play Store con instalación en segundo plano.

---

## 🛠️ Pila Tecnológica

| Componente | Tecnología |
| :--- | :--- |
| **Lenguaje** | Kotlin |
| **UI Framework** | Jetpack Compose (Material 3) + Custom Canvas |
| **Arquitectura** | Clean Architecture + MVI / MVVM |
| **Inyección de Dependencias** | Hilt |
| **Persistencia Local** | Room Database v2 (con migraciones SQLite) + DataStore Preferences |
| **Asincronía** | Coroutines + StateFlow / SharedFlow |
| **Navegación** | Jetpack Navigation 3 (Type-Safe con `@Serializable`) |
| **Testing** | JUnit 4 + Robolectric + Roborazzi (Pruebas de regresión visual) + MockK + Turbine |

---

## 📋 Requisitos Técnicos

* **SDK Mínimo:** Android 7.0 (API Level 24)
* **SDK Objetivo / Compilación:** Android 16 (API Level 36)
* **Java:** Java 11 (con Desugaring de API Java 8+)