plugins {
    // --- Grupo de Kotlin y Herramientas de Build ---
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.parcelize)

    // --- Grupo de Compose ---
    alias(libs.plugins.kotlin.compose)

    // --- Grupo de Otras Librerías ---
    alias(libs.plugins.jetbrainsKotlinSerialization)
    alias(libs.plugins.hilt)

    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.nanduky.mycontrolflix"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.nanduky.mycontrolflix"
        minSdk = 24
        targetSdk = 36
        versionCode = 11
        versionName = "1.3.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        javaCompileOptions {
            annotationProcessorOptions {
                arguments +=
                    mapOf(
                        "room.schemaLocation" to "$projectDir/schemas",
                    )
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            ndk {
                debugSymbolLevel = "FULL"
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11)
        }
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

dependencies {

    // --- Herramienta de Desazucarización para API's de Java 8+ ---
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    // --- Grupo de AndroidX Core y Jetpack ---
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)

    // --- Grupo de Compose ---
    // El BOM (Bill of Materials) asegura que todas las librerías de Compose son compatibles entre sí.
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended) // Iconos par la app
    implementation(libs.androidx.ui.tooling.preview)

    // --- Grupo de Otras Librerías ---
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    implementation(libs.hilt.android)
    implementation(libs.hilt.navigation)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.datastore.preferences)

    // --- Google Play In-App Updates ---
    implementation(libs.google.app.update.ktx)

    // ---  Unit tests (test/)---
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.truth)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.roborazzi.core)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.robolectric)
    testImplementation(libs.ui.test.junit4)
    testImplementation(libs.androidx.junit)

    // --- Instrumented tests (androidTest/) ---
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
//    androidTestImplementation(libs.roborazzi.core)
//    androidTestImplementation(libs.roborazzi.compose)
//    androidTestImplementation(libs.robolectric)

    // --- Grupo de Dependencias de DEBUG ---
    // Herramientas de Previsualización y testeo de UI (solo para builds de debug)
    debugImplementation(libs.bundles.compose.debug)
//    debugImplementation(libs.androidx.ui.tooling)
//    debugImplementation(libs.androidx.ui.tooling.preview)
//    debugImplementation(libs.androidx.ui.test.manifest)
}

// --- Configuración de Roborazzi ---
// Con este bloque le decimos a Roborazzi que cambie su comportamiento por defecto.
roborazzi {
    outputDir.set(file("src/test/snapshots/images"))
}
