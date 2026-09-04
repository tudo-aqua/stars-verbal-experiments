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

package tools.aqua.stars.verbal.experiments

import java.util.logging.Level
import kotlin.io.path.Path
import tools.aqua.stars.core.evaluation.TickSequence
import tools.aqua.stars.core.utils.ApplicationConstantsHolder
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.importer.carla.CarlaSimulationRunsWrapper
import tools.aqua.stars.importer.carla.loadTicks
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.until

/**
 * Directory holding the manually-labeled CARLA recordings. These live in the test resources (see
 * `src/test/resources/data`) since they are primarily used by the validation tests; the path is
 * relative to the working directory, which is the project root when run via `./gradlew run`.
 */
const val INPUT_DIRECTORY = "src/main/resources/recordings"

fun main() {
  ApplicationConstantsHolder.consoleLogLevel = Level.INFO
  println("Loading simulation runs...")
  val simulationRunsWrappers =
      listOf(
          CarlaSimulationRunsWrapper(
              staticDataFile = Path("$INPUT_DIRECTORY/static_data_Town04.zip"),
              dynamicDataFiles =
                  listOf(
                      Path("$INPUT_DIRECTORY/dynamic_data_lane_change_1.zip"),
                      Path("$INPUT_DIRECTORY/dynamic_data_lane_change_2.zip"),
                      Path("$INPUT_DIRECTORY/dynamic_data_lane_change_3.zip"),
                  ),
          )
      )

  val ticks: Sequence<TickSequence<TickData>> =
      loadTicks(simulationRunsWrappers = simulationRunsWrappers, bufferSize = -1)

  ticks.forEachIndexed { index, tickSequence ->
    val firstTick = tickSequence.first()

    // region DEBUGGING AREA
    val lane1 = firstTick.forward().first().ego.lane
    val lane2 = lane1.leftLane!!.lane

    val tspHolds1 = eventually(firstTick) { TSP(it, lane1, lane2) }
    val tlmHolds1 = eventually(firstTick) { TLM(it, lane1, lane2) }
    val tsmHolds1 = eventually(firstTick) { TSM(it, lane1, lane2) }
    val temHolds1 = eventually(firstTick) { TEM(it, lane1, lane2) }
    val tepHolds1 = eventually(firstTick) { TEP(it, lane1, lane2) }
    val untilHolds1 =
        until(firstTick, phi1 = { TSP(it, lane1, lane2) }) { tick ->
          until(tick, phi1 = { tick -> TLM(tick, lane1, lane2) }) { tick ->
            until(tick, phi1 = { tick -> TSM(tick, lane1, lane2) }) { tick ->
              until(tick, phi1 = { tick -> TEM(tick, lane1, lane2) }) { tick ->
                TEP(tick, lane1, lane2)
              }
            }
          }
        }

    val whichHoldsWhen =
        firstTick.forward().map { data ->
          data.ego.laneMarkingContacts to
              (TSP(data, lane1, lane2) to
                  TLM(data, lane1, lane2) to
                  TSM(data, lane1, lane2) to
                  TEM(data, lane1, lane2) to
                  TEP(data, lane1, lane2))
        }
    // endregion

    if (laneChange.holds(firstTick)) println("Recording $index holds.")
    else println("Recording $index does not hold.")
  }
}
