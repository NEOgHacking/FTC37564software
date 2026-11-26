package org.firstinspires.ftc.robotcontroller;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.CRServo;

@TeleOp

public class Two_Wheel extends LinearOpMode {
    private DcMotor motorFrontLeft;
    private DcMotor motorFrontRight;
    private CRServo servo1;

    void drive(double x, double y, double zr) {
        motorFrontLeft.setPower(y+zr);
        motorFrontRight.setPower(y-zr);
    }

    double prev_pos = 0;
    double prev_time = 0;
    double speed_calc() {
        double pos = motorFrontLeft.getCurrentPosition();
        double speed = (pos-prev_pos)/(time/prev_time);
        prev_pos = pos;
        prev_time = time;
        return speed;
    }
    @Override
    public void runOpMode() {
        motorFrontLeft = hardwareMap.get(DcMotor.class, "motorFrontLeft");
        motorFrontRight = hardwareMap.get(DcMotor.class, "motorFrontRight");
        servo1 = hardwareMap.get(CRServo.class, "servo");
        motorFrontLeft.setDirection(DcMotorSimple.Direction.REVERSE);

        motorFrontLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorFrontRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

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
            servo1.setPower(gamepad1.right_stick_y);
            double motor_speed = speed_calc();
            telemetry.addData("Speed: ", motor_speed);
            telemetry.update();
        }
    }
}
