plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

import java.io.FileInputStream
import java.util.Properties

// release 签名配置：keystore.properties（本地文件，不入库）
val keystorePropsFile = rootProject.file("keystore.properties")
val keystoreProps = Properties().apply {
    if (keystorePropsFile.exists()) {
        FileInputStream(keystorePropsFile).use { load(it) }
    }
}

android {
    namespace = "io.github.linwinfan.openbox"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.linwinfan.openbox"
        minSdk = 24
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"

        // Google AdMob 配置：gradle.properties 中设置真实 ID；未配置时用官方测试 ID
        val admobAppId = (project.findProperty("admobAppId") ?: "ca-app-pub-3940256099942544~3347511713").toString()
        manifestPlaceholders["admobAppId"] = admobAppId

        // 商店索引地址：在 gradle.properties 的 storeJsonUrl 配置
        buildConfigField(
            "String",
            "STORE_JSON_URL",
            "\"${(project.findProperty("storeJsonUrl") ?: "").toString()}\"",
        )
        buildConfigField(
            "String",
            "ADMOB_BANNER_UNIT_ID",
            "\"${(project.findProperty("admobBannerUnitId") ?: "ca-app-pub-3940256099942544/6300978111").toString()}\"",
        )
    }

    signingConfigs {
        create("release") {
            if (keystorePropsFile.exists()) {
                storeFile = file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    // BOM 2025.06 与 AGP 8.13 / compileSdk 36 兼容（2026.12 的 ui 1.13 需要 AGP 9.1+）
    implementation(platform("androidx.compose:compose-bom:2025.06.00"))
    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")
    // 图标加载
    implementation("io.coil-kt:coil-compose:2.7.0")
    // 索引拉取与 APK 下载
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    // Google AdMob 广告 SDK
    implementation("com.google.android.gms:play-services-ads:24.9.0")
}
