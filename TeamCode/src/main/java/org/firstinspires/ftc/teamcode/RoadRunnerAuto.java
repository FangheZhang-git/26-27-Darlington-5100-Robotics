package org.firstinspires.ftc.teamcode;

import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

/** Blue-side autonomous motion route, matching the MeepMeep preview. */
@Autonomous(name = "Blue Hive Auto", group = "5100")
public final class RoadRunnerAuto extends LinearOpMode {
    @Override
    public void runOpMode() throws InterruptedException {
        // Blue-side counterpart of the red route; heading points out the front intake.
        Pose2d startPose = new Pose2d(-59, 12, Math.toRadians(180));
        Vector2d pickup = new Vector2d(-59, 40);
        Vector2d shootingPosition = new Vector2d(52, 40);
        // Front faces right horizontally; rear shooter faces left.
        double shootingHeading = Math.toRadians(0);
        MecanumDrive drive = new MecanumDrive(hardwareMap, startPose);
        telemetry.addLine("Blue route: initial shot pause, top-left pickup, right shooting position.");
        telemetry.addLine("Motion only; intake and shooter actions are not configured.");
        telemetry.update();
        waitForStart();
        if (isStopRequested()) return;
        try {
            // Field positions in inches; headings in radians, positive counterclockwise.
            Actions.runBlocking(drive.actionBuilder(startPose)
                    // Placeholder for the initial shot; no mechanism actions yet.
                    .waitSeconds(1)
                    // Keep the intake facing west; approach, then drive into the pollen.
                    .strafeTo(new Vector2d(-40, 40))
                    .strafeTo(new Vector2d(-59, 40))
                    .waitSeconds(1)
                    // Cross above the central structure and finish at exactly 0 degrees.
                    .strafeTo(new Vector2d(-33, 33))
                    .strafeToLinearHeading(new Vector2d(41, 30), Math.toRadians(0))
                    .strafeTo(new Vector2d(40,-1))
                    .waitSeconds(1)
                    .strafeTo(new Vector2d(56, -1))
                    .build());
        } finally {
            drive.leftFront.setPower(0);
            drive.leftBack.setPower(0);
            drive.rightFront.setPower(0);
            drive.rightBack.setPower(0);
        }
    }
}
