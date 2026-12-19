package org.firstinspires.ftc.teamcode;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.CRServo;

import org.firstinspires.ftc.teamcode.subsystems.Drive;

@TeleOp
public class Op_mode extends LinearOpMode {
    private DcMotorEx motorFrontLeft;
    private DcMotorEx motorFrontRight;
    private DcMotorEx motorBackLeft;
    private DcMotorEx motorBackRight;
    private DcMotor motorIntake;
    private DcMotor motorFlyWheel;
    private CRServo servo1;
    boolean intake_forward = false;
    boolean intake_backward = false;
    double intake_speed = 1;

    Drive drivetrain = new Drive();

    @Override
    public void runOpMode() {
        motorFrontLeft = hardwareMap.get(DcMotorEx.class, "motorFrontLeft");
        motorFrontRight = hardwareMap.get(DcMotorEx.class, "motorFrontRight");
        motorBackLeft = hardwareMap.get(DcMotorEx.class, "motorBackLeft");
        motorBackRight = hardwareMap.get(DcMotorEx.class, "motorBackRight");
        motorIntake = hardwareMap.get(DcMotor.class, "motorIntake");
        motorFlyWheel = hardwareMap.get(DcMotor.class, "motorFlyWheel");
        servo1 = hardwareMap.get(CRServo.class, "servo");

        motorIntake.setDirection(DcMotorSimple.Direction.REVERSE);
        motorFlyWheel.setDirection(DcMotorSimple.Direction.REVERSE);
        drivetrain.init(motorFrontLeft, motorFrontRight, motorBackLeft, motorBackRight);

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
                    motorIntake.setPower(intake_speed);
                } else {
                    motorIntake.setPower(0);
                }
            }
            if (gamepad1.yWasPressed()) {
                intake_backward = !intake_backward;
                if (intake_forward) intake_forward = false;
                if (intake_backward) {
                    motorIntake.setPower(-intake_speed);
                } else {
                    motorIntake.setPower(0);
                }
            }
            if (gamepad1.leftBumperWasPressed()) {
                if (intake_speed > 0) intake_speed -= 0.05;
            }
            if (gamepad1.rightBumperWasPressed()) {
                if (intake_speed < 1) intake_speed += 0.05;
            }

            if (gamepad1.crossWasPressed()) {
                motorFlyWheel.setPower(intake_speed);
            }
            if (gamepad1.circleWasPressed()) {
                motorFlyWheel.setPower(0);
            }


            telemetry.addData("MotorFrontLeft", motorFrontLeft.getCurrentPosition());
            telemetry.addData("MotorBackLeft", motorBackLeft.getCurrentPosition());
            telemetry.addData("MotorBackRight", motorBackRight.getCurrentPosition());
            telemetry.addData("Intake Speed", intake_speed);
            servo1.setPower(gamepad1.right_stick_y);
            telemetry.update();
        }
    }
}
