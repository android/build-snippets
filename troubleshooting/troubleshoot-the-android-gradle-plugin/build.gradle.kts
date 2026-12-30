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

/*
 * "Could not determine the dependencies of task …"
 */
// [START android_build_troubleshoot_variant_matching_error]
android {
  flavorDimensions += "element"
  productFlavors { create("fire") { dimension = "element" } }
  buildTypes { create("staging") {} }
}
// [END android_build_troubleshoot_variant_matching_error]

/*
 * Investigating build issues involving the execution phase
 */
// [START android_build_troubleshoot_bad_task]
@CacheableTask
abstract class BadTask : DefaultTask() {

  @get:Optional
  @get:Option(option = "yes", description = "")
  @get:Input
  abstract val yesOrNo: Property<String>

  @get:OutputFile abstract val output: RegularFileProperty

  @TaskAction fun action() {
    val isCi = System.getenv("CI") != null
    val yes = yesOrNo.getOrElse("false").toBoolean() xor isCi

    logger.quiet("CI: $isCi")
    logger.quiet("YES: $yes")

    val output = output.get().asFile
    output.writeText(yes.toString())
  }
}

tasks.register<BadTask>("badTask") {
  output.set(layout.buildDirectory.file("badtask"))
}
// [END android_build_troubleshoot_bad_task]

abstract class MyJavaExecTask @Inject constructor(
  private val execOps: ExecOperations,
) : DefaultTask() {
  @get:Input abstract val user: Property<String>
  @get:Input abstract val port: Property<Int>

  @TaskAction fun action() {
    // shell out to system process (bash, etc.)
    // imagine this uses the `USER` environment variable
    execOps.exec { /* ... */ }

    // launch Java program
    // imagine this uses the `PORT` system property
    execOps.javaexec { /* ... */ }
  }
}

tasks.named("build") {
  dependsOn("badTask")
}

tasks.register<MyJavaExecTask>("javaExecTask") {
  user.set(providers.environmentVariable("USER"))
  port.set(providers.systemProperty("PORT").map { it.toInt() })
}
