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

package tools.aqua.stars.verbal.experiments.lanechange

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.logic.kcmftbl.firstorder.bind
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until

private val S1: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 -> tick.ego.lane.laneId == lane1.laneId }

private val S2: (TickData, Lane, Lane) -> Boolean = { tick, lane1, lane2 -> tick.ego.lane.laneId == lane2.laneId }

val laneChangeTrigger =
    predicate<TickData>("laneChange") { tick ->
      exists(tick.ego.lane.road.lanes) { lane1 ->
        exists(tick.ego.lane.road.lanes) { lane2 ->
          (lane2.laneId == lane1.leftLane?.lane?.laneId) &&
              eventually(tick) { tick ->
                bind(tick.currentTickUnit.tickSeconds) { t1 ->
                  S1(tick, lane1, lane2) &&
                      next(tick) { tick ->
                        until(tick, phi1 = { tick -> S1(tick, lane1, lane2) }) { tick ->
                          bind(tick.currentTickUnit.tickSeconds) { t2 ->
                            S2(tick, lane1, lane2) &&
                                next(tick) { tick ->
                                  until(tick, phi1 = { tick -> S2(tick, lane1, lane2) }) { tick ->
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

val laneChangeTriggerTest =
    predicate<TickData>("laneChange") { tick ->
      exists(tick.ego.lane.road.lanes) { lane1 ->
        exists(tick.ego.lane.road.lanes) { lane2 ->
          (lane2 == lane1.leftLane?.lane) &&
              eventually(tick) { tick ->
                S1(tick, lane1, lane2) &&
                    until(tick, phi1 = { tick -> S1(tick, lane1, lane2) }) { tick ->
                      S2(tick, lane1, lane2)
                    }
              }
        }
      }
    }
