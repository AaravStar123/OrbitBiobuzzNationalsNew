package org.firstinspires.ftc.teamcode.SUBSYSTEMS;

import com.qualcomm.robotcore.hardware.AnalogInput;
import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.Range;
import com.acmerobotics.dashboard.config.Config;
@Config
public class TurretSubsystem {
    private static final double MAX_VOLTS = 3.3;
    private static final double RATIO = 2;
    public static double kp = 0.01;
    private double targetAngle = 0;
    private final AnalogInput turretSensor;
    private final CRServo turretLeft;
    private final CRServo turretRight;

    public TurretSubsystem(HardwareMap hardwareMap) {
        turretSensor = hardwareMap.get(AnalogInput.class, "turretSensor");
        turretLeft = hardwareMap.get(CRServo.class, "turretLeft");
        turretRight = hardwareMap.get(CRServo.class, "turretRight");
        turretLeft.setDirection(DcMotorSimple.Direction.FORWARD);
        turretRight.setDirection(DcMotorSimple.Direction.FORWARD);
    }
    public void setPower(double power) {
        turretLeft.setPower(power);
        turretRight.setPower(power);
    }
    public void stop() {
        turretLeft.setPower(0);
        turretRight.setPower(0);
    }
    public double getAngle() {
        double servoAngle = turretSensor.getVoltage() / MAX_VOLTS * 360;
        double angle = servoAngle * RATIO;
        if (angle>=360) {
            angle= angle-360;
        }
        return angle;
    }
    public void setAngle(double angle) {
        targetAngle =angle;
    }
    public void update() {
        double error= targetAngle - getAngle();
        if (error > 180) error =error-360;
        if (error< -180) error= error + 360;
        setPower(Range.clip(kp*error, -0.5, 0.5));
    }
    public boolean isReady() {
        double error = targetAngle-getAngle();
        if (error>180) error=error-360;
        if (error< -180) error=error+360;
        return Math.abs(error)<3;
    }
}