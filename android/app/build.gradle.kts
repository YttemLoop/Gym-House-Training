import java.util.Base64

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}
android {
    namespace = "com.yttem.gymhousetraining"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.yttem.gymhousetraining"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
}
ksp { arg("room.schemaLocation", "$projectDir/schemas") }

val archivoEncodedAsset = layout.projectDirectory.file("src/main/font-assets/archivo-variable.ttf.base64")
val generatedArchivoResources = layout.buildDirectory.dir("generated/res/archivo")

val decodeArchivoFont by tasks.registering {
    inputs.file(archivoEncodedAsset)
    outputs.file(generatedArchivoResources.map { it.file("font/archivo_variable.ttf") })
    doLast {
        val output = generatedArchivoResources.get().file("font/archivo_variable.ttf").asFile
        output.parentFile.mkdirs()
        output.writeBytes(
            Base64.getMimeDecoder().decode(archivoEncodedAsset.asFile.readText().trim())
        )
    }
}

android.sourceSets.getByName("main").res.srcDir(generatedArchivoResources)
tasks.named("preBuild").configure { dependsOn(decodeArchivoFont) }

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    ksp(libs.androidx.room.compiler)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
