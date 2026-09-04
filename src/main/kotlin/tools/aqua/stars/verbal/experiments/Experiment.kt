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
import tools.aqua.stars.core.evaluation.TSCEvaluation
import tools.aqua.stars.core.evaluation.TickSequence
import tools.aqua.stars.core.metrics.evaluation.InvalidTSCInstancesPerTSCMetric
import tools.aqua.stars.core.metrics.evaluation.MissedTSCInstancesPerTSCMetric
import tools.aqua.stars.core.metrics.evaluation.ValidTSCInstancesPerTSCMetric
import tools.aqua.stars.core.metrics.postEvaluation.FailedMonitorsMetric
import tools.aqua.stars.core.tsc.builder.tsc
import tools.aqua.stars.core.utils.ApplicationConstantsHolder
import tools.aqua.stars.data.av.dataclasses.Actor
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.TickDataDifferenceSeconds
import tools.aqua.stars.data.av.dataclasses.TickDataUnitSeconds
import tools.aqua.stars.importer.carla.CarlaSimulationRunsWrapper
import tools.aqua.stars.importer.carla.loadTicks
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.until

typealias E = Actor

typealias T = TickData

typealias U = TickDataUnitSeconds

typealias D = TickDataDifferenceSeconds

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

  println("Loading ticks...")
  val ticks: List<TickSequence<T>> =
      loadTicks(simulationRunsWrappers = simulationRunsWrappers, bufferSize = -1).toList()

  val firstTick1 = ticks[0].first()
  val firstTick2 = ticks[1].first()
  val firstTick3 = ticks[2].first()

  val propertiesOfEgo =
      firstTick1.forward().mapIndexed { index, data ->
        index to
            (data.ego.lane.laneId to
                data.ego.leftBlinker to
                (data.ego.steeringAngle <= -0.01) to
                data.ego.laneMarkingContacts.isNotEmpty())
      }

  val lane1 = firstTick1.forward().first().ego.lane
  val lane2 = lane1.leftLane!!.lane

  val tspHolds1 = eventually(firstTick1) { TSP(it, lane1, lane2) }
  val tlmHolds1 = eventually(firstTick1) { TLM(it, lane1, lane2) }
  val tsmHolds1 = eventually(firstTick1) { TSM(it, lane1, lane2) }
  val temHolds1 = eventually(firstTick1) { TEM(it, lane1, lane2) }
  val tepHolds1 = eventually(firstTick1) { TEP(it, lane1, lane2) }
  val untilHolds1 =
      until(firstTick1, phi1 = { TSP(it, lane1, lane2) }) { tick ->
        until(tick, phi1 = { tick -> TLM(tick, lane1, lane2) }) { tick ->
          until(tick, phi1 = { tick -> TSM(tick, lane1, lane2) }) { tick ->
            until(tick, phi1 = { tick -> TEM(tick, lane1, lane2) }) { tick ->
              TEP(tick, lane1, lane2)
            }
          }
        }
      }

  val tspHolds2 = eventually(firstTick2) { TSP(it, lane1, lane2) }
  val tlmHolds2 = eventually(firstTick2) { TLM(it, lane1, lane2) }
  val tsmHolds2 = eventually(firstTick2) { TSM(it, lane1, lane2) }
  val temHolds2 = eventually(firstTick2) { TEM(it, lane1, lane2) }
  val tepHolds2 = eventually(firstTick2) { TEP(it, lane1, lane2) }
  val untilHolds2 =
      until(firstTick1, phi1 = { TSP(it, lane1, lane2) }) { tick ->
        until(tick, phi1 = { tick -> TLM(tick, lane1, lane2) }) { tick ->
          until(tick, phi1 = { tick -> TSM(tick, lane1, lane2) }) { tick ->
            until(tick, phi1 = { tick -> TEM(tick, lane1, lane2) }) { tick ->
              TEP(tick, lane1, lane2)
            }
          }
        }
      }

  val tspHolds3 = eventually(firstTick3) { TSP(it, lane1, lane2) }
  val tlmHolds3 = eventually(firstTick3) { TLM(it, lane1, lane2) }
  val tsmHolds3 = eventually(firstTick3) { TSM(it, lane1, lane2) }
  val temHolds3 = eventually(firstTick3) { TEM(it, lane1, lane2) }
  val tepHolds3 = eventually(firstTick3) { TEP(it, lane1, lane2) }
  val untilHolds3 =
      until(firstTick1, phi1 = { TSP(it, lane1, lane2) }) { tick ->
        until(tick, phi1 = { tick -> TLM(tick, lane1, lane2) }) { tick ->
          until(tick, phi1 = { tick -> TSM(tick, lane1, lane2) }) { tick ->
            until(tick, phi1 = { tick -> TEM(tick, lane1, lane2) }) { tick ->
              TEP(tick, lane1, lane2)
            }
          }
        }
      }

  val whichHoldsWhen =
      firstTick3.forward().mapIndexed { index, data ->
        data.ego.laneMarkingContacts to
            (TSP(data, lane1, lane2) to
                TLM(data, lane1, lane2) to
                TSM(data, lane1, lane2) to
                TEM(data, lane1, lane2) to
                TEP(data, lane1, lane2))
      }

  val fettich1 = laneChange.holds(firstTick1)
  val fettich2 = laneChange.holds(firstTick2)
  val fettich3 = laneChange.holds(firstTick3)

  println("Creating TSC...")
  val evaluation =
      TSCEvaluation(
          tsc = tsc,
          writePlots = false,
          writeSerializedResults = false,
      )

  val validTSCInstancesPerTSCMetric = ValidTSCInstancesPerTSCMetric<E, T, U, D>()

  evaluation.registerMetricProviders(
      validTSCInstancesPerTSCMetric,
      InvalidTSCInstancesPerTSCMetric(),
      MissedTSCInstancesPerTSCMetric(),
      FailedMonitorsMetric(validTSCInstancesPerTSCMetric),
  )

  println("Run Evaluation")
  //  evaluation.runEvaluation(ticks = ticks)
}
