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

import kotlin.io.path.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import tools.aqua.stars.core.evaluation.Predicate
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.importer.carla.loadTicks
import tools.aqua.stars.verbal.experiments.emergencylane.emergencyLaneMonitor
import tools.aqua.stars.verbal.experiments.emergencylane.emergencyLaneTrigger
import tools.aqua.stars.verbal.experiments.gettingovertaken.gettingOvertakenMonitor
import tools.aqua.stars.verbal.experiments.gettingovertaken.gettingOvertakenTrigger
import tools.aqua.stars.verbal.experiments.lanechange.laneChangeMonitor
import tools.aqua.stars.verbal.experiments.lanechange.laneChangeTrigger
import tools.aqua.stars.verbal.experiments.overtakingright.overtakingRightMonitor
import tools.aqua.stars.verbal.experiments.overtakingright.overtakingRightTrigger

/**
 * Directory holding the manually-labeled CARLA recordings. These live in the test resources (see
 * `src/test/resources/data`) since they are primarily used by the validation tests; the path is
 * relative to the working directory, which is the project root when run via `./gradlew run`.
 */
const val INPUT_DIRECTORY = "src/test/resources/recordings"

class Tests {
  // region Lane Change Example
  /** Recording 1: Lane change as expected. Expected: SUCCESS */
  @Test
  fun `test lane change 1`() {
    runTest(
        simulationRun = "dynamic_data_lane_change_1",
        trigger = laneChangeTrigger,
        monitor = laneChangeMonitor,
        expected = true,
    )
  }

  /** Recording 2: Lane change as expected. Expected: SUCCESS */
  @Test
  fun `test lane change 2`() {
    runTest(
        simulationRun = "dynamic_data_lane_change_2",
        trigger = laneChangeTrigger,
        monitor = laneChangeMonitor,
        expected = true,
    )
  }

  /**
   * Recording 2: Lane changed but lane marking was touched again before deactivating flasher.
   * Expected: FAIL
   */
  @Test
  fun `test lane change 3`() {
    runTest(
        simulationRun = "dynamic_data_lane_change_3",
        trigger = laneChangeTrigger,
        monitor = laneChangeMonitor,
        expected = false,
    )
  }

  // endregion

  // region Overtaking on the right
  /** Recording 1: Overtaking a vehicle on the right lane too fast. Expected: FAIL */
  @Test
  fun `test Overtaking on the right 1`() {
    runTest(
        simulationRun = "dynamic_data_overtaking_right_1",
        trigger = overtakingRightTrigger,
        monitor = overtakingRightMonitor,
        expected = false,
    )
  }

  /** Recording 2: Overtaking a vehicle on the right lane too fast. Expected: FAIL */
  @Test
  fun `test Overtaking on the right 2`() {
    runTest(
        simulationRun = "dynamic_data_overtaking_right_2",
        trigger = overtakingRightTrigger,
        monitor = overtakingRightMonitor,
        expected = false,
    )
  }

  // endregion

  // region Getting overtaken
  /** Recording 1: Getting overtaken and not accelerating. Expected: SUCCESS */
  @Test
  fun `test Getting overtaken 1`() {
    runTest(
        simulationRun = "dynamic_data_getting_overtaken_1",
        trigger = gettingOvertakenTrigger,
        monitor = gettingOvertakenMonitor,
        expected = true,
    )
  }

  // endregion

  // region Emergency lane
  @Test
  fun `test Emergency lane 1`() {
    runTest(
        simulationRun = "dynamic_data_emergency_lane_1",
        trigger = emergencyLaneTrigger,
        monitor = emergencyLaneMonitor,
        expected = true,
    )
  }

  // endregion
  private fun runTest(
      simulationRun: String,
      trigger: Predicate<TickData>,
      monitor: Predicate<TickData>,
      expected: Boolean,
  ) =
      loadTicks(
              mapDataFile = Path("${INPUT_DIRECTORY}/static_data_Town04.zip"),
              dynamicDataFile = Path("${INPUT_DIRECTORY}/${simulationRun}.zip"),
              bufferSize = -1,
          )
          .first()
          .let { tick ->
            assertTrue(trigger.holds(tick), "Trigger did not hold")
            assertEquals(expected, monitor.holds(tick))
          }
}
