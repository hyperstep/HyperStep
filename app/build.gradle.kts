/*
 * 此文件已被修改（This file has been modified）。
 * 原始项目：NeXtep — Copyright 2026 lujinxin（依据 Apache License 2.0 发布）。
 * HyperStep 移植版在此基础上针对 HyperOS（1 ~ 4）做了适配；未注明具体改动内容。
 */
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "io.github.mm98573.hyperstep"
    compileSdk = 35

    defaultConfig {
        applicationId = "io.github.mm98573.hyperstep"
        // HyperStep 仅支持 Android 14（API 34）及以上；不向下兼容更早版本。
        minSdk = 34
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    // The framework provides this API at runtime; it must never be packaged in the APK.
    compileOnly("io.github.libxposed:api:102.0.0")

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    implementation("androidx.viewpager:viewpager:1.0.0")
    implementation("cn.6tail:lunar:1.7.7")
    testImplementation("junit:junit:4.13.2")
}
