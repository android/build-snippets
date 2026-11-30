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

package com.example.android.buildlogic.extension

import com.example.android.buildlogic.internal.DependenciesHelper
import com.example.android.buildlogic.internal.Plugins
import javax.inject.Inject
import org.gradle.api.Project
import org.gradle.api.provider.Property

@Suppress("unused") // deliberate API
abstract class BestPracticesExtension @Inject constructor(
  private val project: Project,
) {

  private val dependenciesHelper = DependenciesHelper(project)
  private val compose = project.objects.property(Boolean::class.java)
  private val hilt = project.objects.property(Boolean::class.java)

  fun compose() {
    compose.lock()

    project.pluginManager.apply(Plugins.COMPOSE)

    dependenciesHelper.run {
      add("api", platform(libs("androidx.compose.bom")))
      add("api", libs("androidx.compose.foundation.layout"))
      add("api", libs("androidx.compose.material3"))
      add("api", libs("androidx.compose.runtime"))
      add("api", libs("androidx.compose.ui"))

      add("debugImplementation", libs("androidx.compose.ui.tooling"))
      add("debugRuntimeOnly", libs("androidx.compose.ui.test.manifest"))
    }
  }

  // TODO: consider adding a check to ensure this isn't called in a JVM lib module
  fun hilt() {
    hilt.lock()

    project.pluginManager.run {
      apply(Plugins.HILT)
      apply(Plugins.KSP)
    }

    dependenciesHelper.run {
      add("implementation", libs("dagger.dagger"))
      add("implementation", libs("dagger.hilt.android"))
      add("implementation", libs("dagger.hilt.core"))
      add("implementation", libs("javax.inject"))
      add("ksp", libs("dagger.hilt.android.compiler"))
    }
  }

  /** Ensure we only configure this value once. */
  private fun Property<Boolean>.lock() {
    set(true)
    disallowChanges()
  }

  internal companion object {
    fun create(project: Project): BestPracticesExtension {
      return project.extensions.create(
        "bestPractices",
        BestPracticesExtension::class.java,
        project,
      )
    }
  }
}
