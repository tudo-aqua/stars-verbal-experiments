# Reproduction artifact of "From Traffic Rules to Executable Monitors: A Visual DSL for Specifying and Checking Driving Requirements"

The reproduction data set contains the driving data from the CARLA simulator under `/recordings` and the generated monitors and test logic unter `/stars-verbal-experiments/src/test/kotlin/`.

## Reproduction of experiments

### Running the experiments via docker (recommended)

We provide docker scripts for Unix systems. 
Make sure the docker daemon is running, and docker can be accessed as a non-root user according to the [instructions](https://docs.docker.com/engine/install/linux-postinstall/). 
 1. Build Docker image via `docker build -t reproduction .`
 2. Run the experiment via `docker run reproduction` 


### Running the experiments manually (not recommended)

Requires the following steps:

- Install a Java runtime of at least v25
- Run `./gradlew run` inside the `stars-verbal-experiments` directory