import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // CHAMBASegura: Room (persistencia) e Hilt (inyeccion de dependencias)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

// ---------------------------------------------------------------------------
// Credenciales de firma de release.
//
// Se leen de `local.properties`, archivo que esta en el .gitignore del repo.
// Esa es la practica de "variables de entorno seguras" exigida por la
// rubrica: ni la contrasena del keystore ni su ruta viajan en Git.
// ---------------------------------------------------------------------------
val propiedadesLocales = Properties().apply {
    val archivo = rootProject.file("local.properties")
    if (archivo.exists()) archivo.inputStream().use { cargar -> load(cargar) }
}

fun propiedadLocal(nombre: String): String? = propiedadesLocales.getProperty(nombre)

val hayFirmaRelease: Boolean =
    propiedadLocal("RELEASE_STORE_FILE") != null &&
        propiedadLocal("RELEASE_KEYSTORE_PASSWORD") != null &&
        propiedadLocal("RELEASE_KEY_ALIAS") != null &&
        propiedadLocal("RELEASE_KEY_PASSWORD") != null

android {
    namespace = "com.example.chambasegura"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.chambasegura"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hayFirmaRelease) {
            create("release") {
                storeFile = rootProject.file(propiedadLocal("RELEASE_STORE_FILE")!!)
                storePassword = propiedadLocal("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = propiedadLocal("RELEASE_KEY_ALIAS")
                keyPassword = propiedadLocal("RELEASE_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            // Fase 6: el APK de produccion se firma con el keystore del equipo;
            // si faltan las credenciales se cae a la firma de debug para no
            // romper el build en una maquina sin local.properties.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (hayFirmaRelease) signingConfigs.getByName("release")
            else signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

// Room esquema: se exporta a app/schemas para versionar el modelo de datos
// junto al codigo (practica recomendada para migraciones y revision de pares).
ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.kotlinx.coroutines.android)

    // --- Inyeccion de dependencias (Hilt) ---
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // --- Persistencia local (Room) ---
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    // --- Tareas en segundo plano (WorkManager) ---
    implementation(libs.work.runtime.ktx)
    implementation(libs.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.room.testing)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
