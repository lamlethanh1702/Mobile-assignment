plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.myapplication"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.myapplication"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        // build type DEBUG
        getByName("debug") {
            // cho BuildConfig.DEBUG, BuildConfig.NEWS_API_KEY, BuildConfig.YT_API_KEY dùng trong khi dev
            buildConfigField(
                "String",
                "NEWS_API_KEY",
                "\"ee4c6c5c427c42768cd71ac7333b7371\""
            )

            // 🔑 YouTube Data API key (debug)
            buildConfigField(
                "String",
                "YT_API_KEY",
                "\"AIzaSyCFuxkX5SMTqqym9Sxh9KbuJytVPJvevS8\""
            )
        }

        // build type RELEASE
        getByName("release") {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )

            buildConfigField(
                "String",
                "NEWS_API_KEY",
                "\"ee4c6c5c427c42768cd71ac7333b7371\""
            )

            // 🔑 YouTube Data API key (release) – có thể dùng key khác nếu muốn
            buildConfigField(
                "String",
                "YT_API_KEY",
                "\"AIzaSyCFuxkX5SMTqqym9Sxh9KbuJytVPJvevS8\""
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
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Retrofit + Gson
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")

    // OkHttp logging (giúp log request/response khi debug API)
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Glide (load thumbnail YouTube)
    implementation("com.github.bumptech.glide:glide:4.16.0")
    implementation("com.pierfrancescosoffritti.androidyoutubeplayer:core:13.0.0")
}
