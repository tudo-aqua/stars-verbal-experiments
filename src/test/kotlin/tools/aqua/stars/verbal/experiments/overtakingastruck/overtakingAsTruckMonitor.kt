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

package tools.aqua.stars.verbal.experiments.overtakingastruck

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.Vehicle
import tools.aqua.stars.data.av.dataclasses.VehicleType
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until
import tools.aqua.stars.logic.kcmftbl.misc.bind
import tools.aqua.stars.logic.kcmftbl.misc.freeze

private val M1: (TickData, Vehicle, Lane, Lane?) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane1.laneId &&
      otherVehicle.lane.laneId == lane1.laneId &&
      otherVehicle.boundingBox.toBoundingBox2D().isInFrontOf(tick.ego.boundingBox.toBoundingBox2D())
}

private val M2: (TickData, Vehicle, Lane, Lane?) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane2?.laneId &&
      otherVehicle.lane.laneId == lane1.laneId &&
      otherVehicle.boundingBox.toBoundingBox2D().isInFrontOf(tick.ego.boundingBox.toBoundingBox2D())
}

private val M3: (TickData, Vehicle, Lane, Lane?) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane2?.laneId &&
      otherVehicle.lane.laneId == lane1.laneId &&
      otherVehicle.boundingBox
          .toBoundingBox2D()
          .isParallelTo(tick.ego.boundingBox.toBoundingBox2D())
}

private val M4: (TickData, Vehicle, Lane, Lane?) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane2?.laneId &&
      otherVehicle.lane.laneId == lane1.laneId &&
      otherVehicle.boundingBox.toBoundingBox2D().isBehindOf(tick.ego.boundingBox.toBoundingBox2D())
}

private val M5: (TickData, Vehicle, Lane, Lane?) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane.laneId == lane1.laneId &&
      otherVehicle.lane.laneId == lane1.laneId &&
      otherVehicle.boundingBox.toBoundingBox2D().isBehindOf(tick.ego.boundingBox.toBoundingBox2D())
}

val overtakingAsTruckMonitor =
    predicate<TickData>("overtakingAsTruck") { tick ->
      tick.ego.vehicleType == VehicleType.TRUCK &&
          exists(tick.vehicles) { other ->
            other != tick.ego &&
                other.vehicleType == VehicleType.TRUCK &&
                eventually(tick) { tick ->
                  bind(tick.ego.lane) { lane1 ->
                    bind(tick.ego.lane.leftLane?.lane) { lane2 ->
                      freeze(tick) { t1 ->
                        M1(tick, other, lane1, lane2) &&
                            next(tick) { tick ->
                              until(tick, phi1 = { tick -> M1(tick, other, lane1, lane2) }) { tick
                                ->
                                freeze(tick) { t2 ->
                                  M2(tick, other, lane1, lane2) &&
                                      next(tick) { tick ->
                                        until(
                                            tick,
                                            phi1 = { tick -> M2(tick, other, lane1, lane2) },
                                        ) { tick ->
                                          freeze(tick) { t3 ->
                                            M3(tick, other, lane1, lane2) &&
                                                next(tick) { tick ->
                                                  until(
                                                      tick,
                                                      phi1 = { tick ->
                                                        M3(tick, other, lane1, lane2)
                                                      },
                                                  ) { tick ->
                                                    freeze(tick) { t4 ->
                                                      M4(tick, other, lane1, lane2) &&
                                                          next(tick) { tick ->
                                                            until(
                                                                tick,
                                                                phi1 = { tick ->
                                                                  M4(tick, other, lane1, lane2)
                                                                },
                                                            ) { tick ->
                                                              freeze(tick) { t5 ->
                                                                M5(tick, other, lane1, lane2) &&
                                                                    (t1 + 45 > t5) &&
                                                                    next(tick) { tick ->
                                                                      until(
                                                                          tick,
                                                                          phi1 = { tick ->
                                                                            M5(
                                                                                tick,
                                                                                other,
                                                                                lane1,
                                                                                lane2,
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
                      }
                    }
                  }
                }
          }
    }
