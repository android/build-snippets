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
 * Investigating build issues involving the execution phase
 */
@CacheableTask
abstract class BetterTask : DefaultTask() {

  // Add this
  @get:Input abstract val ci: Property<Boolean>

  @get:Optional
  @get:Option(option = "yes", description = "")
  @get:Input
  abstract val yesOrNo: Property<String>

  @get:OutputFile abstract val output: RegularFileProperty

  @TaskAction fun action() {
    // Add this
    val isCi = ci.get()
    val yes = yesOrNo.getOrElse("false").toBoolean() xor isCi

    logger.quiet("CI: $isCi")
    logger.quiet("YES: $yes")

    val output = output.get().asFile
    output.writeText(yes.toString())
  }
}

tasks.register<BetterTask>("betterTask") {
  // Add this
  ci.set(providers.environmentVariable("CI").isPresent)
  output.set(layout.buildDirectory.file("bettertask"))
}

tasks.register("build") {
  dependsOn("betterTask")
}
