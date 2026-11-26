package org.firstinspires.ftc.robotcontroller;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp

public class Op_mode extends LinearOpMode {
    private DcMotor motorFrontLeft;
    //private DcMotor motorFrontRight;
    private DcMotor motorBackLeft;
    private DcMotor motorBackRight;
    private DcMotor motorIntake;
    private CRServo servo1;

    boolean intake_forward = false;
    boolean intake_backward = false;
    double intake_speed = 1;


    void drive(double x, double y, double zr) {
        motorFrontLeft.setPower(y+x+zr);
        //motorFrontRight.setPower(y+x-zr);
        motorBackLeft.setPower(y-x+zr);
        motorBackRight.setPower(y-x-zr);
    }
    @Override
    public void runOpMode() {
        motorFrontLeft = hardwareMap.get(DcMotor.class, "motorFrontLeft");
        //motorFrontRight = hardwareMap.get(DcMotor.class, "motorFrontRight");
        motorBackLeft = hardwareMap.get(DcMotor.class, "motorBackLeft");
        motorBackRight = hardwareMap.get(DcMotor.class, "motorBackRight");
        motorIntake = hardwareMap.get(DcMotor.class, "motorIntake");
        servo1 = hardwareMap.get(CRServo.class, "servo");

        //motorFrontRight.setDirection(DcMotorSimple.Direction.REVERSE);
        motorBackRight.setDirection(DcMotorSimple.Direction.REVERSE);
        motorIntake.setDirection(DcMotorSimple.Direction.REVERSE);

        motorFrontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        //motorFrontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorBackLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorBackRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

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
            drive(x, y, zr);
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
            telemetry.addData("MotorFrontLeft", motorFrontLeft.getCurrentPosition());
            telemetry.addData("MotorBackLeft", motorBackLeft.getCurrentPosition());
            telemetry.addData("MotorBackRight", motorBackRight.getCurrentPosition());
            telemetry.addData("Intake Speed", intake_speed);
            servo1.setPower(gamepad1.right_stick_y);
            telemetry.update();
        }
    }
}
