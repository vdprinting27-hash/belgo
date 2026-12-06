
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.vdgroup.belgodriver"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.vdgroup.belgodriver"
        minSdk = 23
        targetSdk = 35
        versionCode = 4
        versionName = "1.1.1"
    }

    signingConfigs {
        create("release") {
            storeFile = file(
                System.getenv("BELGO_KEYSTORE_PATH") ?: "belgo-release.jks"
            )
            storePassword = System.getenv("BELGO_KEYSTORE_PASSWORD") ?: ""
            keyAlias = System.getenv("BELGO_KEY_ALIAS") ?: ""
            keyPassword = System.getenv("BELGO_KEY_PASSWORD") ?: ""
        }
    }

    buildTypes {
        getByName("release") {
            signingConfig = signingConfigs.getByName("release")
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
    implementation("androidx.activity:activity-ktx:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.core:core-splashscreen:1.0.1")
}
