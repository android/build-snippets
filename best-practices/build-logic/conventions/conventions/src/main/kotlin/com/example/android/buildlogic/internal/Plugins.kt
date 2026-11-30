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

package com.example.android.buildlogic.internal

internal object Plugins {
  const val ANDROID_APP = "com.android.application"
  const val ANDROID_LIB = "com.android.library"
  const val COMPOSE = "org.jetbrains.kotlin.plugin.compose"
  const val FOOJAY_RESOLVER_CONVENTION = "org.gradle.toolchains.foojay-resolver-convention"
  const val HILT = "com.google.dagger.hilt.android"
  const val KOTLIN_JVM = "org.jetbrains.kotlin.jvm"
  const val KSP = "com.google.devtools.ksp"
}
