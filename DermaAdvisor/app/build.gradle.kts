plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.example.dermaadvisor"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.example.dermaadvisor"
        minSdk = 24
        targetSdk = 34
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    buildFeatures {
        viewBinding = true
    }
}

dependencies {

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("com.google.android.material:material:1.11.0")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("com.google.mlkit:vision-common:17.3.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    /// My Imports
    //SDP
    implementation ("com.intuit.sdp:sdp-android:1.1.0")
    //SSP
    //Retrofit
    implementation ("com.squareup.retrofit2:retrofit:2.9.0")
    implementation ("com.squareup.retrofit2:converter-gson:2.9.0") // if you want to use Gson for JSON parsing
    //Room DB
    implementation ("androidx.room:room-runtime:2.6.1")
    annotationProcessor ("androidx.room:room-compiler:2.6.1")
    implementation ("androidx.room:room-ktx:2.6.1")
    //Json object
    implementation("com.google.code.gson:gson:2.10.1")
    //Dexter Permission
    implementation ("com.karumi:dexter:6.2.3")
    //Picaso
    implementation ("com.squareup.picasso:picasso:2.71828")
    //Image cropping
    implementation("com.github.krokyze:ucropnedit:2.2.6-2")
    //part image
    implementation("com.squareup.okhttp3:okhttp:4.9.3")
    //Image dimention cropper
    implementation("com.vanniktech:android-image-cropper:4.5.0")
    //Lottie anim
    implementation ("com.airbnb.android:lottie:4.1.0")













}