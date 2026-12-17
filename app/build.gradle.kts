plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.jetbrains.kotlin.android)
}

android {
    namespace = "com.mio.plugin.renderer"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mio.plugin.renderer"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
        configureEach {
            // nama aplikasi
            resValue("string","app_name","PanVK 27.0.0")
            // akhiran nama paket (harus unik per driver agar beberapa plugin bisa terpasang bersamaan)
            applicationIdSuffix = ".panvk2700"

            // nama driver yang ditampilkan di launcher
            manifestPlaceholders["driver"] = "PanVK 27.0.0"
            // nama file library driver (harus ada di src/main/jniLibs/<abi>/)
            manifestPlaceholders["driverLib"] = "libvulkan_panfrost.so"
            // keluarga GPU yang dituju driver: adreno / mali / any
            manifestPlaceholders["driverGpu"] = "mali"
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
}

dependencies {
}