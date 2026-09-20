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

package tools.aqua.stars.verbal.experiments.emergencylane

/** This file was generated with the MPS language Verbal
 *
 * WARNING: Do no change content of this file!
 * All changes will be overwritten on next generation.
 */

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.Actor
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.LaneMarkingType
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.logic.kcmftbl.*
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until
import tools.aqua.stars.logic.kcmftbl.misc.bind
import tools.aqua.stars.logic.kcmftbl.misc.freeze
import tools.aqua.stars.verbal.experiments.emergencylane.START_TRIGGER
import kotlin.math.abs

val START_TRIGGER : (TickData, Lane, Lane) -> Boolean = { tick, lane_orange, lane_red ->
// Actor Positions
    (tick.ego.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            true}

val END_TRIGGER : (TickData, Lane, Lane) -> Boolean = { tick, lane_orange, lane_red ->
// Actor Positions
    (tick.ego.lane.laneId == lane_red.laneId) &&

// Lane Markings
            true}


/** Generated Predicate Lane Change Trigger
 *
 * Generated with MPS:VeRBAL
 */
val emergencyLaneTrigger = predicate<TickData>("Lane Change Trigger") { tick ->
    eventually(tick) { tick ->
        (tick.ego is Actor) &&
                bind(tick.ego.lane.road.lanes) { lane_orange ->
                    bind(tick.ego.lane.road.lanes) { lane_red ->
                        (lane_orange != lane_red)&&

                                (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&
                                (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&

                                freeze(tick) { start ->START_TRIGGER(tick, lane_orange, lane_red) &&
                                        next(tick) { tick ->
                                            until(tick, phi1={ tick ->
                                                START_TRIGGER(tick, lane_orange, lane_red)
                                            }) { tick ->
                                                END_TRIGGER(tick, lane_orange, lane_red)
                                                next(tick) {tick ->
                                                    until(tick, phi1 = {tick -> END_TRIGGER(tick, lane_orange, lane_red)}) { tick ->
                                                        true
                                                    }}}}}}}
    }
}