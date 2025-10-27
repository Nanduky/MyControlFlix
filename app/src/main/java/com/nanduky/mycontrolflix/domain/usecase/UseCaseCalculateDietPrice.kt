package com.nanduky.mycontrolflix.domain.usecase

import android.app.Application
import com.nanduky.mycontrolflix.R
import com.nanduky.mycontrolflix.domain.model.EnumDietaDetalle
import com.nanduky.mycontrolflix.domain.repository.DietsRepository
import javax.inject.Inject

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: UseCaseCalculateDietPrice.kt
 * Fecha de creación: 27/10/2025 a las 22:31
 *
 */
/**
 * Busca el precio de una dieta específica para un año y tipo de dieta determinados.
 */
class UseCaseCalculateDietPrice @Inject constructor(
    private val application: Application,
    private val dietsRepository: DietsRepository
) {
    operator fun invoke(
        dietName: String,
        dietType: EnumDietaDetalle,
        year: Int,
        adr: String
    ): Double {


        val pricesForYear = dietsRepository.getDefaultDietsPricesByYearMap()[year] ?: return 0.0

        val nacionalName =
            application.getString(R.string.selected_diets_viewmodel_diet_nacional)
        val plazaName = application.getString(R.string.selected_diets_viewmodel_diet_place)
        val adrName = application.getString(R.string.selected_diets_viewmodel_diet_adr)
        val tirName = application.getString(R.string.selected_diets_viewmodel_diet_tir)
        val italiaName = application.getString(R.string.selected_diets_viewmodel_diet_italia)
        val alemaniaName =
            application.getString(R.string.selected_diets_viewmodel_diet_alemania)
        val deleteName = application.getString(R.string.selected_diets_viewmodel_delete_diet)

        // Si el usuario selecciona "Borrar dieta", el precio es 0.
        if (dietName == deleteName) return 0.0

        return when (dietName) {
            nacionalName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.nacCom
                EnumDietaDetalle.CENA -> pricesForYear.nacCen
                EnumDietaDetalle.DORMIR -> pricesForYear.nacDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.nacDes
                else -> 0.0
            }

            adrName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.adrCom
                EnumDietaDetalle.CENA -> pricesForYear.adrCen
                EnumDietaDetalle.DORMIR -> pricesForYear.adrDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.adrDes
                else -> 0.0
            }

            plazaName -> when (adr) {
                "SI" -> pricesForYear.plaAdr
                "NO" -> pricesForYear.plaNor
                else -> 0.0
            }

            tirName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.tirCom
                EnumDietaDetalle.CENA -> pricesForYear.tirCen
                EnumDietaDetalle.DORMIR -> pricesForYear.tirDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.tirDes
                else -> 0.0
            }

            italiaName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.itaCom
                EnumDietaDetalle.CENA -> pricesForYear.itaCen
                EnumDietaDetalle.DORMIR -> pricesForYear.itaDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.itaDes
                else -> 0.0
            }

            alemaniaName -> when (dietType) {
                EnumDietaDetalle.COMIDA -> pricesForYear.aleCom
                EnumDietaDetalle.CENA -> pricesForYear.aleCen
                EnumDietaDetalle.DORMIR -> pricesForYear.aleDor
                EnumDietaDetalle.DESAYUNO -> pricesForYear.aleDes
                else -> 0.0
            }

            else -> 0.0
        }
    }
}