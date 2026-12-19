package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

import org.firstinspires.ftc.teamcode.subsystems.Drive;

@TeleOp
public class Tele_op extends LinearOpMode {
    private DcMotorEx FrontLeft;
    private DcMotorEx FrontRight;
    private DcMotorEx BackLeft;
    private DcMotorEx BackRight;
    private DcMotor Intake;
    private DcMotor FlyWheel;
    private DcMotor Transfer;
    private CRServo servo1;
    boolean intake_forward = false;
    boolean intake_backward = false;
    double intake_speed = 1;

    Drive drivetrain = new Drive();

    @Override
    public void runOpMode() {
        FrontLeft = hardwareMap.get(DcMotorEx.class, "FrontLeft");
        FrontRight = hardwareMap.get(DcMotorEx.class, "FrontRight");
        BackLeft = hardwareMap.get(DcMotorEx.class, "BackLeft");
        BackRight = hardwareMap.get(DcMotorEx.class, "BackRight");
        Intake = hardwareMap.get(DcMotor.class, "Intake");
        FlyWheel = hardwareMap.get(DcMotor.class, "FlyWheel");
        Transfer = hardwareMap.get(DcMotor.class, "Transfer");
        servo1 = hardwareMap.get(CRServo.class, "servo");

        Intake.setDirection(DcMotorSimple.Direction.REVERSE);
        FlyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
        Transfer.setDirection(DcMotorSimple.Direction.REVERSE);
        drivetrain.init(FrontLeft, FrontRight, BackLeft, BackRight);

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
            if (gamepad1.xWasPressed()) {
                intake_forward = !intake_forward;
                if (intake_backward) intake_backward = false;
                if (intake_forward) {
                    Intake.setPower(intake_speed);
                } else {
                    Intake.setPower(0);
                }
            }
            if (gamepad1.yWasPressed()) {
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

            if (gamepad1.crossWasPressed()) {
                FlyWheel.setPower(intake_speed);
            }
            if (gamepad1.circleWasPressed()) {
                FlyWheel.setPower(0);
            }

            Transfer.setPower(gamepad1.right_trigger);


            telemetry.addData("Transfer", gamepad1.right_trigger);
            telemetry.addData("Transfer", Transfer.getPower());
            telemetry.addData("Intake Speed", intake_speed);
            servo1.setPower(gamepad1.right_stick_y);
            telemetry.update();
        }
    }
}