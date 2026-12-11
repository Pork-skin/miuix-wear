import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.roundwear.demo"
    compileSdk = 36

    defaultConfig {
        applicationId = "dev.roundwear.demo"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = project.version.toString()
    }

    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
    }
}

dependencies {
    implementation(project(":miuix-wear"))
    implementation("androidx.activity:activity-compose:1.12.0")
}
