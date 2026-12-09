plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val abiTarget = (project.findProperty("abiTarget") as String?) ?: "all"
val releaseKeystoreFile = file("release.keystore")

android {
    namespace = "com.docscanner.pro"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.docscanner.pro"
        minSdk = 24
        targetSdk = 34
        versionCode = 4
        versionName = "2.4"
    }

    signingConfigs {
        if (releaseKeystoreFile.exists()) {
            create("release") {
                storeFile = releaseKeystoreFile
                storePassword = System.getenv("KEYSTORE_PASSWORD")?.ifBlank { null } ?: "DocScanner123"
                keyAlias = System.getenv("KEY_ALIAS")?.ifBlank { null } ?: "docscanner"
                keyPassword = System.getenv("KEY_PASSWORD")?.ifBlank { null } ?: "DocScanner123"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (releaseKeystoreFile.exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    splits {
        abi {
            isEnable = true
            reset()
            when (abiTarget) {
                "32bit" -> include("armeabi-v7a")
                "64bit" -> include("arm64-v8a")
                else -> include("armeabi-v7a", "arm64-v8a")
            }
            isUniversalApk = (abiTarget == "all")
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
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.mlkit:barcode-scanning:17.2.0")
    implementation("com.google.mlkit:text-recognition:16.0.1")
    implementation("com.google.mlkit:text-recognition-devanagari:16.0.1")
    implementation(files("libs/tesseract4android.aar"))
    implementation("com.google.zxing:core:3.5.3")
}
