//import com.android.build.api.variant.impl.KotlinJvmToolchain
//
//// Top-level build file where you can add configuration options common to all sub-projects/modules.
//plugins {
//    alias(libs.plugins.android.application) apply false
//    alias(libs.plugins.kotlin.android) apply false
//    alias(libs.plugins.kotlin.compose) apply false
//    alias(libs.plugins.google.gms.google.services) apply false
//    id("com.google.dagger.hilt.android") version "2.51" apply false
//    id("com.google.devtools.ksp") version "2.0.20-1.0.25" apply false
//}
//subprojects {
//    afterEvaluate {
//        if (plugins.hasPlugin("org.jetbrains.kotlin.jvm") ||
//            plugins.hasPlugin("org.jetbrains.kotlin.android") ||
//            plugins.hasPlugin("java")) {
//
//            extensions.configure<JavaToolchainSpec> {
//                languageVersion.set(JavaLanguageVersion.of(17))
//            }
//
//            extensions.findByName("kotlin")?.let {
//                (it as KotlinJvmToolchain).apply {
//                    jvmToolchain(17)
//                }
//            }
//        }
//    }
//}
//tasks.withType<JavaCompile>().configureEach {
//    options.release.set(17)
//}
// File: build.gradle.kts (the one next to settings.gradle.kts)
// File: build.gradle.kts (the one next to settings.gradle.kts)
// File: build.gradle.kts (root, next to settings.gradle.kts)
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.google.gms.google.services) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
}