import java.security.MessageDigest
import java.util.Properties

plugins {
    id("com.android.application")
}

// Do not commit the local administrator password. Use root local.properties or the environment.
val localConfig = Properties().apply {
    rootProject.file("local.properties").takeIf { it.isFile }?.inputStream()?.use { load(it) }
}
val adminPassword = providers.environmentVariable("STYLESHOP_ADMIN_PASSWORD").orNull
    ?: localConfig.getProperty("styleshop.adminPassword", "")
require(adminPassword.isEmpty() || adminPassword.length >= 8) { "Administrator password must contain at least 8 characters" }
val adminPasswordHash = if (adminPassword.isEmpty()) "" else MessageDigest.getInstance("SHA-256")
    .digest(("StyleShop#2026" + adminPassword).toByteArray(Charsets.UTF_8))
    .joinToString("") { "%02x".format(it) }

android {
    namespace = "com.example.clothesstore"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.clothesstore"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "INITIAL_ADMIN_PASSWORD_HASH", "\"$adminPasswordHash\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        viewBinding = false
        buildConfig = true
    }
}

dependencies {
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("com.google.android.material:material:1.12.0")
    implementation("androidx.constraintlayout:constraintlayout:2.2.0")
    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.fragment:fragment:1.8.5")
}
