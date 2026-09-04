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

import kotlin.math.abs
import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.ContactSide
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.LaneMarkingType
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.logic.kcmftbl.firstorder.bind
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until

val TSP: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 ->
  tick.ego.leftBlinker // &&
  (abs(tick.ego.steeringAngle) < 0.01) &&
      (tick.ego.lane == lane1) &&
      (lane1.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
      (lane2.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
      (tick.vehicles.none {
        it.lane == lane2 &&
            it.positionOnLane < tick.ego.positionOnLane + 2.0 &&
            it.positionOnLane > tick.ego.positionOnLane - 2.0
      })
}

val TLM: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 ->
  tick.ego.leftBlinker &&
      (tick.ego.steeringAngle < 0.01) &&
      (tick.ego.lane == lane1) &&
      (lane1.leftLaneMarking?.markingType == LaneMarkingType.Broken) &&
      (lane2.rightLaneMarking?.markingType == LaneMarkingType.Broken) &&
      (tick.vehicles.none {
        it.lane == lane2 &&
            it.positionOnLane < tick.ego.positionOnLane + 2.0 &&
            it.positionOnLane > tick.ego.positionOnLane - 2.0
      })
}

val TSM: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 ->
  tick.ego.leftBlinker &&
      tick.ego.laneMarkingContacts.isNotEmpty() &&
      tick.ego.laneMarkingContacts.any {
        (it.laneId == lane1.laneId && it.side == ContactSide.LEFT) ||
            (it.laneId == lane2.laneId && it.side == ContactSide.RIGHT)
      }
}

val TEM: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 ->
  tick.ego.leftBlinker && tick.ego.lane == lane2 && tick.ego.laneMarkingContacts.isEmpty()
}

val TEP: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 ->
  !tick.ego.leftBlinker && tick.ego.lane == lane2
}

val laneChange =
    predicate<TickData>("laneChange") { tick ->
      exists(tick.ego.lane.road.lanes) { lane1 ->
        exists(tick.ego.lane.road.lanes) { lane2 ->
          (lane2 == lane1.leftLane?.lane) and
              eventually(tick) { tick ->
                bind(tick.currentTickUnit.tickSeconds) { tsp ->
                  TSP(tick, lane1, lane2) and
                      next(tick) { tick ->
                        until(tick, phi1 = { tick -> TSP(tick, lane1, lane2) }) { tick ->
                          bind(tick.currentTickUnit.tickSeconds) { tlm ->
                            TLM(tick, lane1, lane2) and
                                (tlm > tsp + 1.0) and
                                (tlm < Double.MAX_VALUE) and
                                next(tick) { tick ->
                                  until(tick, phi1 = { tick -> TLM(tick, lane1, lane2) }) { tick ->
                                    bind(tick.currentTickUnit.tickSeconds) { tsm ->
                                      TSM(tick, lane1, lane2) and
                                          (tsm > tsp + 3.0) and
                                          (tsm < tsp + 5) and
                                          next(tick) { tick ->
                                            until(tick, phi1 = { tick -> TSM(tick, lane1, lane2) }) { tick ->
                                              bind(tick.currentTickUnit.tickSeconds) { tem ->
                                                TEM(tick, lane1, lane2) and
                                                    (tem >= tsm) and
                                                    (tem < tsm + 5) and
                                                    next(tick) { tick ->
                                                      until(tick, phi1 = { tick -> TEM(tick, lane1, lane2) }) { tick ->
                                                        bind(tick.currentTickUnit.tickSeconds) { tep ->
                                                          TEP(tick, lane1, lane2) and
                                                              (tep >= tem) and
                                                              (tep < tem + 0.5) and
                                                              next(tick) { tick ->
                                                                until(tick, phi1 = { tick -> TEP(tick, lane1, lane2) }) { tick ->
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
