plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "app.fragua"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.fragua"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    // Clave de DEPURACIÓN fija, para que cada APK nuevo se instale encima del anterior
    // sin perder los datos. No es una clave de producción: no la uses para publicar.
    signingConfigs {
        val keystore = file("fragua.keystore")
        if (keystore.exists()) {
            create("fragua") {
                storeFile = keystore
                storePassword = "fragua-debug"
                keyAlias = "fragua"
                keyPassword = "fragua-debug"
            }
        }
    }

    buildTypes {
        getByName("debug") {
            signingConfigs.findByName("fragua")?.let { signingConfig = it }
        }
        getByName("release") {
            isMinifyEnabled = false
            signingConfigs.findByName("fragua")?.let { signingConfig = it }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.material3:material3")

    testImplementation("junit:junit:4.13.2")
}
