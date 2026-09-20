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
import kotlin.math.abs

val START : (TickData, Actor, Lane, Lane) -> Boolean = { tick, utku, lane_red, lane_orange ->
// Constraints
    tick.ego.velocity > 10
            &&
// Actor Positions
            (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isBehindOf(utku)) &&
            (utku.lane.laneId == lane_red.laneId) &&

// Lane Markings
            true}

val EMERGENCY_LANE : (TickData, Actor, Lane, Lane) -> Boolean = { tick, utku, lane_red, lane_orange ->
// Constraints
    tick.ego.touchesLaneMarkingLeft()   &&
            tick.ego.velocity <= 10
            &&
            utku.velocity <= 10
            &&
// Actor Positions
            (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isBehindOf(utku)) &&
            (utku.lane.laneId == lane_red.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}


/** Generated Predicate Emergency Lane in Traffic Jam
 *
 * Generated with MPS:VeRBAL
 */
val emergencyLaneMonitor = predicate<TickData>("Emergency Lane in Traffic Jam") { tick ->
    eventually(tick) { tick ->
        exists(tick.vehicles) { utku ->
            (tick.ego is Actor) &&
                    (Utku is Actor) && (utku != tick.ego) &&
                    bind(tick.ego.lane.road.lanes) { lane_red ->
                        bind(tick.ego.lane.road.lanes) { lane_orange ->
                            (lane_red != lane_orange)&&

                                    (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&
                                    (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&

                                    freeze(tick) { start ->START(tick, utku, lane_red, lane_orange) &&
                                            next(tick) { tick ->
                                                until(tick, phi1={ tick ->
                                                    START(tick, utku, lane_red, lane_orange)
                                                }) { tick ->
                                                    EMERGENCY_LANE(tick, utku, lane_red, lane_orange)
                                                    next(tick) {tick ->
                                                        until(tick, phi1 = {tick -> EMERGENCY_LANE(tick, utku, lane_red, lane_orange)}) { tick ->
                                                            true
                                                        }}}}}}}
        }
    }
}