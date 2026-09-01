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

package tools.aqua.stars.verbal.experiments.validation

import tools.aqua.stars.core.validation.manuallyLabelledFile
import tools.aqua.stars.importer.carla.CarlaSimulationRunsWrapper
import tools.aqua.stars.importer.carla.loadTicks
import tools.aqua.stars.verbal.experiments.leftBlinkerEventuallyOn
import tools.aqua.stars.verbal.experiments.rightBlinkerEventuallyOn

private val egoBlinkerSimulationWrapper =
    listOf(
        CarlaSimulationRunsWrapper(
            staticDataFile = TEST_DATA_DIRECTORY.resolve("static_data_Town04.zip"),
            dynamicDataFiles =
                listOf(
                    TEST_DATA_DIRECTORY.resolve(
                        "dynamic_data_manual_driving-blinker_2026_09_01-20_48_06.zip"
                    )
                ),
        )
    )

private val egoBlinkerTicks =
    loadTicks(simulationRunsWrappers = egoBlinkerSimulationWrapper, bufferSize = -1)

val egoBlinkerTest =
    manuallyLabelledFile(egoBlinkerTicks.toList().first().toList()) {
      predicateHolds(leftBlinkerEventuallyOn)
      predicateHolds(rightBlinkerEventuallyOn)
    }
