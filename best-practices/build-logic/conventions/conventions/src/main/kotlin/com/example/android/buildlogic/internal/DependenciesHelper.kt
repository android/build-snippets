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

import org.gradle.api.Project
import org.gradle.api.artifacts.Dependency
import org.gradle.api.artifacts.MinimalExternalModuleDependency
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.api.artifacts.dsl.DependencyHandler
import org.gradle.api.provider.Provider
import org.gradle.api.provider.ProviderConvertible

/**
 * When adding dependencies unconditionally via plugins, it's good practice to configure the
 * Dependency Analysis Gradle Plugin to not warn on issues relating to those dependencies, since
 * they are not generally actionable by product engineers (non-build engineers).
 */
internal class DependenciesHelper(
  private val dependencies: DependencyHandler,
  private val libs: VersionCatalog,
) {

  constructor(
    project: Project
  ) : this(
    dependencies = project.dependencies,
    libs = project.extensions.getByType(VersionCatalogsExtension::class.java).named("libs"),
  )

  fun platform(
    dependencyProvider: Provider<MinimalExternalModuleDependency>
  ): Provider<MinimalExternalModuleDependency> {
    return dependencies.platform(dependencyProvider)
  }

  fun add(
    configurationName: String,
    dependencyProvider: Provider<MinimalExternalModuleDependency>,
  ): Dependency? {
    return dependencies.add(configurationName, dependencyProvider)
  }

  fun add(
    configurationName: String,
    dependencyProviderConvertible: ProviderConvertible<MinimalExternalModuleDependency>,
  ): Dependency? {
    return dependencies.add(configurationName, dependencyProviderConvertible)
  }

  /** Equivalent to `libs.$name`. */
  fun libs(name: String): Provider<MinimalExternalModuleDependency> {
    return libs.findLibrary(name).get()
  }
}
