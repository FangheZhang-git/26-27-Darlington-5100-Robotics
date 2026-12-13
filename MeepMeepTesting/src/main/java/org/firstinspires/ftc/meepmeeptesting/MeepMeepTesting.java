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

        // Copy of Blue Hive Auto in RoadRunnerAuto.java; headings follow the front intake.
        Pose2d startPose = new Pose2d(-59, 12, Math.toRadians(180));
        // Preview the feed interval only; flywheel readiness depends on robot hardware.
        double shootPreviewSeconds = 3.0;
        robot.runAction(robot.getDrive().actionBuilder(startPose)
                .waitSeconds(shootPreviewSeconds)
                .waitSeconds(1)
                .strafeTo(new Vector2d(-40, 60))
                // Intake runs on the robot during this pickup segment.
                .strafeTo(new Vector2d(-59, 60))
                .waitSeconds(1)
                .strafeTo(new Vector2d(-33, 48))
                .strafeToLinearHeading(new Vector2d(35, 45), Math.toRadians(0))
                .strafeTo(new Vector2d(35, 8))
                .waitSeconds(1)
                .strafeTo(new Vector2d(56, 8))
                .waitSeconds(shootPreviewSeconds)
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
