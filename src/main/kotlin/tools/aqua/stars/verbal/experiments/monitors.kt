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

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.logic.kcmftbl.firstorder.bind
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until

val TSP: (TickData) -> Boolean = { tick -> true }
val TLM: (TickData) -> Boolean = { tick -> true }
val TSM: (TickData) -> Boolean = { tick -> true }
val TEM: (TickData) -> Boolean = { tick -> true }
val TEP: (TickData) -> Boolean = { tick -> true }

val laneChange =
    predicate<TickData>("laneChange") { tick ->
      exists(tick.vehicles) { utku ->
        exists(tick.ego.lane.road.lanes) { lane ->
          eventually(tick) { tick ->
            bind(tick.currentTickUnit.tickSeconds) { tsp ->
              TSP(tick) and
                  next(tick) { tick ->
                    until(tick, phi1 = TSP) {
                      bind(tick.currentTickUnit.tickSeconds) { tlm ->
                        TLM(tick) and
                            (tlm > tsp + 1.0) and
                            (tlm < Double.MAX_VALUE) and
                            next(tick) { tick ->
                              until(tick, phi1 = TLM) {
                                bind(tick.currentTickUnit.tickSeconds) { tsm ->
                                  TSM(tick) and
                                      (tsm > tsp + 3.0) and
                                      (tsm < tsp + 5) and
                                      next(tick) { tick ->
                                        until(tick, phi1 = TSM) {
                                          bind(tick.currentTickUnit.tickSeconds) { tem ->
                                            TEM(tick) and
                                                (tem >= tsm) and
                                                (tem < tsm + 5) and
                                                next(tick) { tick ->
                                                  until(tick, phi1 = TEM) {
                                                    bind(tick.currentTickUnit.tickSeconds) { tep ->
                                                      TEP(tick) and
                                                          (tep >= tem) and
                                                          (tep < tem + 0.5) and
                                                          next(tick) { tick ->
                                                            until(tick, phi1 = TEP) { true }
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
