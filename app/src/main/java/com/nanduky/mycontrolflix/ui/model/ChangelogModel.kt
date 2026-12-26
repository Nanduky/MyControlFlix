package com.nanduky.mycontrolflix.ui.model

import androidx.annotation.StringRes
import com.nanduky.mycontrolflix.R

/*
 * Autor: Fernando Piñón (nanduky)
 * Archivo: ChangelogModel.kt
 * Fecha de creación: 13/12/2026 a las 11:15
 * Fecha de revisión: 25/12/2026
 *
 * Modelo de datos y proveedor estático del historial de novedades de la aplicación.
 */

data class ChangelogRelease(
    val versionName: String,
    val releaseDate: String,
    @get:StringRes val features: List<Int>,
)

object ChangelogProvider {
    const val CURRENT_VERSION_NAME = "1.4.0"

    val releases: List<ChangelogRelease> =
        listOf(
            ChangelogRelease(
                versionName = "1.4.0",
                releaseDate = "25/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_4_0_item_1,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.3.1",
                releaseDate = "25/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_3_0_item_1,
                        R.string.changelog_v1_3_1_item_1,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.3.0",
                releaseDate = "25/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_3_0_item_1,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.2.2",
                releaseDate = "20/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_2_2_item_1,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.2.1",
                releaseDate = "13/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_2_1_item_1,
                        R.string.changelog_v1_2_1_item_2,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.2.0",
                releaseDate = "13/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_2_0_item_1,
                        R.string.changelog_v1_2_0_item_2,
                        R.string.changelog_v1_2_0_item_3,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.1.2",
                releaseDate = "08/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_1_2_item_1,
                        R.string.changelog_v1_1_2_item_2,
                        R.string.changelog_v1_1_2_item_3,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.1.0",
                releaseDate = "06/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_1_0_item_1,
                        R.string.changelog_v1_1_0_item_2,
                        R.string.changelog_v1_1_0_item_3,
                    ),
            ),
            ChangelogRelease(
                versionName = "1.0.0",
                releaseDate = "04/12/2026",
                features =
                    listOf(
                        R.string.changelog_v1_0_0_item_1,
                    ),
            ),
        )

    val latestRelease: ChangelogRelease
        get() = releases.first()
}
