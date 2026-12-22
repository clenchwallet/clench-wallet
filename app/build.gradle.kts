import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

// H-3: Gradle dependency locking — pin resolved versions to lock files
dependencyLocking {
    lockAllConfigurations()
}

ksp {
    arg("room.schemaLocation", file("schemas").absolutePath)
    arg("room.incremental", "true")
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "net.clench.wallet"
    compileSdk = 37

    defaultConfig {
        applicationId = "net.clench.wallet"
        minSdk = 26
        targetSdk = 35
        versionCode = 337
        versionName = "0.3.37"

        manifestPlaceholders["appLabel"] = "Clench"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64")
        }
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            if (keystorePropertiesFile.exists()) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            manifestPlaceholders["appLabel"] = "Clench Debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    lint {
        abortOnError = true
        xmlReport = true
        htmlReport = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    sourceSets.getByName("androidTest").assets.srcDir(file("schemas"))
}

dependencies {
    constraints {
        implementation("com.google.guava:guava:33.7.2-android") {
            because("Use the Android release that fixes GHSA-xxph-c9ww-hj94")
        }
    }
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.material.icons.extended)
    implementation(libs.androidx.compose.navigation)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Hilt DI
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.hilt.navigation.compose)

    // Room
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
    implementation(platform(libs.kotlinx.serialization.bom))

    // Encrypted storage
    implementation(libs.security.crypto)

    // SQLCipher — encrypts Room database at rest
    implementation("net.zetetic:sqlcipher-android:4.22.0")
    implementation("androidx.sqlite:sqlite-ktx:2.7.0")

    // Coroutines
    implementation(libs.coroutines.android)

    // QR codes
    implementation(libs.zxing.android.embedded)

    // Biometric authentication
    implementation(libs.biometric)

    // BDK - Bitcoin Dev Kit (Block/Spiral funded)
    implementation(libs.bdk.android)

    // BDK uses JNA. Pin its complete Android artifact for 16 KB-safe native initialization.
    implementation("net.java.dev.jna:jna:5.19.1@aar")

    // BC-UR animated QR for hardware wallet PSBT exchange
    implementation("com.sparrowwallet:hummingbird:1.7.4")

    // Coinkite Tap Protocol NFC status messages use CBOR.
    implementation("co.nstant.in:cbor:0.9")
    implementation("org.bouncycastle:bcprov-jdk18on:1.85")

    // Unit testing
    testImplementation("junit:junit:4.13.2")
    testImplementation(libs.coroutines.test)
    testImplementation("io.mockk:mockk:1.14.9")
    androidTestImplementation("androidx.test.ext:junit:1.3.0")
    androidTestImplementation("androidx.test:runner:1.7.0")
    androidTestImplementation("androidx.room:room-testing:${libs.versions.room.get()}")

    // CameraX for QR scanning
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    implementation("com.google.zxing:core:3.5.3")
}
