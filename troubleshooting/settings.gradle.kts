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

/*
 * Experiment with content filtering with multiple repositories
 */
pluginManagement {
  repositories {
    exclusiveContent {
      forRepository {
        google()
      }
      filter {
        includeGroupByRegex("androidx.*")
        includeGroupByRegex("com.android.*")
        includeGroup("com.google.gms")
      }
    }

    // Fallback repositories
    mavenCentral()
    gradlePluginPortal()
  }
}


rootProject.name = "troubleshooting"

dependencyResolutionManagement {
  repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
  repositories {
    exclusiveContent {
      forRepository {
        google()
      }
      filter {
        includeGroupByRegex("androidx.*")
        includeGroupByRegex("com.android.*")
        includeGroup("com.google.gms")
      }
    }

    // Fallback repositories
    mavenCentral()
  }
  versionCatalogs {
    create("libs") {
      from(files("../best-practices/gradle/libs.versions.toml"))
    }
  }
}

include(":debug-dependency-resolution-errors")
include(":optimize-your-build")
include(":global-consistent-resolution:consumer")
include(":global-consistent-resolution:platform")
include(":troubleshoot-the-android-gradle-plugin")
include(":troubleshoot-the-android-gradle-plugin-better-task")
include(":troubleshoot-the-android-gradle-plugin-matching-fallbacks")

/*
 * Fix the metadata locally with a component metadata rule
 */
// [START android_build_dependency_resolution_errors_component_metadata_rule]
@CacheableRule
abstract class SomeLibraryRule : ComponentMetadataRule {

  override fun execute(context: ComponentMetadataContext) {
    context.details.allVariants {
      withDependencies {
        removeAll { it.group == "com.example.imgtools" && it.name == "native" }
      }
    }
  }
}

dependencyResolutionManagement {
  components {
    withModule<SomeLibraryRule>("com.android.tools.build:gradle-api")
  }
}
// [END android_build_dependency_resolution_errors_component_metadata_rule]
