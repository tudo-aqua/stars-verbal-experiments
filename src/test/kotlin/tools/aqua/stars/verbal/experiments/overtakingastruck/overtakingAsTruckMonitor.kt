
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

val EGO_BEHIND_TRUCK : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Constraints
    tick.ego.distanceToFrontGreaterThan50Meters()   &&
// Actor Positions
            (tick.ego.lane.laneId == lane_orange.laneId) &&
            (tick.ego.isBehindOf(felix)) && (tick.ego.isRightOfEmpty()) && (tick.ego.isRightFrontOfEmpty()) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}

val EGO_CHANGING_LANE : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Constraints
    tick.ego.distanceToRightFrontGreaterThan50Meters()   &&
// Actor Positions
            (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isLeftBehindOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}

val EGO_CHANGING_LANE_OVERTAKING_NEXT : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Actor Positions
    (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isLeftOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}

val EGO_CHANGING_LANE_OVERTAKING_FRONT : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Actor Positions
    (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isLeftFrontOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}

val END : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Constraints
    tick.ego.distanceToBehindGreaterThan50Meters()   &&
// Actor Positions
            (tick.ego.lane.laneId == lane_orange.laneId) &&
            (tick.ego.isFrontOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            true}

val EGO_CHANGING_LANE_BACK : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Constraints
    tick.ego.distanceToRightBehindGreaterThan50Meters()   &&
// Actor Positions
            (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isLeftFrontOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}

val EGO_CHANGING_LANE_OVERTAKING_BEHIND : (TickData, Truck, Lane, Lane) -> Boolean = { tick, felix, lane_red, lane_orange ->
// Actor Positions
    (tick.ego.lane.laneId == lane_red.laneId) &&
            (tick.ego.isLeftBehindOf(felix)) &&
            (felix.lane.laneId == lane_orange.laneId) &&

// Lane Markings
            (lane_red.rightLaneMarking?.markingType == LaneMarkingType.Broken)&&
            (lane_orange.leftLaneMarking?.markingType == LaneMarkingType.Broken)&&
            true}


/** Generated Predicate Overtaking as Truck
 *
 * Generated with MPS:VeRBAL
 */
val overtakingAsTruckMonitor = predicate<TickData>("Overtaking as Truck") { tick ->
    eventually(tick) { tick ->
        exists(tick.vehicles) { felix ->
            (tick.ego is Truck) &&
                    (felix is Truck) && (felix != tick.ego) &&
                    bind(tick.ego.lane.road.lanes) { lane_red ->
                        bind(tick.ego.lane.road.lanes) { lane_orange ->
                            (lane_red != lane_orange)&&

                                    (abs(lane_red.laneId) == abs(lane_orange.laneId) - 1) &&
                                    (abs(lane_orange.laneId) == abs(lane_red.laneId) + 1) &&

                                    freeze(tick) { ego_behind_truck ->EGO_BEHIND_TRUCK(tick, felix, lane_red, lane_orange) &&
                                            next(tick) { tick ->
                                                until(tick, phi1={ tick ->
                                                    EGO_BEHIND_TRUCK(tick, felix, lane_red, lane_orange)
                                                }) { tick ->
                                                    freeze(tick) { ego_changing_lane ->EGO_CHANGING_LANE(tick, felix, lane_red, lane_orange) &&
                                                            next(tick) { tick ->
                                                                until(tick, phi1={ tick ->
                                                                    EGO_CHANGING_LANE(tick, felix, lane_red, lane_orange)
                                                                }) { tick ->
                                                                    freeze(tick) { ego_changing_lane_overtaking_behind ->EGO_CHANGING_LANE_OVERTAKING_BEHIND(tick, felix, lane_red, lane_orange) &&
                                                                            next(tick) { tick ->
                                                                                until(tick, phi1={ tick ->
                                                                                    EGO_CHANGING_LANE_OVERTAKING_BEHIND(tick, felix, lane_red, lane_orange)
                                                                                }) { tick ->
                                                                                    freeze(tick) { ego_changing_lane_overtaking_next ->EGO_CHANGING_LANE_OVERTAKING_NEXT(tick, felix, lane_red, lane_orange) &&
                                                                                            next(tick) { tick ->
                                                                                                until(tick, phi1={ tick ->
                                                                                                    EGO_CHANGING_LANE_OVERTAKING_NEXT(tick, felix, lane_red, lane_orange)
                                                                                                }) { tick ->
                                                                                                    freeze(tick) { ego_changing_lane_overtaking_front ->EGO_CHANGING_LANE_OVERTAKING_FRONT(tick, felix, lane_red, lane_orange) &&
                                                                                                            next(tick) { tick ->
                                                                                                                until(tick, phi1={ tick ->
                                                                                                                    EGO_CHANGING_LANE_OVERTAKING_FRONT(tick, felix, lane_red, lane_orange)
                                                                                                                }) { tick ->
                                                                                                                    freeze(tick) { ego_changing_lane_back ->EGO_CHANGING_LANE_BACK(tick, felix, lane_red, lane_orange) &&
                                                                                                                            next(tick) { tick ->
                                                                                                                                until(tick, phi1={ tick ->
                                                                                                                                    EGO_CHANGING_LANE_BACK(tick, felix, lane_red, lane_orange)
                                                                                                                                }) { tick ->
                                                                                                                                    freeze(tick) { end ->END(tick, felix, lane_red, lane_orange)
                                                                                                                                        ( end>= ego_changing_lane) &&(end < ego_changing_lane + 45) &&next(tick) {tick ->
                                                                                                                                            until(tick, phi1 = {tick -> END(tick, felix, lane_red, lane_orange)}) { tick ->
                                                                                                                                                true
                                                                                                                                            }}}}}}}}}}}}}}}}}}}}}}}
        }
    }
}