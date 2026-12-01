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

The blue-side preview is the diagonal counterpart of the red route: positions
map from `(x, y)` to `(-x, -y)` and headings rotate by `180°`.
It starts at `(-59, 12, 180°)`, with the rear shooter facing the blue hive.
It pauses for the initial shot, keeps the front intake facing west at `180°`,
drives through `(-50, 60)` into the top-left pickup at `(-59, 60)`, and pauses.
It then crosses above the central structure to the right shooting position
`(52, 40)` at exactly `0°` (front right, rear shooter left), and
pauses again. All pauses are visual placeholders; no mechanism actions run.
Edit the action builder in this module to try other paths. Positions are inches;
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
The matching robot route is enabled as `Blue Hive Auto` in the Driver Station.
