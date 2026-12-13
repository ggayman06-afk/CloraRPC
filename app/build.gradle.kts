plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// The official Discord Social SDK is downloaded by the developer from the Developer Portal.
// Without it the app still builds, in local preview mode (nothing is sent to Discord).
val hasDiscordSdk = file("libs/discord_partner_sdk.aar").exists()

android {
    namespace = "com.clora.rpc"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.clora.rpc"
        minSdk = 24 // Android 7.0, the Social SDK minimum
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
        if (hasDiscordSdk) {
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a") }
            externalNativeBuild {
                cmake {
                    arguments += "-DANDROID_STL=c++_shared"
                    cppFlags += "-std=c++17"
                }
            }
        }
    }

    if (hasDiscordSdk) {
        ndkVersion = "27.2.12479018"
        externalNativeBuild { cmake { path = file("src/sdk/cpp/CMakeLists.txt"); version = "3.22.1" } }
    }

    sourceSets["main"].java.srcDir(if (hasDiscordSdk) "src/sdk/java" else "src/nosdk/java")

    buildFeatures {
        compose = true
        prefab = hasDiscordSdk
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildTypes {
        release { isMinifyEnabled = false }
    }
}

dependencies {
    if (hasDiscordSdk) implementation(files("libs/discord_partner_sdk.aar"))

    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("io.coil-kt:coil-compose:2.7.0")

    testImplementation("junit:junit:4.13.2")
}
