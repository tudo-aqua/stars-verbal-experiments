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

package tools.aqua.stars.verbal.experiments /*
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

import kotlin.io.path.Path
import tools.aqua.stars.core.evaluation.TSCEvaluation
import tools.aqua.stars.core.evaluation.TickSequence
import tools.aqua.stars.core.tsc.builder.tsc
import tools.aqua.stars.data.av.dataclasses.Actor
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.TickDataDifferenceSeconds
import tools.aqua.stars.data.av.dataclasses.TickDataUnitSeconds
import tools.aqua.stars.importer.carla.CarlaSimulationRunsWrapper
import tools.aqua.stars.importer.carla.loadTicks

object Experiment {

  const val INPUT_DIRECTORY = "~/workspace/carlarecordings/"

  @JvmStatic
  fun main(args: Array<String>) {
    println("Loading simulation runs...")
    val simulationRunsWrappers =
        listOf(
            CarlaSimulationRunsWrapper(
                staticDataFile = Path("$INPUT_DIRECTORY/static_data.json"),
                dynamicDataFiles = listOf(Path("$INPUT_DIRECTORY/dynamic_data.json")),
            )
        )

    println("Loading ticks...")
    val ticks: Sequence<TickSequence<TickData>> =
        loadTicks(simulationRunsWrappers = simulationRunsWrappers, bufferSize = Int.MAX_VALUE)

    println("Creating TSC...")
    val evaluation =
        TSCEvaluation(
            tsc = tsc<Actor, TickData, TickDataUnitSeconds, TickDataDifferenceSeconds>(),
            writePlots = false,
            writeSerializedResults = false,
        )

    println("Run Evaluation")
    evaluation.runEvaluation(ticks = ticks)
  }
}
