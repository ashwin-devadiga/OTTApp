package com.example.ottapp.convention

import com.android.build.api.dsl.KotlinMultiplatformAndroidLibraryExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.getByType
import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension

class OttappKmpLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            with(pluginManager) {
                apply("org.jetbrains.kotlin.multiplatform")
                apply("com.android.kotlin.multiplatform.library")
            }

            val libs = extensions.getByType<VersionCatalogsExtension>().named("libs")
            val compileSdk = libs.findVersion("android-compileSdk").get().requiredVersion.toInt()
            val compileSdkMinor = libs.findVersion("android-compileSdkMinor").get().requiredVersion.toInt()
            val minSdk = libs.findVersion("android-minSdk").get().requiredVersion.toInt()

            extensions.configure<KotlinMultiplatformExtension> {
                iosArm64()
                iosSimulatorArm64()
                jvm {
                    compilerOptions {
                        jvmTarget.set(JvmTarget.JVM_11)
                    }
                }
                js {
                    browser()
                }
                @OptIn(ExperimentalWasmDsl::class)
                wasmJs {
                    browser()
                }

                extensions.configure<KotlinMultiplatformAndroidLibraryExtension> {
                    compileSdk {
                        version = release(compileSdk) {
                            minorApiLevel = compileSdkMinor
                        }
                    }
                    this.minSdk = minSdk
                    androidResources {
                        enable = true
                    }
                    withHostTest {
                        isIncludeAndroidResources = true
                    }
                }

                sourceSets.commonTest.dependencies {
                    implementation(libs.findLibrary("kotlin-test").get())
                }
            }
        }
    }
}
