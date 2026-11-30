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

package com.example.android.buildlogic.conventions

import com.android.build.api.dsl.ApplicationExtension
import com.example.android.buildlogic.internal.BasePlugin
import com.example.android.buildlogic.internal.Plugins
import com.example.android.buildlogic.internal.android.CommonConfiguration
import com.example.android.buildlogic.internal.environment.shouldMinify
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * ```
 * plugins {
 *   id("best-practices.android.app")
 * }
 * ```
 */
@Suppress("unused")
abstract class AndroidAppConventionPlugin : Plugin<Project> {
  override fun apply(target: Project): Unit = target.run {
    pluginManager.run {
      apply(Plugins.ANDROID_APP)
    }
    BasePlugin(this).configure()

    configureAndroid()
  }

  private fun Project.configureAndroid() {
    val shouldMinify = shouldMinify()

    extensions.configure(ApplicationExtension::class.java) { android ->
      with(android) {
        CommonConfiguration(android).configure()

        defaultConfig {
          targetSdk = 36
        }

        buildTypes {
          release {
            isMinifyEnabled = shouldMinify
            isShrinkResources = shouldMinify

            proguardFiles(
              getDefaultProguardFile("proguard-android-optimize.txt"),
              "proguard-rules.pro"
            )
          }

          debug {
            matchingFallbacks += "release"
          }
        }
      }
    }
  }
}
