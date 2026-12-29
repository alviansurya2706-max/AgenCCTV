plugins {
    id("com.android.application") version "8.2.0" apply false
    id("org.jetbrains.kotlin.android") version "1.9.2" apply false
    id("com.google.devtools.ksp") version "2.0.0" apply false
    id("com.google.gms.google-services") version "4.8.2" apply false
}

android {
    compileSdk = 36
    namespace = "com.machm.cctv"

    defaultConfig {
        applicationId = "com.machm.cctv"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "1.1-alpha"

        manifestPlaceholders["APP_NAME"] = "Agen CCTV"
    }

    buildFeatures {
        compose = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.4"
    }

    kotlinOptions {
        // Use JVM toolchain for consistent Java 17 compatibility
        // This resolves the Inconsistent JVM-target compatibility error
        kotlinOptions.useJdkVersion = JavaVersion.VERSION_17
    }

    packaging {
        resources {
            excludes += "META-INF/*.kotlin_module"
            excludes += "META-INF/*.kotlin_delimiter"
        }
    }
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

    // --- Firebase BoM (Bill of Materials) ---
    // Import Firebase BoM untuk menyelaraskan versi library Firebase
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))

    // Library Firebase (tanpa menentukan nomor versi individual karena dikelola oleh BoM)
    implementation("com.google.firebase:firebase-analytics")
    implementation("com.google.firebase:firebase-auth-ktx")

    // --- RTSP Library (Third-Party) ---
    // Using a stable alternative approach for RTSP
    // The iROcks library from JitPack has authentication issues,
    // so we'll use a different approach with native libraries
    // Implementation will be handled via manual JAR downloads or alternative library

    // --- Google Drive API ---
    // Google HTTP Client Library untuk operasi REST API ke Google Services
    implementation("com.google.http-client:google-http-client-gson:1.32.1")

    // --- Image Caching (Coil) ---
    implementation("io.coil-kt:coil-compose:2.4.0")

    // Coroutines and Flow
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.1")

    // Kotlin stdlib
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.22")

    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.0")
}