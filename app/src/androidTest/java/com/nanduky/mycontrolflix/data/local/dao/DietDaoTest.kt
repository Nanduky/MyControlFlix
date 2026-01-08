package com.nanduky.mycontrolflix.data.local.dao

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nanduky.mycontrolflix.data.local.AppDatabase
import com.nanduky.mycontrolflix.data.local.model.DietEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: DietDaoTest.kt
 * Fecha de creación: 04/01/2026 a las 23:15
 *
 */

/**
 * Clase de prueba para el DAO de DietEntity.
 */
@RunWith(AndroidJUnit4::class)
class DietDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dietDao: DietDao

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

        dietDao = database.dietDao()
    }

    // ESTO SE EJECUTA DESPUÉS DE CADA TEST
    @After
    fun teardown() {
        database.close() // Cerramos la base de datos para limpiar to.do
    }

    /**
     * Test para verificar que el méto.do upsertDiet() inserta correctamente
     * una nueva entidad en la base de datos cuando esta está vacía y recupera
     * la cantidad de dietas según el año
     */
    @Test
    fun upsertDiet_insertaUnaNuevaDieta_y_laRecuperaCorrectamente() = runTest {

        // --- 1. PREPARAR (Arrange) ---
        // Crear una dieta falsa
        val dieta1 = DietEntity(
            anio = 2026, precio = 6.62, esAdr = true, ambito = "ADR",
            tipoDieta = "DESAYUNO", nombreDescriptivo = "adrDes", ordenEnGrupo = 1
        )
        val dieta2 = DietEntity(
            anio = 2025, precio = 6.47, esAdr = false, ambito = "NACIONAL",
            tipoDieta = "DESAYUNO", nombreDescriptivo = "nacDes", ordenEnGrupo = 1
        )
        val dieta3 = DietEntity(
            anio = 2025, precio = 25.76, esAdr = true, ambito = "TIR",
            tipoDieta = "CENA", nombreDescriptivo = "tirCen", ordenEnGrupo = 1
        )
        dietDao.upsertDiet(dieta1)
        dietDao.upsertDiet(dieta2)
        dietDao.upsertDiet(dieta3)

        // --- 2. ACTUAR (Act) ---
        // Recuperarlo de la db virtual
        val dietaUnica = dietDao.getDietsByYear(year = 2026).first()
        val dietaVarias = dietDao.getDietsByYear(year = 2025).first()
        val dietaEmpty = dietDao.getDietsByYear(year = 2024).first()

        // --- 3. VERIFICAR (Assert) ---
        // Comprobamos que son iguales
        assertEquals("El número de dietas recuperadas es incorrecto", 1, dietaUnica.size)
        assertEquals("El número de dietas recuperadas es incorrecto", 2, dietaVarias.size)
        assertEquals("El número de dietas recuperadas es incorrecto", 0, dietaEmpty.size)
    }

    /**
     * Test para verificar que upsertDiet() actualiza el precio de una dieta existente
     * cuando se le pasa un objeto con el mismo ID.
     */
    @Test
    fun upsertDiet_actualizaUnaDietaExistente_cuandoElIdCoincide() = runTest {
        // ____ 1. PREPARAR (Arrange) ---
        // Insertar la versión original
        val dietaOriginal = DietEntity(
             anio = 2026, precio = 24.71, esAdr = true,
            ambito = "TIR", tipoDieta = "CENA", nombreDescriptivo = "tirCen", ordenEnGrupo = 4
        )
        dietDao.upsertDiet(dietaOriginal)

        // Recuperar la dieta para obtener su ID asignado por la Room
        val dietaInsertada = dietDao.getDietsByYear(2026).first().first()

        // Crear objeto nuevo con datos actualizados
        val dietaConNuevoPrecio = dietaInsertada.copy(
            precio = 99.9, nombreDescriptivo = "tirCenActualizado"
        )

        // --- 2. ACTUAR (Act) ---
        // Actualizarlo en la db virtual
        dietDao.upsertDiet(dietaConNuevoPrecio)

        // --- 3. VERIFICAR (Assert) ---
        // Recuperarlo de la db virtual
        val dietaRecuperadaFinal = dietDao.getDietsByYear(2026).first().first()

        // Comprobamos que son iguales
        assertEquals("No se ha actualizado correctamente", dietaConNuevoPrecio, dietaRecuperadaFinal)
        assertEquals("El nombre descriptivo no ha sido actualizado", "tirCenActualizado", dietaRecuperadaFinal.nombreDescriptivo)
        assertEquals("El precio no ha sido actualizado", 99.9, dietaRecuperadaFinal.precio,  0.01)


    }



    // Crear una lista de dietas falsas
    val dietasList = listOf(
        DietEntity(
            anio = 2026, precio = 17.15, esAdr = false, ambito = "NACIONAL",
            tipoDieta = "COMIDA", nombreDescriptivo = "nacCom", ordenEnGrupo = 2
        ),
        DietEntity(
            anio = 2026, precio = 25.76, esAdr = true, ambito = "TIR",
            tipoDieta = "CENA", nombreDescriptivo = "tirCen", ordenEnGrupo = 3
        ),
        DietEntity(
            anio = 2024, precio = 28.87, esAdr = true, ambito = "ALEMANA",
            tipoDieta = "DORMIR", nombreDescriptivo = "aleDor", ordenEnGrupo = 4
        ),
        DietEntity(
            anio = 2025, precio = 25.76, esAdr = true, ambito = "TIR",
            tipoDieta = "CENA", nombreDescriptivo = "tirCen", ordenEnGrupo = 3
        )
    )


    /**
     * Test para verificar si upsertAll inserta una lista de dietas correctamente.
     * Y la recupera todas las dietas según el año.
     */
    @Test
    fun upsertAll_insertaUnaListaDeDietasCorrectamente() = runTest {

        // --- 1. PREPARAR (Arrange) ---

        // Inserta una lista de dietas
            dietDao.upsertAll(dietasList)

        // --- 2. ACTUAR (Act) ---
        val dietasRecuperadas = dietDao.getDietsByYear(2026).first()

        // --- 3. VERIFICAR (Assert) ---
        assertEquals("No coincide el número de dietas para el año elegido", 2, dietasRecuperadas.size)
    }

    /**
     * Test para verificar si getAvailableYears recupera todos los años disponibles
     * ordenados de mayor a menor
     */
    @Test
    fun getAvailableYears_recuperaTodosLosAniosDisponibles_ordenadosDeMayorAMenor() = runTest {

        //--- 1. PREPARAR (Arrange) ---
        // Inserta una lista de dietas
        dietDao.upsertAll(dietasList)

        // --- 2. ACTUAR (Act) ---
        val yearsRecuperados = dietDao.getAvailableYears().first()
        val yearsEsperados = listOf(2026, 2025, 2024)


        // --- 3. VERIFICAR (Assert) ---
        assertEquals("No coincide el número de años recuperados", 3, yearsRecuperados.size)
        assertEquals("No coincide el orden de los años recuperados", yearsEsperados, yearsRecuperados)
    }

    /**
     * Test para verificar si no hay dietas, getDietsByYear devuelve una lista vacía y no peta
     */
    @Test
    fun getDietsByYear_devuelveUnaListaEmpty_cuandoNoHayDietas() = runTest {

        //--- 1. PREPARAR (Arrange) ---
        // No insertamos nada

        // --- 2. ACTUAR (Act) ---
        val dietasRecuperadas = dietDao.getDietsByYear(2026).first()

        // --- 3. VERIFICAR (Assert) ---
        assertEquals("No coincide el número de dietas para el año elegido", 0, dietasRecuperadas.size)
    }

    /**
     * Test para probar que al darle el año, ambito, tipo de dieta y esAdr,
     * devuelve el precio correcto.
     */
    @Test
    fun getPrice_devuelveElPrecioCorrecto_cuandoLosDatosCoinciden() = runTest {

        //--- 1. PREPARAR (Arrange) ---
        val dietaListEspeciales =listOf(
            DietEntity(
                anio = 2026, precio = 12.54, esAdr = false, ambito = "PLAZA",
                tipoDieta = "COMIDA", nombreDescriptivo = "plaNor", ordenEnGrupo = 2
            ),
            DietEntity(
                anio = 2026, precio = 12.84, esAdr = true, ambito = "PLAZA",
                tipoDieta = "COMIDA", nombreDescriptivo = "plaAdr", ordenEnGrupo = 2
            )
            )
        dietDao.upsertAll(dietasList)
        dietDao.upsertAll(dietaListEspeciales)

        // --- 2. ACTUAR (Act) ---
        val precioRecuperadoPlaAdr1254 = dietDao.getPrice(anio = 2026, ambito = "PLAZA", tipoDieta = "COMIDA", esAdr = false)
        val precioRecuperadoPlaNor1284 = dietDao.getPrice(anio = 2026, ambito = "PLAZA", tipoDieta = "COMIDA", esAdr = true)
        val precioRecuperadoAleDor2887 = dietDao.getPrice(anio = 2024, ambito = "ALEMANA", tipoDieta = "DORMIR", esAdr = true)

        // --- 3. VERIFICAR (Assert) ---
        assertEquals("No coincide el precio recuperado", 12.54, precioRecuperadoPlaAdr1254!!, 0.01)
        assertEquals("No coincide el precio recuperado", 12.84, precioRecuperadoPlaNor1284!!, 0.01)
        assertEquals("No coincide el precio recuperado", 28.87, precioRecuperadoAleDor2887!!, 0.01)
    }

    /**
     * Test para verificar que getPrice devuelve null si no encuentra la dieta.
     */
    @Test
    fun getPrice_devuelveNull_cuandoLaDietaNoExiste() = runTest {
        // --- 1. PREPARAR (Arrange) ---
        // No insertamos nada o insertamos otros datos.

        // --- 2. ACTUAR (Act) ---
        val precioInexistente = dietDao.getPrice(2099, "LUNA", "QUESO", false)

        // --- 3. VERIFICAR (Assert) ---
        Assert.assertNull("El precio debería ser null si no se encuentra", precioInexistente)
    }

}



