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
import tools.aqua.stars.core.tsc.builder.tsc
import tools.aqua.stars.core.utils.ApplicationConstantsHolder
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.importer.carla.CarlaSimulationRunsWrapper
import tools.aqua.stars.importer.carla.loadTicks

/**
 * Directory holding the manually-labelled CARLA recordings. These live in the test resources (see
 * `src/test/resources/data`) since they are primarily used by the validation tests; the path is
 * relative to the working directory, which is the project root when run via `./gradlew run`.
 */
const val INPUT_DIRECTORY = "src/test/resources/data"

fun main() {
  ApplicationConstantsHolder.consoleLogLevel = Level.INFO
  println("Loading simulation runs...")
  val simulationRunsWrappers =
      listOf(
          CarlaSimulationRunsWrapper(
              staticDataFile = Path("$INPUT_DIRECTORY/static_data_Town04.zip"),
              dynamicDataFiles =
                  listOf(
                      Path(
                          "$INPUT_DIRECTORY/dynamic_data_manual_driving-blinker_2026_09_01-20_48_06.zip"
                      ),
                      Path(
                          "$INPUT_DIRECTORY/dynamic_data_manual_driving-crossing_lane_marking_2026_09_01-20_44_49.zip"
                      ),
                      Path(
                          "$INPUT_DIRECTORY/dynamic_data_manual_driving-driving_fast_2026_09_01-20_43_40.zip"
                      ),
                      Path(
                          "$INPUT_DIRECTORY/dynamic_data_manual_driving-steering_angle_left_2026_09_01-21_11_16.zip"
                      ),
                      Path(
                          "$INPUT_DIRECTORY/dynamic_data_manual_driving-steering_angle_right_2026_09_01-21_11_41.zip"
                      ),
                  ),
          )
      )

  println("Loading ticks...")
  val ticks: Sequence<TickSequence<TickData>> =
      loadTicks(simulationRunsWrappers = simulationRunsWrappers, bufferSize = -1)

  println("Creating TSC...")
  val evaluation =
      TSCEvaluation(
          tsc = tsc,
          writePlots = false,
          writeSerializedResults = false,
      )

  evaluation.registerMetricProviders(
      ValidTSCInstancesPerTSCMetric(),
      InvalidTSCInstancesPerTSCMetric(),
      MissedTSCInstancesPerTSCMetric(),
  )

  println("Run Evaluation")
  evaluation.runEvaluation(ticks = ticks)
}
