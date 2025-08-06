// app/build.gradle.kts

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") // Kotlin Compose plugin
    id("com.google.devtools.ksp") // OSTAVI OVO KAO id("com.google.devtools.ksp")
}

android {
    namespace = "com.example.zavrsnimobilne"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.zavrsnimobilne"
        minSdk = 24
        targetSdk = 35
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.6.1"
    }
}

dependencies {

    // ANDROIDX CORE & COMPOSE
    implementation(libs.androidx.core.ktx)
    // implementation(libs.androidx.lifecycle.runtime.ktx) // Ovo je starija verzija, dodajemo novu ispod
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)


    // DODATNE COMPOSE BIBLIOTEKE
    implementation("androidx.compose.runtime:runtime-livedata") // Može ostati, ali nije primarno za Flow-based UI

    // Lottie
    implementation("com.airbnb.android:lottie-compose:6.2.0")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // RETROFIT & OKHTTP
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // GSON
    implementation("com.google.code.gson:gson:2.10.1")

    // LIFECYCLE VIEWMODELS - AŽURIRANE I DODATE
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.6.2") // Ažurirano na 2.6.2
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2") // Ažurirano na 2.6.2
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.6.2") // Ažurirano na 2.6.2
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2") // <-- DODATO: Neophodno za collectAsState i Flow
    implementation("androidx.lifecycle:lifecycle-viewmodel-savedstate:2.6.2") // <-- DODATO: Neophodno za SavedStateHandle

    // KOTLIN COROUTINES - DODATO
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3") // Ili novija stabilna verzija
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3") // Ili novija stabilna verzija


    implementation("com.patrykandpatrick.vico:core:1.14.0")
    implementation("com.patrykandpatrick.vico:compose:1.14.0")
    implementation("com.patrykandpatrick.vico:compose-m3:1.14.0")


    // ROOM components
    val room_version = "2.6.1"
    implementation("androidx.room:room-runtime:$room_version")
    ksp("androidx.room:room-compiler:$room_version")
    implementation("androidx.room:room-ktx:$room_version")

    implementation("androidx.compose.material:material-icons-extended:1.6.8")

    implementation ("com.google.android.material:material:1.9.0")



    // TEST ZAVISNOSTI
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}