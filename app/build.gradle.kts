import java.util.Properties

// Release signing credentials come from keystore.properties at the repo root (gitignored),
// same setup as PingDrop. Without the file the project still builds; release falls back
// to the debug key so a fresh clone works, but Play only accepts the upload-key build.
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) keystorePropsFile.inputStream().use { load(it) }
}

plugins {
    id("com.android.application")
}

android {
    namespace = "com.chromaflow.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.neerajreddy.chromaflow"
        minSdk = 26
        targetSdk = 36
        versionCode = 10
        versionName = "1.3.6"
        manifestPlaceholders["appLabel"] = "Chroma Flow"
    }

    signingConfigs {
        create("upload") {
            if (keystorePropsFile.exists()) {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        // Test build for trying changes on a phone that has the Play version: it installs
        // beside it as "Chroma Flow Test" instead of clashing with it.
        debug {
            applicationIdSuffix = ".test"
            manifestPlaceholders["appLabel"] = "Chroma Flow Test"
        }
        release {
            isMinifyEnabled = false
            signingConfig = if (keystorePropsFile.exists()) signingConfigs.getByName("upload")
                            else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    // Google Play in-app updates: the "Update available" prompt and Settings > Updates.
    implementation("com.google.android.play:app-update:2.1.0")
}
