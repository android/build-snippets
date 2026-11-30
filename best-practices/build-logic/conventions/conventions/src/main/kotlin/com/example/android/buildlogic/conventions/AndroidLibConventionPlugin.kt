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

import com.android.build.api.dsl.LibraryExtension
import com.android.build.api.variant.LibraryAndroidComponentsExtension
import com.example.android.buildlogic.internal.BasePlugin
import com.example.android.buildlogic.internal.DependenciesHelper
import com.example.android.buildlogic.internal.Plugins
import com.example.android.buildlogic.internal.android.CommonConfiguration
import org.gradle.api.Plugin
import org.gradle.api.Project

/**
 * ```
 * plugins {
 *   id("best-practices.android.lib")
 * }
 * ```
 */
@Suppress("unused")
abstract class AndroidLibConventionPlugin : Plugin<Project> {
  override fun apply(target: Project): Unit = target.run {
    pluginManager.run {
      apply(Plugins.ANDROID_LIB)
    }
    BasePlugin(this).configure()

    configureAndroid()
    configureDependencies()
  }

  private fun Project.configureAndroid() {
    extensions.configure(LibraryExtension::class.java) { android ->
      with(android) {
        CommonConfiguration(android).configure()

        testBuildType = "release"

        defaultConfig {
          consumerProguardFiles("consumer-rules.pro")
        }
      }
    }

    extensions.configure(LibraryAndroidComponentsExtension::class.java) { androidComponents ->
      val selector = androidComponents.selector().withBuildType("debug")
      androidComponents.beforeVariants(selector) { builder ->
        builder.enable = false
      }
    }
  }

  private fun Project.configureDependencies() {
    DependenciesHelper(this).run {
      add("testImplementation", libs("junit4"))
    }
  }
}
