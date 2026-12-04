plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.devtools.ksp") version "2.2.10-2.0.2"
}

// URL del backend. Por defecto loopback + adb reverse.
// Variante LAN: gradlew assembleDebug -PbaseUrl=http://192.168.18.27:3000/
val baseUrl = (project.findProperty("baseUrl") as String?) ?: "https://crocanti-ml-eta-pbi-api-backend.onrender.com/"
// Solo se considera red local cuando la URL es HTTP y no es loopback.
// Render usa HTTPS público: no debe pedir ACCESS_LOCAL_NETWORK.
val usaRedLocal = baseUrl.startsWith("http://", ignoreCase = true) &&
    !baseUrl.contains("127.0.0.1") &&
    !baseUrl.contains("localhost")

android {
    namespace = "com.example.crocanti_chiken_s5"
    compileSdk = 37

    defaultConfig {
        applicationId = "com.example.crocanti_chiken_s5"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
        buildConfigField("boolean", "RED_LOCAL", usaRedLocal.toString())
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
    // Compose BOM & Core UI
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // ViewModel Compose & Lifecycle
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")

    // Room Database
    implementation("androidx.room:room-runtime:2.7.0")
    implementation("androidx.room:room-ktx:2.7.0")
    ksp("androidx.room:room-compiler:2.7.0")

    // WorkManager KTX (Sincronización Offline)
    implementation("androidx.work:work-runtime-ktx:2.9.1")

    // Retrofit & Gson Converter (API REST)
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // DataStore Preferences (Sesión Segura)
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // Material 3 Window Size Class (Diseño Responsive)
    implementation("androidx.compose.material3:material3-window-size-class")

    // Coil para la carga de imágenes
    implementation("io.coil-kt:coil-compose:2.6.0")

    // Testing
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
