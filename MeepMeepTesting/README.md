# MeepMeep desktop preview

This standalone Java module uses the [Road Runner 1.0 MeepMeep fork](https://github.com/acmerobotics/MeepMeep)
and does not depend on TeamCode or deploy to the robot.

## Run

Sync Gradle in Android Studio, open
`src/main/java/org/firstinspires/ftc/meepmeeptesting/MeepMeepTesting.java`, and run
its `main()` method using the gutter Run button. Choose this desktop application
instead of the TeamCode Android run configuration.

Alternatively, from the repository root with JDK 17 or newer configured:

```sh
./gradlew :MeepMeepTesting:run
```

Compile without opening a window:

```sh
./gradlew :MeepMeepTesting:build
```

## Edit the preview

The preview copies **Blue Hive Auto** from `TeamCode`'s `RoadRunnerAuto.java`.
It starts at `(-59, 12, 180°)`, pauses to shoot, drives through `(-40, 60)`
and `(-59, 60)` for pickup, then travels through `(-33, 48)`, `(41, 45, 0°)`,
and `(40, 8)` before shooting at `(56, 8)`. The three 1-second pauses match
the robot route. Each shot previews the 3-second feed interval; hardware-dependent
flywheel spin-up time is omitted. Intake and gate actions are not simulated.
Edit the action builder in this module to try a path. Positions are inches;
angles passed to Road Runner are radians.
The background is the user-supplied BIOBUZZ image bundled at
`src/main/resources/fields/biobuzz.png`. It keeps its original orientation and
fills the square field without cropping. It loads from the classpath, so the
run configuration does not need a special working directory. Replace that PNG
to change the background. The image is a visual reference, not collision geometry;
clearance must be checked against the actual robot and field.

Constraints and the 18-by-18-inch robot size are preview settings. Update these
to match your measured robot. The preview uses symmetric acceleration, while
the robot drive currently has separate acceleration and deceleration limits;
simulation timing is approximate. It does not simulate mechanisms or traction.

Paths are independent copies: changes here do not update autonomous or tuning
code, and changes to robot paths are not automatically reflected here.
