plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.projectmika.purrtts"
    compileSdk = 35
    // ✨ NDK PIN (v2.8.0 scarf: std::__ndk1::__hash_memory) ✨ — the gradle JNI link and the
    // workflow's ggml prebuild MUST compile/link against the SAME NDK. Unpinned, AGP resolved
    // 27.0.12077973 for the app while CI's prebuild used $ANDROID_NDK_LATEST_HOME — libc++
    // symbol drift between toolchains left `__hash_memory` undefined at link time.
    ndkVersion = "27.0.12077973"

    defaultConfig {
        applicationId = "com.projectmika.purrtts"
        minSdk = 26
        targetSdk = 35
        versionCode = 70
        versionName = "2.11.01"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += listOf("arm64-v8a", "x86_64")
        }

        if (file("src/main/cpp/third_party/llama.cpp/CMakeLists.txt").exists()) {
            externalNativeBuild {
                cmake {
                    arguments += listOf("-DANDROID_STL=c++_shared")
                    cppFlags += "-std=c++17 -O3"
                }
            }
        }
    }

    if (file("src/main/cpp/third_party/llama.cpp/CMakeLists.txt").exists()) {
        externalNativeBuild {
            cmake {
                path = file("src/main/cpp/CMakeLists.txt")
                version = "3.22.1"
            }
        }
    }

    signingConfigs {
        create("release") {
            val ksFile = rootProject.file("release.keystore")
            if (ksFile.exists()) {
                storeFile = ksFile
                storePassword = System.getenv("KEYSTORE_PASS") ?: "purrtts"
                keyAlias = System.getenv("KEY_ALIAS") ?: "purrtts"
                keyPassword = System.getenv("KEY_PASS") ?: "purrtts"
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (rootProject.file("release.keystore").exists()) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        debug {
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        disable += listOf("NullSafeMutableLiveData")
        checkReleaseBuilds = false
        abortOnError = false
    }

    packaging {
        jniLibs {
            // Keep .so libraries uncompressed/aligned for LiteRT & sherpa-onnx JNI
            useLegacyPackaging = true
            pickFirsts += listOf(
                "lib/arm64-v8a/libc++_shared.so",
                "lib/x86_64/libc++_shared.so",
                "lib/arm64-v8a/libonnxruntime.so",
                "lib/x86_64/libonnxruntime.so"
            )
        }
        resources {
            excludes += listOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "META-INF/DEPENDENCIES"
            )
        }
    }

    androidResources {
        // Prevent compression of neural bundles if bundled directly in assets
        noCompress += listOf("litertlm", "tflite", "onnx", "ort", "bin", "gguf", "npy", "json")
    }
}

dependencies {
    // Unified ONNX Runtime v1.31.1 declared BEFORE libs/*.aar so sherpa-onnx,
    // OnnxRuntimeEngine (Soprano/Chatterbox/NeuTTS-2E), and LunaVox (Qwen3-TTS)
    // share one ABI-compatible libonnxruntime.so cleanly.
    implementation(libs.onnxruntime.android)
    implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar", "*.aar"))))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.okhttp)
    implementation(libs.commons.compress)
    implementation(libs.pdfbox.android)

    // Primary Hardware-Accelerated Runtime: Google AI Edge LiteRT-LM / MediaPipe Tasks Audio
    implementation(libs.mediapipe.tasks.audio)
    implementation(libs.litert)
    implementation(libs.litert.gpu)
    implementation(libs.litertlm.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
