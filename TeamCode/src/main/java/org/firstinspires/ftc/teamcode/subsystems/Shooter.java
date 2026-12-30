package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.ColorRangeSensor;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;

public class Shooter {
    private DcMotorEx Flywheel;
    private DcMotorEx Transfer;
    private Servo TurretRot;
    private ColorRangeSensor ColorRange;
    public double speed = 0.75;
    public double speedPOL = 0.6;
    public double speedNEC = 0.8;
    public double position = 0.5;
    public double turnGain = 0.005;

    public void init(DcMotorEx motorFlywheel, DcMotorEx motorTransfer, Servo motorTurretRot, ColorRangeSensor ColorRange) {
        Flywheel = motorFlywheel;
        Transfer = motorTransfer;
        TurretRot = motorTurretRot;
        Flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        Flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        Transfer.setDirection(DcMotorSimple.Direction.REVERSE);
        TurretRot.setDirection(Servo.Direction.REVERSE);
        ColorRange.enableLed(true);
    }
    public void spinup() {
        Flywheel.setMotorEnable();
    }
    public void spindown() {
        Flywheel.setMotorDisable();
    }
    public void setSpeed() {
        Flywheel.setVelocity(speed * 2000);
    }
    public void turn(double amount) {
        position += amount * turnGain;
        TurretRot.setPosition(position);
    }
}
