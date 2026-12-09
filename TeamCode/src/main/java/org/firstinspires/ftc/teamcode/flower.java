package org.firstinspires.ftc.teamcode;

import com.acmerobotics.roadrunner.Action;
import com.acmerobotics.roadrunner.InstantAction;
import com.acmerobotics.roadrunner.Pose2d;
import com.acmerobotics.roadrunner.Vector2d;
import com.acmerobotics.roadrunner.ftc.Actions;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.hardware.Servo;

/** Shoot, lower the flower bar for pickup, then cross to the opposite shooting position. */
@Autonomous(name = "flower", group = "5100")
public final class flower extends LinearOpMode {
    private static final int AUTO_SHOOTER_RPM = 1630;
    private static final double SHOOTER_SPIN_UP_TIMEOUT_SECONDS = 5.0;
    private static final double SHOOT_FEED_SECONDS = 3.0;
    private static final double INTAKE_PICKUP_POWER = 0.80;
    private static final double INTAKE_FEED_POWER = 0.80;
    private static final double GATE_OPEN_POSITION = 0.554;
    private static final double GATE_CLOSED_POSITION = 0.0;

    private static final double FLOWER_UP_POSITION = 0.5;
    private static final double FLOWER_DOWN_POSITION = 0.1;
    private static final double FLOWER_SETTLE_SECONDS = 0.5;

    @Override
    public void runOpMode() throws InterruptedException {
        // Route and mechanism timing follow the edited MeepMeepTesting preview.
        Pose2d startPose = new Pose2d(-59, 12, Math.toRadians(180));
        RobotHardware robot = new RobotHardware(hardwareMap);
        MecanumDrive drive = new MecanumDrive(hardwareMap, startPose);
        Servo flowerBar = hardwareMap.get(Servo.class, "flower");
        telemetry.addLine("Flower: initial shot, bar down for pickup, bar up, opposite-side shot.");
        telemetry.addData("Shooter target (wheel RPM)", AUTO_SHOOTER_RPM);
        telemetry.addLine("Each shot: wait up to 5 s for flywheel readiness, then intake forward for 3 s.");
        telemetry.addLine("Gate opens when the flywheel is ready and closes after shooting.");
        telemetry.update();
        try {
            robot.stopAll();
            flowerBar.setPosition(FLOWER_UP_POSITION);
            setGateOpen(robot, false);
            waitForStart();
            if (isStopRequested()) return;
            // Field positions in inches; headings in radians, positive counterclockwise.
            Actions.runBlocking(drive.actionBuilder(startPose)

                    // Shoot the preload before leaving the starting position.
                    .stopAndAdd(shoot(robot))
                    .waitSeconds(1)

                    .strafeToLinearHeading(new Vector2d(-23, 48), Math.toRadians(90))
                    // Lower the bar before driving into the flower with the intake running.
                    .stopAndAdd(new InstantAction(() -> flowerBar.setPosition(FLOWER_DOWN_POSITION)))
                    .waitSeconds(FLOWER_SETTLE_SECONDS)
                    .afterTime(0, new InstantAction(() -> robot.setIntakePower(INTAKE_PICKUP_POWER)))
                    .strafeTo(new Vector2d(-23, 60))
                    .waitSeconds(1)
                    .stopAndAdd(new InstantAction(() -> robot.setIntakePower(0)))
                    .waitSeconds(FLOWER_SETTLE_SECONDS)

                    // Retreat with the bar down, then raise it while crossing to the other side.
                    .strafeTo(new Vector2d(-23, 48))
                    .afterTime(0, new InstantAction(() -> flowerBar.setPosition(FLOWER_UP_POSITION)))
                    .strafeToLinearHeading(new Vector2d(41, 45), Math.toRadians(0))
                    .strafeTo(new Vector2d(40, 8))
                    .waitSeconds(1)
                    .strafeTo(new Vector2d(56, 8))
                    .stopAndAdd(shoot(robot))

                    .build());
        } finally {
            robot.stopAll();
            flowerBar.setPosition(FLOWER_UP_POSITION);
            setGateOpen(robot, false);
        }
    }

    private void setGateOpen(RobotHardware robot, boolean open) {
        robot.setStickPosition(open ? GATE_OPEN_POSITION : GATE_CLOSED_POSITION);
    }

    /** Keep the velocity feedback running on every Road Runner action update. */
    private Action shoot(RobotHardware robot) {
        // Each call creates a separate timer, started only when this shot begins.
        ElapsedTime timer = new ElapsedTime();
        boolean[] started = {false};
        boolean[] feeding = {false};
        return packet -> {
            if (!started[0]) {
                setGateOpen(robot, false);
                timer.reset();
                started[0] = true;
            }
            double elapsed = timer.seconds();
            double stageTimeout = feeding[0] ? SHOOT_FEED_SECONDS : SHOOTER_SPIN_UP_TIMEOUT_SECONDS;
            if (!opModeIsActive() || elapsed >= stageTimeout) {
                robot.setIntakePower(0);
                robot.setShooterRpm(0);
                robot.updateShooterLight(robot.getShooterRpm());
                setGateOpen(robot, false);
                return false;
            }

            robot.setShooterRpm(AUTO_SHOOTER_RPM);
            boolean ready = robot.updateShooterLight(robot.getShooterRpm());
            if (!feeding[0] && ready) {
                // Start the full feed interval only after reaching the target RPM tolerance.
                feeding[0] = true;
                timer.reset();
                setGateOpen(robot, true);
            }
            robot.setIntakePower(feeding[0] ? INTAKE_FEED_POWER : 0);
            packet.put("Shooting stage", feeding[0] ? "Feeding" : "Spin-up");
            packet.put("Stage elapsed (s)", timer.seconds());
            packet.put("Shooter measured (wheel RPM)", robot.getShooterRpm());
            packet.put("Shooter ready", ready);
            return true;
        };
    }
}
