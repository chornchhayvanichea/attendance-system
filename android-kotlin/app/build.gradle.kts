plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.chea.attendancesystem"
    compileSdk {
        version = release(37) {
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    defaultConfig {
        applicationId = "com.chea.attendancesystem"
        minSdk = 33
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

// Lifecycle
   implementation(libs.androidx.lifecycle.viewmodel.compose) // 2.11.1
   implementation(libs.androidx.lifecycle.runtime.compose)   // 2.11.1

   // Navigation
   implementation(libs.androidx.navigation.compose)           // 2.10.2

   // DataStore
   implementation(libs.androidx.datastore.preferences)        // 1.3.0

   // Compose
   implementation(libs.androidx.material.icons.extended)     // Compose BOM

   // Koin

   implementation(platform(libs.koin.bom))                   // 4.2.2
   implementation(libs.koin.android)
   implementation(libs.koin.compose)
   // Retrofit
   implementation(libs.retrofit)                             // 3.0.0
   implementation(libs.retrofit.gson)

   // OkHttp
   implementation(platform(libs.okhttp.bom))                 // 5.5.1
   implementation(libs.okhttp)
   implementation(libs.okhttp.logging)
}
