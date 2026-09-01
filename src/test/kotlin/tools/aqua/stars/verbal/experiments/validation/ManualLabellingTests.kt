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

import kotlin.io.path.Path
import tools.aqua.stars.core.evaluation.TickSequence
import tools.aqua.stars.core.validation.manuallyLabelledFile
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.TickDataUnitSeconds
import tools.aqua.stars.importer.carla.CarlaSimulationRunsWrapper
import tools.aqua.stars.importer.carla.loadTicks
import tools.aqua.stars.verbal.experiments.Experiment.INPUT_DIRECTORY
import tools.aqua.stars.verbal.experiments.isLaneChangeManeuver

val simulationRunsWrappers =
    listOf(
        CarlaSimulationRunsWrapper(
            staticDataFile = Path("$INPUT_DIRECTORY/static_data.json"),
            dynamicDataFiles = listOf(Path("$INPUT_DIRECTORY/dynamic_data.json")),
        )
    )

val ticks: Sequence<TickSequence<TickData>> =
    loadTicks(simulationRunsWrappers = simulationRunsWrappers, bufferSize = Int.MAX_VALUE)

val labelling1 =
    manuallyLabelledFile(ticks.toList().first().toList()) {
      predicateHolds(isLaneChangeManeuver) {
        interval(TickDataUnitSeconds(1000.0), TickDataUnitSeconds(2000.0))
      }
    }
