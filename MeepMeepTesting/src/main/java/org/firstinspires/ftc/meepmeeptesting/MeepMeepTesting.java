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

        // Match flower.java: front intake follows heading; rear shooter faces heading + pi.
        Pose2d startPose = new Pose2d(-59, 12, Math.toRadians(180));
        // Shooting readiness depends on hardware; preview only the 3-second feed interval.
        double shootPreviewSeconds = 3.0;
        double flowerSettleSeconds = 0.5;

        robot.runAction(robot.getDrive().actionBuilder(startPose)
                // Initial shot, then the same pause as the robot auto.
                .waitSeconds(shootPreviewSeconds)
                .waitSeconds(1)
                .strafeToLinearHeading(new Vector2d(-23, 48), Math.toRadians(90))
                //add bar down action

                .waitSeconds(flowerSettleSeconds)
                //add intake action while moving
                .strafeTo(new Vector2d(-23, 60))
                .waitSeconds(1)
                //finish intaking

                .waitSeconds(flowerSettleSeconds)
                .strafeTo(new Vector2d(-23, 48))
                //raise the bar while moving
                .strafeToLinearHeading(new Vector2d(41, 45), Math.toRadians(0))
                .strafeTo(new Vector2d(40, 8))
                .waitSeconds(1)
                .strafeTo(new Vector2d(56, 8))
                // Shoot from the opposite side.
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
