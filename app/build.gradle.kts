import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    jacoco
}

val archivoFirma = rootProject.file("firma/firma.properties")
val datosFirma = Properties().apply {
    if (archivoFirma.exists()) archivoFirma.inputStream().use { load(it) }
}

android {
    namespace = "com.example.pagoflex"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "cl.duocuc.pagoflex"
        minSdk = 26
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(datosFirma.getProperty("almacen", "firma/pagoflex.jks"))
            storePassword = datosFirma.getProperty("claveAlmacen")
            keyAlias = datosFirma.getProperty("alias")
            keyPassword = datosFirma.getProperty("claveLlave")
        }
    }

    buildTypes {
        debug {
            enableUnitTestCoverage = true
        }
        release {
            if (archivoFirma.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.mlkit.text.recognition)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.1")

    implementation("androidx.navigation:navigation-compose:2.10.2")
}

jacoco {
    toolVersion = "0.8.13"
}

val clasesDeLaLogica = fileTree(layout.buildDirectory.dir("intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes")) {
    include(
        "com/example/pagoflex/model/**",
        "com/example/pagoflex/viewmodel/**",
        "com/example/pagoflex/data/*.class"
    )
    exclude("com/example/pagoflex/data/ConvertidorImagen*")
}

val resultadoDeLasPruebas = fileTree(layout.buildDirectory) {
    include(
        "outputs/unit_test_code_coverage/debugUnitTest/*.exec",
        "jacoco/testDebugUnitTest.exec"
    )
}

tasks.register<JacocoReport>("reporteCoberturaLogica") {
    group = "verification"
    description = "Cobertura de las pruebas unitarias sobre el modelo, los ViewModel y el repositorio"
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesDeLaLogica)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(resultadoDeLasPruebas)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("verificarCoberturaLogica") {
    group = "verification"
    description = "Falla si la cobertura de líneas de la lógica baja del 80 %"
    dependsOn("reporteCoberturaLogica")
    classDirectories.setFrom(clasesDeLaLogica)
    executionData.setFrom(resultadoDeLasPruebas)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
