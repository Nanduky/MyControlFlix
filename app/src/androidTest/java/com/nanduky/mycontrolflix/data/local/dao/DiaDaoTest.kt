package com.nanduky.mycontrolflix.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nanduky.mycontrolflix.data.local.AppDatabase
import com.nanduky.mycontrolflix.data.local.model.DiaEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DiaDaoTest.kt
 * Fecha de creación: 02/01/2026 a las 23:58
 *
 */


@RunWith(AndroidJUnit4::class)
class DiaDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var diaDao: DiaDao

    // ESTO SE EJECUTA ANTES DE CADA TEST
    @Before
    fun setup() {
        // Creamos una base de datos EN MEMORIA. Es rápida y se borra sola.
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            // Permitimos consultas en el hilo principal SOLO para tests
            .allowMainThreadQueries()
            .build()

        diaDao = database.diaDao()
    }

    // ESTO SE EJECUTA DESPUÉS DE CADA TEST
    @After
    fun teardown() {
        database.close() // Cerramos la base de datos para limpiar to.do
    }

    // --- AQUÍ EMPIEZAN NUESTROS TESTS ---

    @Test
    fun upsertDia_insertaUnNuevoDia_y_loRecuperaCorrectamente() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear un DiaEntity falso
        val diaDePrueba =
            DiaEntity(fecha = "03/01/2026", diaSemana = "Sábado", esAdr = true, totalMinutos = 126)

        //--- 2. ACTUAR (Act) ---
        // Guardarlo en la db virtual
        diaDao.upsertDia(diaDePrueba)

        //--- 3. VERIFICAR (Assert) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getDiaByFecha("03/01/2026")
        // Comprobamos que son iguales
        assertEquals("No son iguales los objetos", diaDePrueba, diaRecuperado)
    }

    @Test
    fun upsertDia_actualizaUnDiaExistente() = runTest {
        // --- 1. PREPARAR (Arrange) ---
        // Crear un DiaEntity falso
        val diaOrigina = DiaEntity(fecha = "04/01/2026", totalMinutos = 100, esAdr = false)
        diaDao.upsertDia(diaOrigina)
        // Crear objeto esperado
        val diaEsperado = DiaEntity(fecha = "04/01/2026", totalMinutos = 120, esAdr = true)

        // --- 2. ACTUAR (Act) ---
        // Actualizarlo en la db virtual
        diaDao.upsertDia(diaEsperado)

        // --- 3. VERIFICAR (Assert) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getDiaByFecha(fecha = "04/01/2026")
        // Comprobamos que son iguales
        assertEquals("No se ha actualizado correctamente", diaEsperado, diaRecuperado)
    }

    @Test
    fun getUltimaFecha_masReciente_conMinutos() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear un DiaEntity falso
        val dia1 = DiaEntity(fecha = "04/01/2026", totalMinutos = 0)
        val dia2 = DiaEntity(fecha = "05/01/2025", totalMinutos = 100)
        val dia3 = DiaEntity(fecha = "03/01/2025", totalMinutos = 150)
        val dia4 = DiaEntity(fecha = "30/12/2024", totalMinutos = 150)

        // --- 2. ACTUAR (Act) ---
        // Guardarlo en la db virtual
        diaDao.upsertDia(dia1)
        diaDao.upsertDia(dia2)
        diaDao.upsertDia(dia3)
        diaDao.upsertDia(dia4)


        // --- 3. VERIFICAR (Assert) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getUltimaFecha()
        // Comprobamos que son iguales
        assertEquals(" No son iguales los objetos", dia2, diaRecuperado)
    }

    @Test
    fun getUltimaFecha_devuelveNull_cuandoLaTablaEstaEmpty() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // No crear nada

        // --- 2. ACTUAR (Act) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getUltimaFecha()

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que es null
        assertEquals("Tiene que devolver null con la db vacía", null, diaRecuperado)
    }

    @Test
    fun getUltimaFecha_masReciente_sinoHayMinutos_devuelve_null() = runTest {
        // --- 1. PREPARAR (Arrange) ---
        // Crear un DiaEntity falso
        val dia1 = DiaEntity(fecha = "04/01/2026", totalMinutos = 0)
        val dia2 = DiaEntity(fecha = "05/01/2025", totalMinutos = 0)
        val dia3 = DiaEntity(fecha = "03/01/2025", totalMinutos = 0)
        // Guardarlo en la db virtual
        diaDao.upsertDia(dia1)
        diaDao.upsertDia(dia2)
        diaDao.upsertDia(dia3)

        // --- 2. ACTUAR (Act) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getUltimaFecha()

        // --- 3. VERIFICAR (Assert) ---
        // Comprobar el dia
        assertEquals(" No debería haber recuperado ningún día", null, diaRecuperado)
    }

    @Test
    fun getDiasDelMes_diferenciaCorrectamente_entreMesSimpleYCompuesto() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dias DiaEntity falsos
        val mesSimple = DiaEntity(fecha = "04/01/2026")
        val mesCompuesto = DiaEntity(fecha = "05/11/2026")
        val mesCompuesto2 = DiaEntity(fecha = "06/10/2026")
        // Guardarlo en la db virtual
        diaDao.upsertDia(mesSimple)
        diaDao.upsertDia(mesCompuesto)
        diaDao.upsertDia(mesCompuesto2)

        // --- 2. ACTUAR (Act) ---
        // Recuperar los días de la db virtual
        val diasRecuperados = diaDao.getDiasDelMes(month = 1, year = 2026).first()

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que son iguales
        assertEquals("Sólo tendría que recuperar un dia", 1, diasRecuperados.size)

    }

    @Test
    fun getDiasDelMes_todosLosDatosMismoMesYAnio() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dias DiaEntity falsos
        val dia1 = DiaEntity(fecha = "04/01/2026")
        val dia2 = DiaEntity(fecha = "05/11/2026")
        val dia3 = DiaEntity(fecha = "06/10/2026")
        val dia4 = DiaEntity(fecha = "07/12/2025")
        val dia5 = DiaEntity(fecha = "08/11/2026")
        val dia6 = DiaEntity(fecha = "09/12/2025")
        // Guardarlo en la db virtual
        diaDao.upsertDia(dia1)
        diaDao.upsertDia(dia2)
        diaDao.upsertDia(dia3)
        diaDao.upsertDia(dia4)
        diaDao.upsertDia(dia5)
        diaDao.upsertDia(dia6)

        // --- 2. ACTUAR (Act) ---
        // Recuperar los días de la db virtual
        val diasRecuperados = diaDao.getDiasDelMes(month = 12, year = 2025).first()

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que son iguales
        assertEquals("Tiene que recuperar todos los del mismo mes/año", 2, diasRecuperados.size)
    }

    @Test
    fun getDiaByFecha_siTableIsEmpty_devuelveNull() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // No crear nada

        // --- 2. ACTUAR (Act) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getDiaByFecha(fecha = "04/01/2026")

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que es null
        assertEquals("Tiene que devolver null con la db vacía", null, diaRecuperado)

    }

    @Test
    fun getDiaByFecha_siTableIsNoEmpty_peroDiaNoExiste_devuelveNull() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dia DiaEntity falso
        val diaCreado = DiaEntity(fecha = "07/12/2025")
        // Guardarlo en la db virtual
        diaDao.upsertDia(diaCreado)

        // --- 2. ACTUAR (Act) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getDiaByFecha(fecha = "04/01/2026")

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que es null
        assertEquals("Tiene que devolver null, el día no existe", null, diaRecuperado)

    }

    @Test
    fun deleteDiasByFechas_borraDiasCorrectamente() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dias DiaEntity falsos
        val dia1 = DiaEntity(fecha = "04/01/2026")
        // Guardarlo en la db virtual
        diaDao.upsertDia(dia1)

        // --- 2. ACTUAR (Act) ---
        // Borrarlo de la db virtual
        diaDao.deleteDiasByFechas(fechas = listOf("04/01/2026"))
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getDiaByFecha(fecha = "04/01/2026")

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que es null
        assertEquals("Tiene que borrar el día", null, diaRecuperado)
    }

    @Test
    fun deleteDiasByFechas_noBorraDias_siDiaEquivocado() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Creamos el día que NO debe ser borrado
        val diaOriginal = DiaEntity(fecha = "04/01/2026")
        diaDao.upsertDia(diaOriginal)


        // --- 2. ACTUAR (Act) ---
        // Intentamos borrar un día diferente, que no existe
        diaDao.deleteDiasByFechas(fechas = listOf("05/01/2026"))

        // --- 3. VERIFICAR (Assert) ---
        // Recuperamos el día original para comprobar que sigue ahí.
        val diaRecuperado = diaDao.getDiaByFecha(fecha = "04/01/2026")

        // Comprobamos que el día original no ha sido alterado.
        assertEquals("El día original no debería haber sido borrado", diaOriginal, diaRecuperado)
    }

    @Test
    fun deleteDiasByFechas_borraSoloLosExistentes_eIgnoraLosNoExistentes() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dias DiaEntity falsos
        val dia1 = DiaEntity(fecha = "01/01/2026")
        val dia2 = DiaEntity(fecha = "02/01/2026")
        val dia3 = DiaEntity(fecha = "03/01/2026")
        // Guardarlo en la db virtual
        diaDao.upsertDia(dia1)
        diaDao.upsertDia(dia2)
        diaDao.upsertDia(dia3)

        // --- 2. ACTUAR (Act) ---
        // Borrar una lista de la db virtual
        diaDao.deleteDiasByFechas(fechas = listOf("01/01/2026", "99/99/999", "03/01/2026"))

        // --- 3. VERIFICAR (Assert) ---
        // Comprobar si existen los días borrados
        val dia1Existe = diaDao.getDiaByFecha(fecha = "01/01/2026")
        val dia2Existe = diaDao.getDiaByFecha(fecha = "02/01/2026")
        val dia3Existe = diaDao.getDiaByFecha(fecha = "03/01/2026")
        // Comprobamos que son iguales
        assertEquals("El dia debería estar borrado", null, dia1Existe)
        assertEquals("El dia no debería estar borrado", dia2, dia2Existe)
        assertEquals("El dia debería estar borrado", null, dia3Existe)

    }

    @Test
    fun resetDiasByFechas_reseteaValoresCorrectamente() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dias DiaEntity falsos
        val diaOriginal =
            DiaEntity(fecha = "01/01/2026", totalMinutos = 100, esAdr = true, extras = 50.0)
        diaDao.upsertDia(diaOriginal)
        // Crear objeto con el resultado esperado
        val diaEsperado = DiaEntity(fecha = "01/01/2026")

        // --- 2. ACTUAR (Act) ---
        // Resetear los datos de la db virtual
        diaDao.resetDiasByFechas(fechas = listOf("01/01/2026"))

        // --- 3. VERIFICAR (Assert) ---
        // Recuperarlo de la db virtual
        val diaRecuperado = diaDao.getDiaByFecha(fecha = "01/01/2026")
        // Comprobamos que son iguales
        assertEquals(
            "El día recuperado debería ser igual al objeto esperado (valores por defecto)",
            diaEsperado,
            diaRecuperado
        )
    }

    @Test
    fun resetDiasByFechas_reseteaSoloLosExistentes_eIgnoraLosNoExistentes() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear dias DiaEntity falsos
        val dia1Original = DiaEntity(fecha = "01/01/2026", totalMinutos = 100, esAdr = true)
        val dia2Original = DiaEntity(fecha = "02/01/2026", totalMinutos = 10, esAdr = true)
        val dia3Original = DiaEntity(fecha = "03/01/2026", totalMinutos = 0, esAdr = false)
        diaDao.upsertDia(dia1Original)
        diaDao.upsertDia(dia2Original)
        diaDao.upsertDia(dia3Original)

        // Creamos los objetos tal y como DEBERÍAN quedar DESPUÉS del reset.
        val dia1Esperado = DiaEntity(fecha = "01/01/2026")
        val dia2Esperado = dia2Original
        val dia3Esperado = DiaEntity(fecha = "03/01/2026")

        // --- 2. ACTUAR (Act) ---
        // Resetear los datos de la db virtual
        diaDao.resetDiasByFechas(fechas = listOf("01/01/2026", "99/99/999", "03/01/2026"))

        // --- 3. VERIFICAR (Assert) ---
        // Recuperarlo de la db virtual
        val dia1Recuperado = diaDao.getDiaByFecha(fecha = "01/01/2026")
        val dia2Recuperado = diaDao.getDiaByFecha(fecha = "02/01/2026")
        val dia3Recuperado = diaDao.getDiaByFecha(fecha = "03/01/2026")
        // Comparamos objeto contra objeto. Una sola línea por cada caso.
        assertEquals(
            "El día 1 (reseteado) no coincide con lo esperado",
            dia1Esperado,
            dia1Recuperado
        )
        assertEquals(
            "El día 2 (ignorado) debería seguir intacto",
            dia2Esperado,
            dia2Recuperado
        )
        assertEquals(
            "El día 3 (reseteado) no coincide con lo esperado",
            dia3Esperado,
            dia3Recuperado
        )
    }
}



