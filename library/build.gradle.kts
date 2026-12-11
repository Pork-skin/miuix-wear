plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "dev.roundwear.widgets"
    compileSdk = 36
    defaultConfig { minSdk = 33 }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    api("androidx.recyclerview:recyclerview:1.4.0")
    api("androidx.viewpager2:viewpager2:1.1.0")
    implementation("androidx.wear.compose:compose-material3:1.5.6")
    api("androidx.wear.compose:compose-material:1.5.6")
    api("androidx.wear.compose:compose-foundation:1.5.6")
    api("androidx.compose.foundation:foundation:1.10.1")
}
