    import org.jetbrains.kotlin.gradle.dsl.JvmTarget

    plugins {
        alias(libs.plugins.kotlinMultiplatform)
        alias(libs.plugins.androidMultiplatformLibrary)
        alias(libs.plugins.composeMultiplatform)
        alias(libs.plugins.composeCompiler)
        // Infrastructure Plugins
        alias(libs.plugins.kotlinserialization)
        alias(libs.plugins.sqldelight)
    }

    kotlin {
        jvm()

        android {
            namespace = "com.aravinth.pharmacyerp.shared"
            compileSdk {
                version = release(37) {
                    minorApiLevel = 2
                }
            }
            minSdk = libs.versions.android.minSdk.get().toInt()

            compilerOptions {
                jvmTarget = JvmTarget.JVM_11
            }
            androidResources {
                enable = true
            }
            withHostTest {
                isIncludeAndroidResources = true
            }
            withDeviceTestBuilder {
                sourceSetTreeName = "test"
            }.configure {
                instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
            }
        }

        sourceSets {
            commonMain.dependencies {
                // UI & Lifecycle (Compose Multiplatform)
                implementation(libs.compose.runtime)
                implementation(libs.compose.foundation)
                implementation(libs.compose.material3)
                implementation(libs.compose.ui)
                implementation(libs.compose.components.resources)
                implementation(libs.compose.uiToolingPreview)
                implementation(libs.androidx.lifecycle.viewmodelCompose)
                implementation(libs.androidx.lifecycle.runtimeCompose)
                implementation("org.jetbrains.compose.material:material-icons-core:1.7.3")
                implementation("org.jetbrains.androidx.navigation:navigation-compose:2.10.0")
                // Architecture, Storage & Network Infrastructure
                implementation(libs.kotlinx.coroutines.core)
                implementation(libs.kotlinx.serialization.json)
                implementation(libs.koin.core)
                implementation(libs.sqldelight.coroutines)
                implementation(libs.ktor.client.core)
                implementation(libs.ktor.client.content.negotiation)
                implementation(libs.ktor.serialization.kotlinx.json)
                implementation(libs.kotlinx.datetime)
            }

            commonTest.dependencies {
                implementation(libs.kotlin.test)
            }

            androidMain.dependencies {
                implementation(libs.compose.uiToolingPreview)
                implementation(libs.compose.uiTooling)

                // Android Platform Drivers
                implementation(libs.sqldelight.driver.android)
                implementation(libs.ktor.client.okhttp)
                implementation(libs.koin.android)
            }

            getByName("androidDeviceTest").dependencies {
                implementation(libs.androidx.testRunner)
            }

            jvmMain.dependencies {
                // Desktop JVM Platform Drivers
                implementation(libs.kotlinx.coroutinesSwing)
                implementation(libs.sqldelight.driver.sqlite)
                implementation(libs.ktor.client.cio)
            }
        }
    }

    dependencies {
        androidRuntimeClasspath(libs.compose.uiTooling)
    }

    // SQLDelight Code Generation Configuration
    sqldelight {
        databases {
            create("PharmacyDatabase") {
                packageName.set("com.aravinth.pharmacyerp.database")
            }
        }
    }

    // Workaround for Kotlin Multiplatform setupLldbScript issue:
    // Disable LLDBInitTask because this project does not use Kotlin Native targets,
    // avoiding Gradle input validation errors for missing konanToolsDir.
    tasks.matching { it.name == "setupLldbScript" }.configureEach {
        enabled = false
    }