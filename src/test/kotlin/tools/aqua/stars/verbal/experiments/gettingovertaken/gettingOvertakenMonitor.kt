package tools.aqua.stars.verbal.experiments.gettingovertaken

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.Vehicle
import tools.aqua.stars.logic.kcmftbl.firstorder.bind
import tools.aqua.stars.logic.kcmftbl.firstorder.exists
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until


val M1: (TickData, Vehicle, Lane, Lane) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane == lane1 &&
      otherVehicle.lane == lane2 &&
      otherVehicle.boundingBox.toBoundingBox2D().isBehindOf(tick.ego.boundingBox.toBoundingBox2D())
}

val M2: (TickData, Vehicle, Lane, Lane) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane == lane1 &&
      otherVehicle.lane == lane2 &&
      otherVehicle.boundingBox
        .toBoundingBox2D()
        .isParallelTo(tick.ego.boundingBox.toBoundingBox2D()) &&
      tick.ego.acceleration.magnitude() == 0.0
}

val M3: (TickData, Vehicle, Lane, Lane) -> Boolean = { tick, other, lane1, lane2 ->
  val otherVehicle = tick.vehicles.first { it.id == other.id }

  tick.ego.lane == lane1 &&
      otherVehicle.lane == lane2 &&
      otherVehicle.boundingBox.toBoundingBox2D().isInFrontOf(tick.ego.boundingBox.toBoundingBox2D())
}

val gettingOvertakenMonitor =
  predicate<TickData>("gettingOvertaken") { tick ->
    exists(tick.vehicles) { other ->
      exists(tick.ego.lane.road.lanes) { lane1 ->
        exists(tick.ego.lane.road.lanes) { lane2 ->
          (lane2 == lane1.leftLane?.lane) &&
              eventually(tick) { tick ->
                bind(tick.currentTickUnit.tickSeconds) { t1 ->
                  T1(tick, other, lane1, lane2) &&
                      next(tick) { tick ->
                        until(tick, phi1 = { tick -> T1(tick, other, lane1, lane2) }) { tick ->
                          bind(tick.currentTickUnit.tickSeconds) { t2 ->
                            T2(tick, other, lane1, lane2) &&
                                next(tick) { tick ->
                                  until(tick, phi1 = { tick -> T2(tick, other, lane1, lane2) }) { tick ->
                                    bind(tick.currentTickUnit.tickSeconds) { t3 ->
                                      T3(tick, other, lane1, lane2) &&
                                          next(tick) { tick ->
                                            until(
                                              tick,
                                              phi1 = { tick -> T3(tick, other, lane1, lane2) },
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
