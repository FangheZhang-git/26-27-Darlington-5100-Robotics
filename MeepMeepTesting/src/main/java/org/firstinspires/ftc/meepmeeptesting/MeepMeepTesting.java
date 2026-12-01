package org.firstinspires.ftc.meepmeeptesting;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.noahbres.meepmeep.MeepMeep;
import com.noahbres.meepmeep.roadrunner.DefaultBotBuilder;
import com.noahbres.meepmeep.roadrunner.entity.RoadRunnerBotEntity;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

/** Desktop-only path preview; does not load FTC hardware or robot OpModes. */
public final class MeepMeepTesting {
    public static void main(String[] args) {
        MeepMeep meepMeep = new MeepMeep(800);

        // Preview values only: inches, seconds, and radians. Adjust after tuning.
        RoadRunnerBotEntity robot = new DefaultBotBuilder(meepMeep)
                .setConstraints(50, 50, Math.PI, Math.PI, 13.483088305078)
                .setDimensions(18, 18)
                .build();

        // Heading points out the FRONT (intake); the REAR shooter faces heading + pi.
        // Blue-side diagonal counterpart: (x, y) -> (-x, -y), heading + 180 degrees.
        // The rear already faces the blue hive at the reflected starting pose.
        Pose2d startPose = new Pose2d(-59, 12, Math.toRadians(180));
        Vector2d pickup = new Vector2d(-59, 60);
        Vector2d shootingPosition = new Vector2d(52, 40);
        // Front faces right horizontally; rear shooter faces left.
        double shootingHeading = Math.toRadians(0);

        robot.runAction(robot.getDrive().actionBuilder(startPose)
                // Preview the first shot without moving or running any mechanisms.
                .waitSeconds(1)
                // Keep the intake facing west; approach, then drive into the pollen.
                .strafeTo(new Vector2d(-50, 60))
                .strafeTo(pickup)
                .waitSeconds(1)
                // Cross above the central structure and finish at exactly 0 degrees.
                .strafeToLinearHeading(shootingPosition, shootingHeading)
                .waitSeconds(1)
                .build());

        meepMeep.setBackground(loadFieldBackground())
                .setDarkMode(true)
                .setBackgroundAlpha(1.0f)
                .addEntity(robot)
                .start();
    }

    private static BufferedImage loadFieldBackground() {
        // Classpath resource works from Android Studio, Gradle, and packaged builds.
        try (InputStream stream = MeepMeepTesting.class.getResourceAsStream("/fields/biobuzz.png")) {
            if (stream == null) {
                throw new IllegalStateException("Missing field background: /fields/biobuzz.png");
            }
            BufferedImage image = ImageIO.read(stream);
            if (image == null) {
                throw new IllegalStateException("Cannot decode BIOBUZZ field background");
            }
            return image;
        } catch (IOException e) {
            throw new IllegalStateException("Cannot load BIOBUZZ field background", e);
        }
    }
}
