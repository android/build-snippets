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

import com.android.build.api.variant.VariantOutputConfiguration.OutputType

plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "com.android.example.build.troubleshooting"
  compileSdk {
    version = release(36) {
      minorApiLevel = 1
    }
  }
}

// [START android_build_optimize_your_build_locale_filters]
androidComponents {
  onVariants(selector().withBuildType("debug")) { debug ->
    debug.androidResources.localeFilters.addAll("fr")
  }
}
// [END android_build_optimize_your_build_locale_filters]

/*
 * Use static build config values with your debug build
 */
androidComponents {
  // Use a filter to apply onVariants() to a subset of the variants.
  onVariants(selector().withBuildType("release")) { variant ->
    // Because an app module can have multiple outputs when using multi-APK, versionCode
    // is only available on the variant output.
    // Gather the output when we are in single mode and there is no multi-APK.
    val mainOutput = variant.outputs.single { it.outputType == OutputType.SINGLE }

    // Create the version code generating task.
    val versionCodeTask = project.tasks.register("computeVersionCodeFor${variant.name}", VersionCodeTask::class.java) {
      outputFile.set(project.layout.buildDirectory.file("versionCode${variant.name}.txt"))
    }

    // Wire the version code from the task output.
    // map will create a lazy Provider that:
    // 1. Runs just before the consumer(s), ensuring that the producer (VersionCodeTask) has run
    //    and therefore the file is created.
    // 2. Contains task dependency information so that the consumer(s) run after the producer.
    mainOutput.versionCode.set(versionCodeTask.flatMap { it.outputFile.map { it.asFile.readText().toInt() } })
  }
}

abstract class VersionCodeTask : DefaultTask() {

  @get:OutputFile
  abstract val outputFile: RegularFileProperty

  @TaskAction
  fun action() {
    outputFile.get().asFile.writeText("1")
  }
}

/*
 * Disable PNG crunching
 */
android {
  buildTypes {
    getByName("release") {
      // Disables PNG crunching for the "release" build type.
      isCrunchPngs = false
    }
  }
}

/*
 * Use non-transitive R classes
 */
// [START android_build_optimize_your_build_resource_prefix]
android {
  resourcePrefix = "unique_name_for_module_"
}
// [END android_build_optimize_your_build_resource_prefix]
