import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    // KSP = Kotlin Symbol Processing: generates code for Room and Hilt at compile time (faster than kapt).
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
    // Code quality: formatting (ktlint), static analysis (detekt), test coverage (Kover)
    alias(libs.plugins.ktlint)
    alias(libs.plugins.detekt)
    alias(libs.plugins.kover)
}

/**
 * Release signing data (keystore path and passwords) is read from keystore.properties in the
 * project root. That file and the keystore itself are in .gitignore – secrets never go to GitHub.
 */
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}

android {
    namespace = "com.example.mobileapps2025_2401321047"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.mobileapps2025_2401321047"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        // Created only when keystore.properties exists, so the project still builds on a machine without it.
        if (keystoreProperties.isNotEmpty()) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // R8: removes unused code and renames classes (smaller, harder to reverse engineer) ...
            isMinifyEnabled = true
            // ... and then removes resources that no code uses any more.
            isShrinkResources = true
            // Android's default rules + our own rules in src/main/keepRules/ (picked up automatically).
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            // null (unsigned APK) when keystore.properties is missing.
            signingConfig = signingConfigs.findByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // java.time (LocalDate) needs API 26; desugaring makes it work on minSdk 24.
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        compose = true
    }
}

room {
    // Room writes the DB schema as JSON here (one file per version) – needed for future migrations.
    schemaDirectory("$projectDir/schemas")
}

ktlint {
    // Rules and line length come from .editorconfig in the project root.
    android.set(true)
}

detekt {
    // Default detekt rules + our small adjustments for Jetpack Compose in config/detekt/detekt.yml.
    buildUponDefaultConfig = true
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    source.setFrom("src/main/java", "src/test/java", "src/androidTest/java")
}

kover {
    reports {
        filters {
            excludes {
                // Generated code (Hilt, Room, Compose compiler, resources) is not our logic.
                classes(
                    "*Hilt_*",
                    "*_HiltModules*",
                    "*_Factory*",
                    "*_MembersInjector",
                    "*_Impl*",
                    "*ComposableSingletons*",
                    "*.BuildConfig",
                    "*.R",
                    "*.R$*",
                    "dagger.hilt.internal.*",
                    "hilt_aggregated_deps.*",
                )
                // UI and Android framework classes are covered by the Compose UI test, not unit tests.
                annotatedBy("androidx.compose.runtime.Composable")
            }
        }
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.lifecycle.runtime.compose) // collectAsStateWithLifecycle()

    // Dependency injection
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.lifecycle.viewmodel.compose) // hiltViewModel()

    // Local database
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // QR scanner: CameraX (camera preview + frames) and ML Kit (QR decoding, model bundled in the APK)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation(libs.mlkit.barcode.scanning)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
    // Detects memory leaks (Activities, ViewModels...) automatically – only in debug builds.
    debugImplementation(libs.leakcanary.android)
}
