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

package tools.aqua.stars.verbal.experiments.validation

import java.nio.file.Path
import java.nio.file.Paths

/**
 * Filesystem path to `src/test/resources/data`, which holds the manually-labelled CARLA recordings
 * used exclusively by the validation tests. Resolved from the test classpath so it is independent
 * of the working directory.
 */
val TEST_DATA_DIRECTORY: Path =
    Paths.get(
        checkNotNull(object {}.javaClass.getResource("/data")) {
              "Test data directory 'src/test/resources/data' is missing from the test resources."
            }
            .toURI()
    )
