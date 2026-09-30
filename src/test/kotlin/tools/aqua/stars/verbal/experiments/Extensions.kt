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
import tools.aqua.stars.data.av.dataclasses.Actor
import tools.aqua.stars.data.av.dataclasses.ContactSide
import tools.aqua.stars.data.av.dataclasses.Lane
import tools.aqua.stars.data.av.dataclasses.Road
import tools.aqua.stars.data.av.dataclasses.Vehicle

fun Lane.successorRoads(n: Int): List<Road> {
  if (n <= 0) return emptyList()
  return successorLanes.map { it.lane.road } +
      successorLanes.flatMap { it.lane.successorRoads(n - 1) }
}

fun Lane.predecessorRoads(n: Int): List<Road> {
  if (n <= 0) return emptyList()
  return predecessorLanes.map { it.lane.road } +
      predecessorLanes.flatMap { it.lane.predecessorRoads(n - 1) }
}

fun Vehicle.leftIndicatorOn() = leftBlinker

fun Vehicle.indicatorOff() = !leftBlinker && !rightBlinker

fun Vehicle.noSteering() = abs(steeringAngle) < 0.01

fun Vehicle.steerLeft() = true // steeringAngle < -0.01 TODO

fun Vehicle.noAcceleration() =
    currentTick.previousTick
        ?.vehicles
        ?.firstOrNull { other -> other == this }
        ?.let { (effVelocityInKmPH - it.effVelocityInKmPH) <= 1.0 } ?: true

fun Actor.isRightOfEmpty() =
    currentTick.vehicles.none {
      it.lane.laneId == lane.leftLane?.lane?.laneId &&
          it.boundingBox.toBoundingBox2D().isParallelTo(boundingBox.toBoundingBox2D())
    }

fun Actor.isRightOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.leftLane?.lane?.laneId &&
        other.boundingBox.toBoundingBox2D().isParallelTo(boundingBox.toBoundingBox2D())

fun Actor.isLeftOfEmpty() =
    currentTick.vehicles.none {
      it.lane.laneId == lane.rightLane?.lane?.laneId &&
          it.boundingBox.toBoundingBox2D().isParallelTo(boundingBox.toBoundingBox2D())
    }

fun Actor.isLeftOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.rightLane?.lane?.laneId &&
        other.boundingBox.toBoundingBox2D().isParallelTo(boundingBox.toBoundingBox2D())

fun Actor.isBehindOfEmpty() =
    currentTick.vehicles.none {
      it.lane.laneId == lane.laneId &&
          it.boundingBox.toBoundingBox2D().isInFrontOf(boundingBox.toBoundingBox2D())
    }

fun Actor.isBehindOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.laneId &&
        boundingBox.toBoundingBox2D().isBehindOf(other.boundingBox.toBoundingBox2D())

fun Actor.isLeftBehindOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.rightLane?.lane?.laneId &&
        boundingBox.toBoundingBox2D().isBehindOf(other.boundingBox.toBoundingBox2D())

fun Actor.isRightBehindOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.leftLane?.lane?.laneId &&
        boundingBox.toBoundingBox2D().isBehindOf(other.boundingBox.toBoundingBox2D())

fun Actor.isFrontOfEmpty() = currentTick.vehicles.none { isFrontOf(it) }

fun Actor.isFrontOf(other: Actor) = other.isBehindOf(this)

fun Actor.isLeftFrontOfEmpty() = currentTick.vehicles.none { isLeftFrontOf(it) }

fun Actor.isLeftFrontOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.rightLane?.lane?.laneId &&
        boundingBox.toBoundingBox2D().isInFrontOf(other.boundingBox.toBoundingBox2D())

fun Actor.isRightFrontOfEmpty() = currentTick.vehicles.none { isRightFrontOf(it) }

fun Actor.isRightFrontOf(other: Actor) =
    (other.lane.road.id == lane.road.id ||
        other.lane.road.id in lane.successorRoads(3).map { it.id } ||
        lane.road.id in other.lane.successorRoads(3).map { it.id }) &&
        other.lane.laneId == lane.leftLane?.lane?.laneId &&
        boundingBox.toBoundingBox2D().isInFrontOf(other.boundingBox.toBoundingBox2D())

fun Actor.min50mDistToFront() =
    (currentTick.vehicles
        .filter {
          it.lane == lane &&
              it.boundingBox.toBoundingBox2D().isInFrontOf(boundingBox.toBoundingBox2D())
        }
        .minOfOrNull { (it.boundingBox.bottomLeftBack - boundingBox.bottomLeftFront).magnitude() }
        ?: Double.MAX_VALUE) >= 50.0

fun Actor.min50mDistToBehind() =
    (currentTick.vehicles
        .filter {
          it.lane == lane &&
              it.boundingBox.toBoundingBox2D().isBehindOf(boundingBox.toBoundingBox2D())
        }
        .minOfOrNull { (boundingBox.bottomLeftBack - it.boundingBox.bottomLeftFront).magnitude() }
        ?: Double.MAX_VALUE) >= 50.0

fun Actor.min50mDistToRightBehind() =
    (currentTick.vehicles
        .filter {
          it.lane == lane.rightLane?.lane &&
              it.boundingBox.toBoundingBox2D().isBehindOf(boundingBox.toBoundingBox2D())
        }
        .minOfOrNull { (boundingBox.bottomRightBack - it.boundingBox.bottomLeftFront).magnitude() }
        ?: Double.MAX_VALUE) >= 50.0

fun Actor.min50mDistToRightFront() =
    (currentTick.vehicles
        .filter {
          it.lane == lane.rightLane?.lane &&
              it.boundingBox.toBoundingBox2D().isInFrontOf(boundingBox.toBoundingBox2D())
        }
        .minOfOrNull { (it.boundingBox.bottomLeftBack - boundingBox.bottomRightFront).magnitude() }
        ?: Double.MAX_VALUE) >= 50.0

fun Actor.touchLeftMarking() =
    laneMarkingContacts.any { (it.laneId == lane.laneId && it.side == ContactSide.LEFT) }

fun Actor.touchRightMarking() =
    laneMarkingContacts.any { (it.laneId == lane.laneId && it.side == ContactSide.RIGHT) }
