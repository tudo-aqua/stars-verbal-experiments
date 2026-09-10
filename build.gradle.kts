/*
 * Copyright 2026 The STARS VeRBAL Experiments Authors
 * SPDX-License-Identifier: Apache-2.0
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

plugins {
  kotlin("jvm") version "2.3.0"
  application
  id("com.diffplug.spotless") version "8.1.0"
}

group = "tools.aqua"

version = "1.0"

repositories { mavenCentral() }

dependencies {
  implementation("tools.aqua:stars-core")
  implementation("tools.aqua:stars-logic-kcmftbl")
  implementation("tools.aqua:stars-data-av")
  implementation("tools.aqua:stars-importer-carla")
  testImplementation(testFixtures("tools.aqua:stars-core"))
  testImplementation(kotlin("test-junit5"))
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test { useJUnitPlatform() }

spotless {
  kotlin {
    targetExclude(
        "src/test/kotlin/tools/aqua/stars/verbal/experiments/lanechange/laneChangeMonitor.kt"
    )
    licenseHeaderFile(rootProject.file("contrib/license-header.template.kt")).also {
      it.updateYearWithLatest(true)
    }
    ktfmt()
  }
  kotlinGradle {
    licenseHeaderFile(
            rootProject.file("contrib/license-header.template.kt"),
            "(import |@file|plugins |dependencyResolutionManagement|rootProject.name)",
        )
        .also { it.updateYearWithLatest(true) }
    ktfmt()
  }
}

application { mainClass.set("tools.aqua.stars.verbal.experiments.ExperimentKt") }

kotlin { jvmToolchain(25) }
