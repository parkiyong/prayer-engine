plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.prayerengine.spike.alarm"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.prayerengine.spike.alarm"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0-spike"
    }

    buildFeatures {
        buildConfig = true
    }

    // 4 flavor terpisah agar deklarasi izin (USE_EXACT_ALARM vs SCHEDULE_EXACT_ALARM vs tanpa izin exact)
    // tidak saling mencemari hasil eksperimen pada Android 14+.
    flavorDimensions += "variant"
    productFlavors {
        create("v1UseExact") {
            dimension = "variant"
            applicationIdSuffix = ".v1"
            versionNameSuffix = "-v1"
            buildConfigField("String", "ALARM_VARIANT", "\"V1_USE_EXACT_ALARM\"")
            resValue("string", "app_name", "Alarm Spike V1 (USE_EXACT)")
        }
        create("v2ScheduleExact") {
            dimension = "variant"
            applicationIdSuffix = ".v2"
            versionNameSuffix = "-v2"
            buildConfigField("String", "ALARM_VARIANT", "\"V2_SCHEDULE_EXACT_ALARM\"")
            resValue("string", "app_name", "Alarm Spike V2 (SCHEDULE_EXACT)")
        }
        create("v3AlarmClock") {
            dimension = "variant"
            applicationIdSuffix = ".v3"
            versionNameSuffix = "-v3"
            buildConfigField("String", "ALARM_VARIANT", "\"V3_SET_ALARM_CLOCK\"")
            resValue("string", "app_name", "Alarm Spike V3 (AlarmClock)")
        }
        create("v4Inexact") {
            dimension = "variant"
            applicationIdSuffix = ".v4"
            versionNameSuffix = "-v4"
            buildConfigField("String", "ALARM_VARIANT", "\"V4_INEXACT\"")
            resValue("string", "app_name", "Alarm Spike V4 (Inexact)")
        }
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

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    // Nol dependensi jaringan, nol SDK telemetri, nol Google Play Services.
    // Hanya menggunakan Android framework API standar agar manifest bersih.
}
