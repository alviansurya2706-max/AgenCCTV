plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("com.google.gms.google-services")
}

android {
    compileSdk = 36

    defaultConfig {
        applicationId = "com.machm.cctv"
        minSdk = 24
        targetSdk = 36
        versionCode = 2  # Updated dari 1 ke 2
        versionName = "1.1-alpha"  # Menambah versi dengan label alpha

        manifestPlaceholders = [APP_NAME: "Agen CCTV"]
    }

    buildFeatures {
        compose true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }

    kotlinOptions {
        kotlinCompilerVersion = "1.9.22"
        kotlinOptions {
            jvmTarget = "17"
        }
    }

    packagingOptions {
        resources.excludes += "META-INF/*.kotlin_module"
        resources.excludes += "META-INF/*.kotlin_delimiter"
    }
}

androidComponents {
    kotlin.toolchain = "1.9.22"
}

dependencies {
    // AndroidX Core
    implementation("androidx.core:core-ktx:1.13.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.1")
    implementation("androidx.annotation:annotation:1.6.0")

    // Jetpack Compose Material3
    implementation("androidx.compose.material3:material3:1.2.0-rc01")
    implementation("androidx.compose.ui:ui:1.0.1")
    implementation("androidx.compose.ui:ui-graphics:1.0.1")
    implementation("androidx.compose.ui:ui-tooling-preview:1.0.1")
    implementation("androidx.compose.foundation:foundation:1.6.1")
    implementation("androidx.compose.foundation:foundation-layout:1.6.1")

    // --- Firebase ---
    implementation("com.google.firebase:firebase-auth-ktx:22.1.1")
    implementation("com.google.firebase:firebase-auth:22.1.1")

    // RTSP Library
    implementation("com.github.pedro:irocks-rtsp-library:0.9.23")

    // Google Drive API
    implementation("com.google.apis:google-api-services-drive:v3-rev20240115-1.25.0")
    implementation("com.google.http-client:google-http-client-gson:1.32.1")

    // --- Tambahan Dependencies ---
    // Coil untuk image caching/local cache
    implementation("io.coil-kt:coil-compose:2.4.0")

    // Onvif library (jika butuh implementasi lengkap)
    // implementation("org.onvif:onvif-client:7.18")

    // Coroutines and Flow
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")

    // Kotlin stdlib
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.22")

    // Image loading (Coil)
    implementation("io.coil-kt:coil-compose:2.4.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.0")
}