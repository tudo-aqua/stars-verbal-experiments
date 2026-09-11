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

import tools.aqua.stars.core.evaluation.Predicate.Companion.predicate
import tools.aqua.stars.data.av.dataclasses.ContactSide
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.logic.kcmftbl.future.eventually
import tools.aqua.stars.logic.kcmftbl.future.next
import tools.aqua.stars.logic.kcmftbl.future.until
import tools.aqua.stars.logic.kcmftbl.misc.freeze

private val M1: (TickData) -> Boolean = { tick -> tick.ego.effVelocityInKmPH > 10 }

private val M2: (TickData) -> Boolean = { tick ->
  tick.ego.effVelocityInKmPH <= 10 &&
      tick.ego.laneMarkingContacts.any {
        it.laneId == tick.ego.lane.laneId && it.side == ContactSide.LEFT
      }
}

val emergencyLaneMonitor =
    predicate<TickData>("emergencyLane") { tick ->
      eventually(tick) { tick ->
        freeze(tick) { t1 ->
          M1(tick) &&
              next(tick) { tick ->
                until(tick, phi1 = { tick -> M1(tick) }) { tick ->
                  freeze(tick) { t2 ->
                    M2(tick) && until(tick, phi1 = { tick -> M2(tick) }) { tick -> true }
                  }
                }
              }
        }
      }
    }
