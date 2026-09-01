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

import tools.aqua.stars.core.tsc.builder.*
import tools.aqua.stars.data.av.dataclasses.Actor
import tools.aqua.stars.data.av.dataclasses.TickData
import tools.aqua.stars.data.av.dataclasses.TickDataDifferenceSeconds
import tools.aqua.stars.data.av.dataclasses.TickDataUnitSeconds

val tsc =
    tsc<Actor, TickData, TickDataUnitSeconds, TickDataDifferenceSeconds> {
      any("Blinker") {
        leaf("Left Blinker Eventually On") { condition(leftBlinkerEventuallyOn) }
        leaf("Right Blinker Eventually On") { condition(rightBlinkerEventuallyOn) }
        leaf("Crossed Lane Marking") { condition(crossedLaneMarking) }
        leaf("Drives Fast") { condition(drivesFast) }
        leaf("Steers Left") { condition(steersLeft) }
        leaf("Steers Right") { condition(steersRight) }
      }
    }
