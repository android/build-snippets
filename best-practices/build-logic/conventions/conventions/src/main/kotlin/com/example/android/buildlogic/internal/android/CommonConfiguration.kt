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

package com.example.android.buildlogic.internal.android

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion

// [START android_build_large_projects_common_configuration]
internal class CommonConfiguration(
  private val commonExtension: CommonExtension,
) {

  fun configure(): Unit = commonExtension.run {
    compileSdk {
      version = release(36) {
        minorApiLevel = 1
      }
    }

    defaultConfig.run {
      minSdk = 24
    }

    compileOptions.run {
      sourceCompatibility = JavaVersion.VERSION_11
      targetCompatibility = JavaVersion.VERSION_11
    }
  }
}
// [END android_build_large_projects_common_configuration]
