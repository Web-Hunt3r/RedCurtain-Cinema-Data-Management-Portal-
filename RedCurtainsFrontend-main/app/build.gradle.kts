plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    
    // Add the Google services Gradle plugin
    id("com.google.gms.google-services")
    
    // Add Firebase Crashlytics plugin
    id("com.google.firebase.crashlytics")
    
    // Add Firebase App Distribution plugin
    id("com.google.firebase.appdistribution")
}

android {
    namespace = "com.example.redcurtains"
    compileSdk = 36

    signingConfigs {
        create("release") {
            storeFile = file("../redcurtains-keystore.jks")
            storePassword = "redcurtains123"
            keyAlias = "redcurtains_key"
            keyPassword = "redcurtains123"
        }
    }

    defaultConfig {
        applicationId = "com.example.redcurtains"
        minSdk = 24
        targetSdk = 36
        versionCode = 3
        versionName = "1.4"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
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
}

dependencies {
    // Import the Firebase BoM
    implementation(platform("com.google.firebase:firebase-bom:34.0.0"))

    // Note: Firebase App Distribution is a Gradle plugin, not a runtime dependency
    
    // Add Firebase Analytics for app insights
    implementation("com.google.firebase:firebase-analytics")
    
    // Add Firebase Crashlytics for crash reporting
    implementation("com.google.firebase:firebase-crashlytics")

    // AndroidX Core Libraries
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    
    // Networking Dependencies
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    
    // JSON Processing
    implementation("com.google.code.gson:gson:2.10.1")
    
    // Coroutines for async operations
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    
    // Lifecycle components for ViewModel and LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    
    // Activity KTX for viewModels()
    implementation("androidx.activity:activity-ktx:1.8.2")
    
    // Google Play Services Auth (for Google Sign-In)
    implementation("com.google.android.gms:play-services-auth:20.7.0")
    
    // Testing Dependencies
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}

// Firebase App Distribution configuration
firebaseAppDistribution {
    artifactType = "APK"
    releaseNotesFile = "release_notes.txt"
    groups = "testers"
}