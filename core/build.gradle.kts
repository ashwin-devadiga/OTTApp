plugins {
    alias(libs.plugins.ottapp.kmp.library)
}

kotlin {
    android {
        namespace = "com.example.ottapp.core"
    }
    sourceSets {
        commonMain.dependencies {
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.koin.core)
        }
    }
}
