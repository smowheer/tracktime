plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// Set TRACKTIME_KEYSTORE and TRACKTIME_KEYSTORE_PASSWORD to sign with a stable key, so that a new
// APK installs over the old one and keeps its data. Without them the local debug key is used.
val keystorePath: String? = System.getenv("TRACKTIME_KEYSTORE")

android {
    namespace = "io.github.smowheer.tracktime"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.smowheer.tracktime"
        minSdk = 26
        targetSdk = 36
        versionCode = 18
        // MAJOR.MINOR.PATCH, see .rdd/adrs/ADR-0006-semantic-versioning.md
        versionName = "0.17.0"
    }

    signingConfigs {
        if (keystorePath != null) {
            create("stable") {
                storeFile = file(keystorePath)
                storePassword = System.getenv("TRACKTIME_KEYSTORE_PASSWORD")
                keyAlias = "tracktime"
                keyPassword = System.getenv("TRACKTIME_KEYSTORE_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName(if (keystorePath != null) "stable" else "debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.16")
}
