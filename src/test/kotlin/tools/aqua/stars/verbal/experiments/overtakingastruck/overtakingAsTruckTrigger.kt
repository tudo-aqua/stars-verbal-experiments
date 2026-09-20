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

/** This file was generated with the MPS language Verbal
 *
 * WARNING: Do no change content of this file!
 * All changes will be overwritten on next generation.
 */

package tools.aqua.stars.verbal.experiments.overtakingastruck

import kotlin.math.abs
import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.*
import tools.aqua.stars.logic.kcmftbl.*
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until
import tools.aqua.stars.logic.kcmftbl.misc.bind
import tools.aqua.stars.logic.kcmftbl.misc.freeze

val START_TRIGGER : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_orange, lane_red ->
// Actor Positions
    (tick.ego.lane.laneId == lane_orange.laneId) &&
            (tick.ego.isBehindOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            true}

val NEXT_TO_TRIGGER : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_orange, lane_red ->
// Actor Positions
    (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isLeftOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}

val IN_FRONT_OF_TRIGGER : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_orange, lane_red ->
// Actor Positions
    (tick.ego.lane.laneId == lane_orange.laneId) &&
            (tick.ego.isFrontOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            true}


/** Generated Predicate Overtaking as Truck Trigger
 *
 * Generated with MPS:VeRBAL
 */
val overtakingAsTruckTrigger = predicate<TickData>("Overtaking as Truck Trigger") { tick ->
    eventually(tick) { tick ->
        exists(tick.vehicles) { felix ->
            (tick.ego is Truck) &&
                    (felix is Truck) && (felix != tick.ego) &&
                    bind(tick.ego.lane.road.lanes) { lane_orange ->
                        bind(tick.ego.lane.road.lanes) { lane_red ->
                            (lane_orange != lane_red)&&

                                    (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&
                                    (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&


                                    freeze(tick) { start ->START_TRIGGER(tick, felix, lane_orange, lane_red) &&
                                            next(tick) { tick ->
                                                eventually(tick){ tick ->
                                                    freeze(tick) { next_to ->NEXT_TO_TRIGGER(tick, felix, lane_orange, lane_red) &&
                                                            next(tick) { tick ->
                                                                eventually(tick){ tick ->
                                                                    freeze(tick) { in_front_of ->IN_FRONT_OF_TRIGGER(tick, felix, lane_orange, lane_red)
                                                                        next(tick) {tick ->
                                                                            until(tick, phi1 = {tick -> IN_FRONT_OF_TRIGGER(tick, felix, lane_orange, lane_red)}) { tick ->
                                                                                true
                                                                            }}}}}}}}}}}
        }
    }
}