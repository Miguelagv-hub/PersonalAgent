plugins {

    alias(libs.plugins.android.application)
}

android {

    namespace = "com.example.personalagent"

    compileSdk = 36

    defaultConfig {

        applicationId = "com.example.personalagent"

        minSdk = 24

        targetSdk = 36

        versionCode = 1

        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {

        release {

            isMinifyEnabled = false

            proguardFiles(
                getDefaultProguardFile(
                    "proguard-android-optimize.txt"
                ),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {

        sourceCompatibility =
            JavaVersion.VERSION_11

        targetCompatibility =
            JavaVersion.VERSION_11

        isCoreLibraryDesugaringEnabled = true
    }
}

dependencies {

    // =====================================
    // 🔥 ANDROID BASE
    // =====================================

    implementation(libs.appcompat)

    implementation(libs.material)

    implementation(libs.activity)

    implementation(libs.constraintlayout)

    // =====================================
    // 📅 CALENDARIO
    // =====================================

    implementation(
        "com.github.prolificinteractive:material-calendarview:2.0.0"
    )

    // =====================================
    // 💾 GSON
    // =====================================

    implementation(
        "com.google.code.gson:gson:2.10.1"
    )

    // =====================================
    // 📈 GRÁFICAS
    // =====================================

    implementation(
        "com.github.PhilJay:MPAndroidChart:v3.1.0"
    )

    // =====================================
    // 🔥 LOTTIE
    // =====================================

    implementation(
        "com.airbnb.android:lottie:6.4.0"
    )

    // =====================================
    // 🔥 GLIDE GIFS
    // =====================================

    implementation(
        "com.github.bumptech.glide:glide:4.16.0"
    )

    annotationProcessor(
        "com.github.bumptech.glide:compiler:4.16.0"
    )

    // =====================================
    // 🔥 DESUGARING
    // =====================================

    coreLibraryDesugaring(
        "com.android.tools:desugar_jdk_libs:2.0.4"
    )

    // =====================================
    // 🧪 TESTS
    // =====================================

    testImplementation(libs.junit)

    androidTestImplementation(libs.ext.junit)

    androidTestImplementation(libs.espresso.core)
}