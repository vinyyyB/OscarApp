plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "br.ufpr.oscarapp"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "br.ufpr.oscarapp"
        minSdk = 29
        targetSdk = 29
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
// Retrofit + Gson (aulas a32 a a35)
        implementation("com.squareup.retrofit2:retrofit:2.9.0")
        implementation("com.squareup.retrofit2:converter-gson:2.9.0")
// Picasso para carregar imagens por URL (aula a33)
        implementation("com.squareup.picasso:picasso:2.8")
// lifecycleScope e corrotinas (aulas a26 a a31)
        implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
// RecyclerView (aula a18)
        implementation("androidx.recyclerview:recyclerview:1.3.2")
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}