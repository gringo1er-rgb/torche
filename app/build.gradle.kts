plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "fr.delaguila.torche"
    compileSdk = 34

    defaultConfig {
        applicationId = "fr.delaguila.torche"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            val file = System.getenv("TORCHE_SIGNING_FILE")
            if (file != null) {
                storeFile = file(file)
                storePassword = System.getenv("TORCHE_SIGNING_PASSWORD")
                keyAlias = "torche"
                keyPassword = System.getenv("TORCHE_SIGNING_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
}
