plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.dhyana.mytrace"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dhyana.mytrace"
        minSdk = 24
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
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.material)
    
    // HTTP client and JSON parsing
    implementation(libs.okhttp)
    implementation(libs.gson)
    
    // Tianditu Map SDK - Note: This is a placeholder dependency
    // In a real project, you would need to add the actual Tianditu SDK
    // implementation 'com.tianditu:android-map:1.0.0'
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
