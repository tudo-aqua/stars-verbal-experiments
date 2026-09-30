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

@file:Suppress("SimplifyBooleanWithConstants", "USELESS_IS_CHECK", "LocalVariableName", "unused")

package tools.aqua.stars.verbal.experiments.lanechange

/**
 * This file was generated with the MPS language Verbal
 *
 * WARNING: Do no change content of this file! All changes will be overwritten on next generation.
 */
import kotlin.math.abs
import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.*
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until
import tools.aqua.stars.logic.kcmftbl.misc.freeze
import tools.aqua.stars.verbal.experiments.*

private val START: (TickData, Lane, Lane) -> Boolean = { tick, lane_orange, lane_red ->
  // Actor Positions
  (tick.ego.lane.laneId == lane_orange.laneId) &&

      // Lane Markings
      true
}

private val END: (TickData, Lane, Lane) -> Boolean = { tick, lane_orange, lane_red ->
  // Actor Positions
  (tick.ego.lane.laneId == lane_red.laneId) &&

      // Lane Markings
      true
}

/**
 * Generated Predicate Lane Change Trigger
 *
 * Generated with MPS:VeRBAL
 */
val lanechangetrigger =
    predicate<TickData>("Lane Change Trigger") { tick ->
      eventually(tick) { tick ->
        (tick.ego.vehicleType == VehicleType.CAR) &&
            exists(tick.ego.lane.road.lanes) { lane_orange ->
              exists(tick.ego.lane.road.lanes) { lane_red ->
                (lane_orange != lane_red) &&
                    (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&
                    (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&
                    freeze(tick) { start ->
                      START(tick, lane_orange, lane_red) &&
                          next(tick) { tick ->
                            until(tick, phi1 = { tick -> START(tick, lane_orange, lane_red) }) {
                                tick ->
                              freeze(tick) { end ->
                                END(tick, lane_orange, lane_red) &&
                                    next(tick) { tick ->
                                      until(
                                          tick,
                                          phi1 = { tick -> END(tick, lane_orange, lane_red) },
                                      ) { tick ->
                                        true
                                      }
                                    }
                              }
                            }
                          }
                    }
              }
            }
      }
    }
