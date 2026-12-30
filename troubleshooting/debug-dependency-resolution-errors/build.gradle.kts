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

import com.android.build.api.variant.HasUnitTest

plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "com.android.example.build.troubleshooting"
  compileSdk {
    version = release(36) {
      minorApiLevel = 1
    }
  }
}

/*
 * Fix the metadata locally with an exclude
 */
dependencies {
  implementation(libs.some.library) {
    exclude(group = "com.example.imgtools", module = "native")
  }
}

/*
 * Exclude transitive dependencies from test configurations
 */
androidComponents {
  onVariants(selector().all()) { variant ->
    val testComponent = (variant as HasUnitTest).unitTest
    testComponent?.compileConfiguration?.exclude(group = "com.jakewharton.threetenabp", module = "threetenabp")
    testComponent?.runtimeConfiguration?.exclude(group = "com.jakewharton.threetenabp", module = "threetenabp")
  }
}

/*
 * Exclude dependencies from any configuration
 */
// [START android_build_dependency_resolution_errors_exclude_any_configuration]
androidComponents {
  onVariants(selector().all()) { variant ->
    variant.compileConfiguration.exclude(group = "junit", module = "junit")
    variant.runtimeConfiguration.exclude(group = "junit", module = "junit")
  }
}
// [END android_build_dependency_resolution_errors_exclude_any_configuration]

/*
 * Fail the build when a forbidden dependency is present
 */
// [START android_build_dependency_resolution_errors_reject_forbidden_dependency]
dependencies {
  constraints {
    api("junit:junit") {
      version {
        rejectAll()
      }
    }
  }
}
// [END android_build_dependency_resolution_errors_reject_forbidden_dependency]

/*
 * Consistent resolution within a module
 */
// [START android_build_dependency_resolution_errors_consistent_within_module]
androidComponents {
  onVariants(selector().all()) { variant ->
    variant.compileConfiguration.shouldResolveConsistentlyWith(variant.runtimeConfiguration)
  }
}
// [END android_build_dependency_resolution_errors_consistent_within_module]
