package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.ColorRangeSensor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.ServoControllerEx;

import org.firstinspires.ftc.teamcode.subsystems.Drive;
import org.firstinspires.ftc.teamcode.subsystems.Shooter;

@TeleOp
public class Tele_op extends LinearOpMode {
    private DcMotorEx FrontLeft;
    private DcMotorEx FrontRight;
    private DcMotorEx BackLeft;
    private DcMotorEx BackRight;
    private DcMotorEx Intake;
    private DcMotorEx FlyWheel;
    private DcMotorEx Transfer;
    private Servo TurretRot;
    private ColorRangeSensor ColorRange;
    boolean intake_forward = false;
    boolean intake_backward = false;
    double intake_speed = 1;

    Drive drivetrain = new Drive();
    Shooter shooter = new Shooter();

    @Override
    public void runOpMode() {
        FrontLeft = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        FrontRight = hardwareMap.get(DcMotorEx.class, "FrontRight");
        BackLeft = hardwareMap.get(DcMotorEx.class, "BackLeft");
        BackRight = hardwareMap.get(DcMotorEx.class, "BackRight");
        Intake = hardwareMap.get(DcMotorEx.class, "Intake");
        FlyWheel = hardwareMap.get(DcMotorEx.class, "FlyWheel");
        Transfer = hardwareMap.get(DcMotorEx.class, "Transfer");
        TurretRot = hardwareMap.get(Servo.class, "servo");
        ColorRange = hardwareMap.get(ColorRangeSensor.class, "ColorRange");

        Intake.setDirection(DcMotorSimple.Direction.REVERSE);
        drivetrain.init(FrontLeft, FrontRight, BackLeft, BackRight);
        shooter.init(FlyWheel, Transfer, TurretRot, ColorRange);

        telemetry.addData("Status", "Initialized");
        telemetry.update();
        // Wait for the game to start (driver presses PLAY)
        waitForStart();

        // run until the end of the match (driver presses STOP)
        while (opModeIsActive()) {
            telemetry.addData("Status", "Running");

            double x = gamepad1.left_stick_x;
            double y = -gamepad1.left_stick_y;
            double zr = gamepad1.right_stick_x;
            drivetrain.move(x, y, zr);

            if (gamepad2.xWasPressed()) {
                intake_forward = !intake_forward;
                if (intake_backward) intake_backward = false;
                if (intake_forward) {
                    Intake.setPower(intake_speed);
                } else {
                    Intake.setPower(0);
                }
            }
            if (gamepad2.dpadDownWasPressed()) {
                intake_backward = !intake_backward;
                if (intake_forward) intake_forward = false;
                if (intake_backward) {
                    Intake.setPower(-intake_speed);
                } else {
                    Intake.setPower(0);
                }
            }
            if (gamepad1.leftBumperWasPressed()) {
                if (intake_speed > 0) intake_speed -= 0.05;
            }
            if (gamepad1.rightBumperWasPressed()) {
                if (intake_speed < 1) intake_speed += 0.05;
            }

            if (gamepad2.leftBumperWasPressed()) {
                if (shooter.speed > 0) shooter.speed -= 0.05;
            }
            if (gamepad2.rightBumperWasPressed()) {
                if (shooter.speed < 1) shooter.speed += 0.05;
            }

            if (gamepad2.crossWasPressed()) {
                shooter.setSpeed();
                shooter.spinup();
            }
            if (gamepad2.circleWasPressed()) {
                shooter.spindown();
            }
            
            shooter.turn(gamepad2.right_stick_x);

            Transfer.setPower(gamepad2.right_trigger);

            telemetry.addData("TurnGain", shooter.turnGain);
            telemetry.addData("ServoPos", TurretRot.getPosition());
            telemetry.addData("ShooterSpeed", shooter.speed);
            telemetry.addData("Flywheel speed", FlyWheel.getVelocity());
            telemetry.addData("Intake Speed", intake_speed);
            telemetry.update();
        }
    }
}