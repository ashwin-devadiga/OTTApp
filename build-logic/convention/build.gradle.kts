plugins {
    `kotlin-dsl`
}

group = "com.example.ottapp.buildlogic"

kotlin {
    jvmToolchain(17)
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

dependencies {
    compileOnly(libs.android.gradlePlugin)
    compileOnly(libs.kotlin.gradlePlugin)
    compileOnly(libs.compose.gradlePlugin)
}

gradlePlugin {
    plugins {
        register("ottappKmpLibrary") {
            id = "ottapp.kmp.library"
            implementationClass = "com.example.ottapp.convention.OttappKmpLibraryConventionPlugin"
        }
        register("ottappComposeMultiplatform") {
            id = "ottapp.compose.multiplatform"
            implementationClass = "com.example.ottapp.convention.OttappComposeMultiplatformConventionPlugin"
        }
        register("ottappAndroidApplication") {
            id = "ottapp.android.application"
            implementationClass = "com.example.ottapp.convention.OttappAndroidApplicationConventionPlugin"
        }
    }
}
