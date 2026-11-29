import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.vfite.football"
    compileSdk = 36

    android.buildFeatures.buildConfig = true
    defaultConfig {
        applicationId = "com.vfite.football"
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
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        compileOptions {
            jvmTarget = JvmTarget.JVM_11.target
        }
    }
}

dependencies {
    implementation(project(":shared-domain"))

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.timber)

    implementation(libs.koin.android)

    implementation(libs.glide)

    implementation(libs.work.runtime.ktx)

    implementation(libs.material)
    testImplementation(libs.junit)
    testImplementation(libs.koin.test)
    testImplementation(libs.ktor.client.core)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}