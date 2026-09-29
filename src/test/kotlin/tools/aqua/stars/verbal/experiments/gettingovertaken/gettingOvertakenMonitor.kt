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

package tools.aqua.stars.verbal.experiments.gettingovertaken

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

private val VEHICLE_LEFT_BEHIND_OF_EGO: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, utku, lane_red, lane_orange ->
      val utku = tick.vehicles.first { it.id == utku.id }
      // Actor Positions
      (tick.ego.lane.laneId == lane_orange.laneId) &&
          (utku.lane.laneId == lane_red.laneId) &&
          (utku.isLeftBehindOf(tick.ego)) &&
          // Lane Markings
          true
    }

private val VEHICLE_LEFT_OF_EGO: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, utku, lane_red, lane_orange ->
      val utku = tick.vehicles.first { it.id == utku.id }
      // Constraints
      tick.ego.noAcceleration() &&
          // Actor Positions
          (tick.ego.lane.laneId == lane_orange.laneId) &&
          (utku.lane.laneId == lane_red.laneId) &&
          (utku.isLeftOf(tick.ego)) &&
          // Lane Markings
          true
    }

private val VEHICLE_LEFT_FRONT_OF_EGO: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, utku, lane_red, lane_orange ->
      val utku = tick.vehicles.first { it.id == utku.id }
      // Actor Positions
      (tick.ego.lane.laneId == lane_orange.laneId) &&
          (utku.lane.laneId == lane_red.laneId) &&
          (utku.isLeftFrontOf(tick.ego)) &&
          // Lane Markings
          true
    }

/**
 * Generated Predicate Getting Overtaken
 *
 * Generated with MPS:VeRBAL
 */
val gettingovertakenmonitor =
    predicate<TickData>("Getting Overtaken") { tick ->
      eventually(tick) { tick ->
        exists(tick.vehicles) { utku ->
          (tick.ego.vehicleType == VehicleType.CAR) &&
              (utku.vehicleType == VehicleType.CAR) &&
              (utku != tick.ego) &&
              exists(tick.ego.lane.road.lanes) { lane_red ->
                exists(tick.ego.lane.road.lanes) { lane_orange ->
                  (lane_red != lane_orange) &&
                      (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&
                      (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&
                      freeze(tick) { vehicle_left_behind_of_ego ->
                        VEHICLE_LEFT_BEHIND_OF_EGO(tick, utku, lane_red, lane_orange) &&
                            next(tick) { tick ->
                              until(
                                  tick,
                                  phi1 = { tick ->
                                    VEHICLE_LEFT_BEHIND_OF_EGO(tick, utku, lane_red, lane_orange)
                                  },
                              ) { tick ->
                                freeze(tick) { vehicle_left_of_ego ->
                                  VEHICLE_LEFT_OF_EGO(tick, utku, lane_red, lane_orange) &&
                                      next(tick) { tick ->
                                        until(
                                            tick,
                                            phi1 = { tick ->
                                              VEHICLE_LEFT_OF_EGO(tick, utku, lane_red, lane_orange)
                                            },
                                        ) { tick ->
                                          freeze(tick) { vehicle_left_front_of_ego ->
                                            VEHICLE_LEFT_FRONT_OF_EGO(
                                                tick,
                                                utku,
                                                lane_red,
                                                lane_orange,
                                            ) &&
                                                next(tick) { tick ->
                                                  until(
                                                      tick,
                                                      phi1 = { tick ->
                                                        VEHICLE_LEFT_FRONT_OF_EGO(
                                                            tick,
                                                            utku,
                                                            lane_red,
                                                            lane_orange,
                                                        )
                                                      },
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
              }
        }
      }
    }
