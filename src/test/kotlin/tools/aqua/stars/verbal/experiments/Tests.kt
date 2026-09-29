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
import tools.aqua.stars.verbal.experiments.emergencylane.emergencylanemonitor
import tools.aqua.stars.verbal.experiments.emergencylane.emergencylanetrigger
import tools.aqua.stars.verbal.experiments.gettingovertaken.gettingovertakenmonitor
import tools.aqua.stars.verbal.experiments.gettingovertaken.gettingovertakentrigger
import tools.aqua.stars.verbal.experiments.lanechange.*
import tools.aqua.stars.verbal.experiments.lanechange.lanechangetrigger
import tools.aqua.stars.verbal.experiments.overtakingastruck.overtakingastruckmonitor
import tools.aqua.stars.verbal.experiments.overtakingastruck.overtakingastrucktrigger
import tools.aqua.stars.verbal.experiments.overtakingright.overtakingrightmonitor
import tools.aqua.stars.verbal.experiments.overtakingright.overtakingrighttrigger

/** Directory holding the manually-labeled CARLA recordings. */
const val INPUT_DIRECTORY = "D:\\github\\aqua\\stars-verbal-experiments\\VeRBAL CARLA recordings"

class Tests {
//  // region Lane Change Example
//  /** Recording 1: Lane change as expected. Expected: SUCCESS */
//  @Test
//  fun `test lane change 1`() {
//    runTest(
//        simulationRun = "lane_change_1",
//        trigger = lanechangetrigger,
//        monitor = lanechangemonitor,
//        expected = true,
//    )
//  }
//
//  /** Recording 2: Lane change as expected. Expected: SUCCESS */
//  @Test
//  fun `test lane change 2`() {
//    runTest(
//        simulationRun = "lane_change_2",
//        trigger = lanechangetrigger,
//        monitor = lanechangemonitor,
//        expected = true,
//    )
//  }
//
//  /**
//   * Recording 2: Lane changed but lane marking was touched again before deactivating flasher.
//   * Expected: FAIL
//   */
//  @Test
//  fun `test lane change 3`() {
//    runTest(
//        simulationRun = "lane_change_3",
//        trigger = lanechangetrigger,
//        monitor = lanechangemonitor,
//        expected = false,
//    )
//  }
//
//  // endregion
//
//  // region Overtaking on the right
//  /** Recording 1: Overtaking a vehicle on the right lane too fast. Expected: FAIL */
//  @Test
//  fun `test Overtaking on the right 1`() {
//    runTest(
//        simulationRun = "overtaking_right_1",
//        trigger = overtakingrighttrigger,
//        monitor = overtakingrightmonitor,
//        expected = false,
//    )
//  }
//
//  /** Recording 2: Overtaking a vehicle on the right lane too fast. Expected: FAIL */
//  @Test
//  fun `test Overtaking on the right 2`() {
//    runTest(
//        simulationRun = "overtaking_right_2",
//        trigger = overtakingrighttrigger,
//        monitor = overtakingrightmonitor,
//        expected = false,
//    )
//  }
//
//  /**
//   * Recording 3: Changing lane and overtaking a vehicle on the right lane in slow moving traffic.
//   * Expected: SUCCESS
//   */
//  @Test
//  fun `test Overtaking on the right 3`() {
//    runTest(
//        simulationRun = "overtaking_right_3",
//        trigger = overtakingrighttrigger,
//        monitor = overtakingrightmonitor,
//        expected = true,
//    )
//  }
//
//  /** Recording 4: Overtaking a vehicle slowly on the right in a traffic jam. Expected: SUCCESS */
//  @Test
//  fun `test Overtaking on the right 4`() {
//    runTest(
//        simulationRun = "overtaking_right_4",
//        trigger = overtakingrighttrigger,
//        monitor = overtakingrightmonitor,
//        expected = true,
//    )
//  }
//
//  // endregion
//
//  // region Getting overtaken
//  /** Recording 1: Getting overtaken and not accelerating. Expected: SUCCESS */
//  @Test
//  fun `test Getting overtaken 1`() {
//    runTest(
//        simulationRun = "getting_overtaken_1",
//        trigger = gettingovertakentrigger,
//        monitor = gettingovertakenmonitor,
//        expected = true,
//    )
//  }
//
//  /** Recording 2: Getting overtaken and not accelerating. Expected: SUCCESS */
//  @Test
//  fun `test Getting overtaken 2`() {
//    runTest(
//        simulationRun = "getting_overtaken_2",
//        trigger = gettingovertakentrigger,
//        monitor = gettingovertakenmonitor,
//        expected = true,
//    )
//  }
//
//  /** Recording 3: Getting overtaken and not accelerating. Expected: SUCCESS */
//  @Test
//  fun `test Getting overtaken 3`() {
//    runTest(
//        simulationRun = "getting_overtaken_3",
//        trigger = gettingovertakentrigger,
//        monitor = gettingovertakenmonitor,
//        expected = true,
//    )
//  }
//
//  /** Recording 4: Getting overtaken and accelerating. Expected: FAIL */
//  @Test
//  fun `test Getting overtaken 4`() {
//    runTest(
//        simulationRun = "getting_overtaken_4",
//        trigger = gettingovertakentrigger,
//        monitor = gettingovertakenmonitor,
//        expected = false,
//    )
//  }
//
//  // endregion
//
//  // region Emergency lane
////  /** Recording 1: Emergency lane formed. Expected: SUCCESS */
////  @Test
////  fun `test Emergency lane 1`() {
////    runTest(
////        simulationRun = "emergency_lane_1",
////        trigger = emergencylanetrigger,
////        monitor = emergencylanemonitor,
////        expected = true,
////    )
////  }
//
////  /** Recording 2: Emergency lane not formed while driving slow. Expected: FAIL */
////  @Test
////  fun `test Emergency lane 2`() {
////    runTest(
////        simulationRun = "emergency_lane_2",
////        trigger = emergencylanetrigger,
////        monitor = emergencylanemonitor,
////        expected = false,
////    )
////  }
//
//  /** Recording 3: Emergency lane too small. Expected: FAIL */
//  @Test
//  fun `test Emergency lane 3`() {
//    runTest(
//        simulationRun = "emergency_lane_3",
//        trigger = emergencylanetrigger,
//        monitor = emergencylanemonitor,
//        expected = false,
//    )
//  }

  // endregion

  // region Overtaking as a truck
  /** Recording 1: Overtaking as a truck. Expected: SUCCESS */
  @Test
  fun `test Overtaking as a truck 1`() {
    runTest(
        simulationRun = "overtaking_as_truck_1",
        trigger = overtakingastrucktrigger,
        monitor = overtakingastruckmonitor,
        expected = true,
    )
  }

  /** Recording 2: Overtaking as a truck. Expected: SUCCESS */
  @Test
  fun `test Overtaking as a truck 2`() {
    runTest(
        simulationRun = "overtaking_as_truck_2",
        trigger = overtakingastrucktrigger,
        monitor = overtakingastruckmonitor,
        expected = true,
    )
  }

  /** Recording 3: Overtaking as a truck. Expected: SUCCESS */
  @Test
  fun `test Overtaking as a truck 3`() {
    runTest(
        simulationRun = "overtaking_as_truck_3",
        trigger = overtakingastrucktrigger,
        monitor = overtakingastruckmonitor,
        expected = true,
    )
  }

  /** Recording 4: Overtaking as a truck but taking too long. Expected: FAIL */
  @Test
  fun `test Overtaking as a truck 4`() {
    runTest(
        simulationRun = "overtaking_as_truck_4",
        trigger = overtakingastrucktrigger,
        monitor = overtakingastruckmonitor,
        expected = false,
    )
  }

  // endregion

  // region Helpers
  private fun runTest(
      simulationRun: String,
      trigger: Predicate<TickData>,
      monitor: Predicate<TickData>,
      expected: Boolean,
  ) =
      loadTicks(
              mapDataFile = Path("${INPUT_DIRECTORY}/static_data_Town04.zip"),
              dynamicDataFile =
                  Path("${INPUT_DIRECTORY}/${simulationRun}/dynamic_data_${simulationRun}.zip"),
              bufferSize = -1,
          )
          .first()
          .let { tick ->
            print(
                "Evaluating $simulationRun with trigger ${trigger.name} and monitor ${monitor.name}. Expected: $expected"
            )
            assertTrue(trigger.holds(tick), "Trigger did not hold")
            assertEquals(expected, monitor.holds(tick))
          }
  // endregion
}

fun main() {
  val simulationRun = "lane_change_1"
  val tick = loadTicks(
    mapDataFile = Path("${INPUT_DIRECTORY}/static_data_Town04.zip"),
    dynamicDataFile =
      Path("${INPUT_DIRECTORY}/${simulationRun}/dynamic_data_${simulationRun}.zip"),
    bufferSize = -1,
  )
    .first()

  val c = tick.forward().map { it.ego.laneMarkingContacts to it.ego.steeringAngle}

  println()
}