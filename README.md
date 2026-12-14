# Army

Army is a Minecraft 1.12.2 mod for autonomous miniature RTS-style armies.

## Requirements

- Azul Zulu OpenJDK 25.0.5.1 or another Java 25 distribution
- Cleanroom 0.7.14-alpha development environment

The build uses the official [Cleanroom mod template](https://github.com/CleanroomMC/CleanroomModTemplate) at commit `1863fbb4267f2318ee5b3c8e137605c8b8c92c37`, with CleanroomGradle 0.22.0 and Gradle 9.8.1.

## Build and run

CleanroomGradle runs under Java 25 and uses a Java 8 toolchain for `reobfJar`. Install both JDKs and point Gradle at the Java 8 installation when it is not auto-detected:

```sh
./gradlew -Dorg.gradle.java.installations.paths="$JAVA8_HOME" build
./gradlew runClient
./gradlew runServer
```

The first invocation downloads the Gradle distribution and Minecraft development dependencies. Use the Gradle wrapper so the configured version is reproducible.
The first server launch may ask for offline-mode and EULA confirmation. The development run configuration uses offline mode and is intended for local testing.

Product scope is documented in [`docs/PRD_微型自主军团.md`](docs/PRD_微型自主军团.md). The staged implementation plan is in [`plans/DEVELOPMENT_PLAN.md`](plans/DEVELOPMENT_PLAN.md).
Project requirements and repository-specific agent instructions are summarized in [`Agent.md`](Agent.md).

## Push to GitHub

After committing local changes and configuring SSH credentials, run:

```sh
./scripts/push.sh
```

The script pushes the current branch to `origin` and sets its upstream. It does not create commits or force-update the remote.
