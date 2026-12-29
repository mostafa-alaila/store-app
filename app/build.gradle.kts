plugins {
    alias(libs.plugins.android.application)
}

// عنوان السيرفر يُقرأ من ملف gradle.properties
val storeBaseUrl = providers.gradleProperty("STORE_BASE_URL").get()

android {
    namespace = "com.example.store"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.store"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "2.0"
        buildConfigField("String", "BASE_URL", "\"$storeBaseUrl\"")
    }

    buildFeatures {
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.recyclerview)
    implementation(libs.swiperefreshlayout)
    implementation(libs.glide)
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    testImplementation(libs.junit)
}
