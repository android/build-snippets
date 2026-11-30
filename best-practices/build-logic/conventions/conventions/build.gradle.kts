/*
 * Copyright 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
  alias(libs.plugins.kotlin.jvm)
  id("java-gradle-plugin")
}

group = "best-practices.build-logic"

gradlePlugin {
  plugins {
    register("best-practices.settings") {
      implementationClass = "com.example.android.buildlogic.conventions.SettingsConventionPlugin"
    }
    register("best-practices.root") {
      implementationClass = "com.example.android.buildlogic.conventions.RootConventionPlugin"
    }

    /*
     * Android
     */

    register("best-practices.android.app") {
      implementationClass = "com.example.android.buildlogic.conventions.AndroidAppConventionPlugin"
    }
    register("best-practices.android.lib") {
      implementationClass = "com.example.android.buildlogic.conventions.AndroidLibConventionPlugin"
    }

    /*
     * JVM.
     */

    register("best-practices.jvm.lib") {
      implementationClass = "com.example.android.buildlogic.conventions.JvmLibConventionPlugin"
    }
  }
}

// nb: Gradle 9.5.x does not support JDK 25
java {
  sourceCompatibility = JavaVersion.VERSION_21
  targetCompatibility = JavaVersion.VERSION_21
}

kotlin {
  compilerOptions {
    jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21
  }
}

tasks {
  validatePlugins {
    enableStricterValidation = true
  }
}

dependencies {
  implementation(libs.agp)
  implementation(libs.compose.compiler.gradle.plugin)
  implementation(libs.dagger.hilt.android.gradle.plugin)
  implementation(libs.foojay.gradle.plugin)
  implementation(libs.kotlin.gradle.plugin)
  implementation(libs.ksp.gradle.plugin)
}
