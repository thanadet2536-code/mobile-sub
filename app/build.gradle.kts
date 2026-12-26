plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.google.devtools.ksp)
}

val updateManifestUrl = providers.gradleProperty("MOBILESUB_UPDATE_MANIFEST_URL")
  .orElse(providers.environmentVariable("MOBILESUB_UPDATE_MANIFEST_URL"))
  .getOrElse("")
  .trim()
val releaseKeystore = providers.environmentVariable("MOBILESUB_KEYSTORE").orNull

android {
  namespace = "com.example"
  compileSdk { version = release(37) { minorApiLevel = 0 } }
  buildToolsVersion = "37.0.0"

  defaultConfig {
    applicationId = "com.thanadet.mobilesub"
    minSdk = 29
    targetSdk = 37
    versionCode = 2
    versionName = "0.1.1"
    val manifestUrlLiteral = updateManifestUrl.replace("\\", "\\\\").replace("\"", "\\\"")
      .replace("\n", "\\n").replace("\r", "\\r")
    buildConfigField("String", "UPDATE_MANIFEST_URL", "\"$manifestUrlLiteral\"")

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

    ndk {
      abiFilters.add("arm64-v8a")
    }
  }

  packaging {
    jniLibs {
      useLegacyPackaging = true
    }
  }

  signingConfigs {
    if (releaseKeystore != null) {
      create("release") {
        storeFile = file(releaseKeystore)
        storePassword = providers.environmentVariable("MOBILESUB_STORE_PASSWORD").get()
        keyAlias = providers.environmentVariable("MOBILESUB_KEY_ALIAS").get()
        keyPassword = providers.environmentVariable("MOBILESUB_KEY_PASSWORD").get()
      }
    }
  }

  buildTypes {
    release {
      isCrunchPngs = false
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (releaseKeystore != null) signingConfig = signingConfigs.getByName("release")
    }
    debug {
      applicationIdSuffix = ".test"
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  buildFeatures {
    compose = true
    buildConfig = true
  }
  testOptions {
    unitTests {
      isIncludeAndroidResources = true
      all { it.maxParallelForks = (Runtime.getRuntime().availableProcessors() / 4).coerceIn(1, 3) }
    }
  }
  dependenciesInfo {
    includeInApk = false
    includeInBundle = true
  }
}

// Some unused dependencies are commented out below instead of being removed.
// This makes it easy to add them back in the future if needed.
dependencies {
  implementation(platform(libs.androidx.compose.bom))
  // implementation(libs.accompanist.permissions)
  implementation(libs.androidx.activity.compose)
  // implementation(libs.androidx.camera.camera2)
  // implementation(libs.androidx.camera.core)
  // implementation(libs.androidx.camera.lifecycle)
  // implementation(libs.androidx.camera.view)
  implementation(libs.androidx.compose.material.icons.core)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.datastore.preferences)
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.lifecycle.viewmodel.compose)
  implementation("androidx.work:work-runtime-ktx:2.11.1")
  // implementation(libs.androidx.navigation.compose)
  implementation(libs.androidx.room.ktx)
  implementation(libs.androidx.room.runtime)
  // implementation(libs.coil.compose)
  implementation(libs.kotlinx.coroutines.android)
  implementation(libs.kotlinx.coroutines.core)
  // Task.await() for ML Kit APIs
  implementation(libs.kotlinx.coroutines.play.services)
  implementation(libs.okhttp)
  // implementation(libs.play.services.location)
  implementation(libs.mlkit.translate)
  implementation(libs.mlkit.language.id)
  implementation(libs.commons.compress)
  implementation(libs.sherpa.onnx)
  implementation("net.java.dev.jna:jna:5.18.1@aar")
  implementation("com.alphacephei:vosk-android:0.3.75@aar")
  testImplementation(libs.androidx.compose.ui.test.junit4)
  testImplementation(libs.androidx.core)
  testImplementation(libs.androidx.junit)
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)
  testImplementation(libs.robolectric)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.runner)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  debugImplementation(libs.androidx.compose.ui.tooling)
  "ksp"(libs.androidx.room.compiler)
}
