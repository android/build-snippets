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
  id("best-practices.android.app")
}

bestPractices {
  hilt()
}

android {
  namespace = "com.example.android.waterapp"

  defaultConfig {
    applicationId = "com.example.android.waterapp"
    versionCode = 1
    versionName = "1.0"
  }
}

dependencies {
  implementation(libs.androidx.lifecycle.viewmodel.savedstate)
  implementation(project(":analytics"))
  implementation(project(":app:app-common"))
  implementation(project(":water:water-core"))
}
