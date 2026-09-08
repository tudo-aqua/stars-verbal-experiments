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

package tools.aqua.stars.verbal.experiments.overtakingright

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.Vehicle
import tools.aqua.stars.logic.kcmftbl.firstorder.bind
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until

val S1: (TickData, Vehicle, Lane, Lane) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane1.laneId &&
      otherVehicle.lane.laneId == lane2.laneId &&
      otherVehicle.boundingBox.toBoundingBox2D().isInFrontOf(tick.ego.boundingBox.toBoundingBox2D())
}

val S2: (TickData, Vehicle, Lane, Lane) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane1.laneId &&
      otherVehicle.lane.laneId == lane2.laneId &&
      otherVehicle.boundingBox
          .toBoundingBox2D()
          .isParallelTo(tick.ego.boundingBox.toBoundingBox2D()) &&
      otherVehicle.effVelocityInKmPH < 60.0 &&
      tick.ego.effVelocityInKmPH < 60.0 &&
      (tick.ego.effVelocityInKmPH - otherVehicle.effVelocityInKmPH) < 10.0
}

val S3: (TickData, Vehicle, Lane, Lane) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane1.laneId &&
      otherVehicle.lane.laneId == lane2.laneId &&
      otherVehicle.boundingBox.toBoundingBox2D().isBehindOf(tick.ego.boundingBox.toBoundingBox2D())
}

val overtakingRightMonitor =
    predicate<TickData>("overtakingRight") { tick ->
      exists(tick.vehicles) { other ->
        exists(tick.ego.lane.road.lanes) { lane1 ->
          exists(tick.ego.lane.road.lanes) { lane2 ->
            (lane2.laneId == lane1.leftLane?.lane?.laneId) &&
                eventually(tick) { tick ->
                  bind(tick.currentTickUnit.tickSeconds) { t1 ->
                    S1(tick, other, lane1, lane2) &&
                        next(tick) { tick ->
                          until(tick, phi1 = { tick -> S1(tick, other, lane1, lane2) }) {
                            bind(tick.currentTickUnit.tickSeconds) { t2 ->
                              S2(tick, other, lane1, lane2) &&
                                  next(tick) { tick ->
                                    until(tick, phi1 = { tick -> S2(tick, other, lane1, lane2) }) {
                                      bind(tick.currentTickUnit.tickSeconds) { t3 ->
                                        S3(tick, other, lane1, lane2) &&
                                            next(tick) { tick ->
                                              until(
                                                  tick,
                                                  phi1 = { tick -> S3(tick, other, lane1, lane2) },
                                              ) {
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
