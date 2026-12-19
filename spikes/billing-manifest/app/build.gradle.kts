plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.prayerengine.spike.billing"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.prayerengine.spike.billing"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-spike"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // Versi stabil terbaru yang diverifikasi dari Google Maven pada 2026-12-19:
    // https://dl.google.com/dl/android/maven2/com/android/billingclient/billing-ktx/maven-metadata.xml
    // Sengaja tidak menambah library UI lain agar merged manifest murni mencerminkan Play Billing + transitifnya.
    implementation("com.android.billingclient:billing-ktx:9.2.1")
}
