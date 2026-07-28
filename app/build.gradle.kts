plugins {

    alias(libs.plugins.android.application)
    //alias(libs.plugins.kotlin.android) // -> AGP +9.0 ya viene integrado
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {


    namespace = "com.accesibilidad.accesibiliapp"
    compileSdk {
        version = release(36)
    }

    buildFeatures { 
        compose = true 
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.accesibilidad.accesibiliapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            isDebuggable = true
            buildConfigField("String", "WEBVIEW_BASE_URL", "\"http://192.168.0.2:5173\"")
        }
        release {
            isMinifyEnabled = false
            isDebuggable = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            buildConfigField("String", "WEBVIEW_BASE_URL", "\"https://appassets.androidplatform.net/assets/webapp\"")
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    androidResources {
        // Por defecto, Android ignora archivos o carpetas que empiezan con guión bajo (como _app de Svelte)
        // Sobrescribimos el patrón para que los incluya
        ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:.*:!CVS:!thumbs.db:!picasa.ini:!*~"
    }
}

dependencies {

    implementation(libs.charts)
    implementation(libs.androidx.compose.foundation.layout)

    // Dependencias para testeo
    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.robolectric)

    // Tests Instrumentados (Para Room/DAOs en dispositivo/emulador)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.room.testing)

    // Litert
    implementation(libs.litert)
    implementation(libs.litert.support)
    implementation(libs.litert.metadata)
    implementation(libs.litert.gpu)
    implementation(libs.litert.gpu.api)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Serialización
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.androidx.core.ktx)
    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.material)
    implementation(libs.androidx.compose.material.icons.core)
    implementation(libs.androidx.compose.material.icons.extended)

    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.navigation.common)
    implementation(libs.androidx.navigation.runtime)
    implementation(libs.androidx.webkit)

    // Hilt
    implementation(libs.hilt.android)
    implementation(libs.hilt.testing)
    implementation(libs.androidx.hilt.navigation.compose)
    ksp(libs.hilt.compiler)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

}

val svelteProjectPath = "${rootDir}/editor"
val svelteOutputDir = "$svelteProjectPath/build"
val androidAssetsDir = "$projectDir/src/main/assets/webapp"

val installSvelteDepsTask = tasks.register<Exec>("installSvelteDeps") {
    group = "build"
    description = "Instala dependencias npm en editor si no existe la carpeta node_modules"

    workingDir(svelteProjectPath)
    
    if (System.getProperty("os.name").lowercase().contains("windows")) {
        commandLine("cmd", "/c", "npm install")
    } else {
        commandLine("sh", "-c", "npm install")
    }

    onlyIf {
        !file("$svelteProjectPath/node_modules").exists()
    }
}

val buildSvelteTask = tasks.register<Exec>("buildSvelte") {
    group = "build"
    description = "Compila el proyecto Svelte y copia el resultado a assets"
    dependsOn(installSvelteDepsTask)

    workingDir(svelteProjectPath)
    
    // Detectar SO para ejecutar npm correctamente
    if (System.getProperty("os.name").lowercase().contains("windows")) {
        commandLine("cmd", "/c", "npm run build:clean")
    } else {
        commandLine("sh", "-c", "npm run build:clean")
    }
    doLast {
        delete(androidAssetsDir)
        copy {
            from(svelteOutputDir)
            into(androidAssetsDir)
            exclude("**/*.gz")
            exclude("**/*.br")
        }
        println("Svelte build completado y copiado a assets (sin archivos comprimidos).")
    }
}

// Enganchar la tarea solo para builds de release
tasks.whenTaskAdded {
    if (name == "mergeReleaseAssets") {
        dependsOn(buildSvelteTask)
    }
}
