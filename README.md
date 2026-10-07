# Reproduction artifact of "From Traffic Rules to Executable Monitors: A Visual DSL for Specifying and Checking Driving Requirements"

The reproduction data set contains the driving data from the CARLA simulator under `src/test/resources/recordings/` and the generated monitors and test logic under `src/test/kotlin/`.

Each recording directory contains the recorded driving data (`dynamic_data_*.zip`), the CARLA recorder log, and videos of the scenario from several camera perspectives.
The static map data of CARLA's `Town04` is shared by all recordings (`static_data_Town04.zip`).

## Reproduction of experiments

Each experiment is a JUnit test in `src/test/kotlin/Tests.kt` that evaluates the trigger and monitor of a traffic rule on one recording and checks the result against the expected verdict.

### Running the experiments via Docker (recommended)

Make sure the Docker daemon is running and Docker can be accessed as a non-root user according to the [instructions](https://docs.docker.com/engine/install/linux-postinstall/).

 1. Build the Docker image via `docker build -t reproduction .`
 2. Run the experiments via `docker run --rm reproduction`

### Running the experiments manually

Requires the following steps:

 1. Install a Java Development Kit of at least version 25
 2. Run `./gradlew test` inside the directory (on Windows: `gradlew.bat test`)

The result of each experiment is printed to the console.
A detailed report is written to `build/reports/tests/test/index.html`.
