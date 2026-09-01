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
import tools.aqua.stars.logic.kcmftbl.future.eventually

val leftBlinkerEventuallyOn =
    predicate<TickData>("leftBlinkerEventuallyOn") { tickData ->
      eventually(tickData) { it.ego.leftBlinker }
    }

val rightBlinkerEventuallyOn =
    predicate<TickData>("rightBlinkerEventuallyOn") { tickData ->
      eventually(tickData) { it.ego.rightBlinker }
    }

val crossedLaneMarking =
    predicate<TickData>("crossedLaneMarking") { tickData ->
      eventually(tickData) { it.ego.laneMarkingContacts.isNotEmpty() }
    }

val drivesFast =
    predicate<TickData>("drivesFast") { tickData ->
      eventually(tickData) { it.ego.effVelocityInKmPH > 30 }
    }

val steersLeft =
    predicate<TickData>("steersLeft") { tickData ->
      eventually(tickData) { it.ego.steeringAngle < 0 }
    }

val steersRight =
    predicate<TickData>("steersRight") { tickData ->
      eventually(tickData) { it.ego.steeringAngle > 0 }
    }
