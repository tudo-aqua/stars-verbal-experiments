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

package tools.aqua.stars.verbal.experiments.overtakingastruck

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

private val EGO_BEHIND_TRUCK: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Constraints
      tick.ego.min50mDistToFront() &&
          // Actor Positions
          (tick.ego.lane.laneId == lane_orange.laneId) &&
          (tick.ego.isBehindOf(felix)) &&
          (tick.ego.isRightOfEmpty()) &&
          (tick.ego.isRightFrontOfEmpty()) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          true
    }

private val EGO_CHANGING_LANE: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Constraints
      tick.ego.min50mDistToRightFront() &&
          // Actor Positions
          (tick.ego.lane.laneId == lane_red.laneId) &&
          (tick.ego.isLeftBehindOf(felix)) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
          (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
          true
    }

private val EGO_CHANGING_LANE_OVERTAKING_BEHIND: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Actor Positions
      (tick.ego.lane.laneId == lane_red.laneId) &&
          (tick.ego.isLeftBehindOf(felix)) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
          (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
          true
    }

private val EGO_CHANGING_LANE_OVERTAKING_NEXT: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Actor Positions
      (tick.ego.lane.laneId == lane_red.laneId) &&
          (tick.ego.isLeftOf(felix)) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
          (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
          true
    }

private val EGO_CHANGING_LANE_OVERTAKING_FRONT: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Actor Positions
      (tick.ego.lane.laneId == lane_red.laneId) &&
          (tick.ego.isLeftFrontOf(felix)) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
          (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
          true
    }

private val EGO_CHANGING_LANE_BACK: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Constraints
      tick.ego.min50mDistToRightBehind() &&
          // Actor Positions
          (tick.ego.lane.laneId == lane_red.laneId) &&
          (tick.ego.isLeftFrontOf(felix)) &&
          (tick.ego.isLeftOfEmpty()) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
          (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
          true
    }

private val END: (TickData, Vehicle, Lane, Lane) -> Boolean =
    { tick, felix, lane_red, lane_orange ->
      val felix = tick.vehicles.first { it.id == felix.id }
      // Constraints
      tick.ego.min50mDistToBehind() &&
          // Actor Positions
          (tick.ego.lane.laneId == lane_orange.laneId) &&
          (tick.ego.isFrontOf(felix)) &&
          (felix.lane.laneId == lane_orange.laneId) &&

          // Lane Markings
          true
    }

/**
 * Generated Predicate Overtaking as Truck Monitor
 *
 * Generated with MPS:VeRBAL
 */
val overtakingastruckmonitor =
    predicate<TickData>("Overtaking as Truck Monitor") { tick ->
      eventually(tick) { tick ->
        exists(tick.vehicles) { felix ->
          (tick.ego.vehicleType == VehicleType.TRUCK) &&
              (felix.vehicleType == VehicleType.TRUCK) &&
              (felix != tick.ego) &&
              exists(tick.ego.lane.road.lanes) { lane_red ->
                exists(tick.ego.lane.road.lanes) { lane_orange ->
                  (lane_red != lane_orange) &&
                      (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&
                      (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&
                      freeze(tick) { ego_behind_truck ->
                        EGO_BEHIND_TRUCK(tick, felix, lane_red, lane_orange) &&
                            next(tick) { tick ->
                              until(
                                  tick,
                                  phi1 = { tick ->
                                    EGO_BEHIND_TRUCK(tick, felix, lane_red, lane_orange)
                                  },
                              ) { tick ->
                                freeze(tick) { ego_changing_lane ->
                                  EGO_CHANGING_LANE(tick, felix, lane_red, lane_orange) &&
                                      next(tick) { tick ->
                                        until(
                                            tick,
                                            phi1 = { tick ->
                                              EGO_CHANGING_LANE(tick, felix, lane_red, lane_orange)
                                            },
                                        ) { tick ->
                                          freeze(tick) { ego_changing_lane_overtaking_behind ->
                                            EGO_CHANGING_LANE_OVERTAKING_BEHIND(
                                                tick,
                                                felix,
                                                lane_red,
                                                lane_orange,
                                            ) &&
                                                next(tick) { tick ->
                                                  until(
                                                      tick,
                                                      phi1 = { tick ->
                                                        EGO_CHANGING_LANE_OVERTAKING_BEHIND(
                                                            tick,
                                                            felix,
                                                            lane_red,
                                                            lane_orange,
                                                        )
                                                      },
                                                  ) { tick ->
                                                    freeze(tick) { ego_changing_lane_overtaking_next
                                                      ->
                                                      EGO_CHANGING_LANE_OVERTAKING_NEXT(
                                                          tick,
                                                          felix,
                                                          lane_red,
                                                          lane_orange,
                                                      ) &&
                                                          next(tick) { tick ->
                                                            until(
                                                                tick,
                                                                phi1 = { tick ->
                                                                  EGO_CHANGING_LANE_OVERTAKING_NEXT(
                                                                      tick,
                                                                      felix,
                                                                      lane_red,
                                                                      lane_orange,
                                                                  )
                                                                },
                                                            ) { tick ->
                                                              freeze(tick) {
                                                                  ego_changing_lane_overtaking_front
                                                                ->
                                                                EGO_CHANGING_LANE_OVERTAKING_FRONT(
                                                                    tick,
                                                                    felix,
                                                                    lane_red,
                                                                    lane_orange,
                                                                ) &&
                                                                    next(tick) { tick ->
                                                                      until(
                                                                          tick,
                                                                          phi1 = { tick ->
                                                                            EGO_CHANGING_LANE_OVERTAKING_FRONT(
                                                                                tick,
                                                                                felix,
                                                                                lane_red,
                                                                                lane_orange,
                                                                            )
                                                                          },
                                                                      ) { tick ->
                                                                        freeze(tick) {
                                                                            ego_changing_lane_back
                                                                          ->
                                                                          EGO_CHANGING_LANE_BACK(
                                                                              tick,
                                                                              felix,
                                                                              lane_red,
                                                                              lane_orange,
                                                                          ) &&
                                                                              next(tick) { tick ->
                                                                                until(
                                                                                    tick,
                                                                                    phi1 = { tick ->
                                                                                      EGO_CHANGING_LANE_BACK(
                                                                                          tick,
                                                                                          felix,
                                                                                          lane_red,
                                                                                          lane_orange,
                                                                                      )
                                                                                    },
                                                                                ) { tick ->
                                                                                  freeze(tick) { end
                                                                                    ->
                                                                                    END(
                                                                                        tick,
                                                                                        felix,
                                                                                        lane_red,
                                                                                        lane_orange,
                                                                                    ) &&
                                                                                        (end >=
                                                                                            ego_changing_lane) &&
                                                                                        (end <
                                                                                            ego_changing_lane +
                                                                                                45) &&
                                                                                        next(
                                                                                            tick
                                                                                        ) { tick ->
                                                                                          until(
                                                                                              tick,
                                                                                              phi1 = {
                                                                                                  tick
                                                                                                ->
                                                                                                END(
                                                                                                    tick,
                                                                                                    felix,
                                                                                                    lane_red,
                                                                                                    lane_orange,
                                                                                                )
                                                                                              },
                                                                                          ) { tick
                                                                                            ->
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
