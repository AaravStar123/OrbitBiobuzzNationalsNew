package org.firstinspires.ftc.teamcode.SUBSYSTEMS;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class DriveSubsystem {

    private final DcMotorEx frontleft, frontright, backleft, backright;

    public DriveSubsystem(HardwareMap hardwareMap) {
        frontleft  = hardwareMap.get(DcMotorEx.class, "fl");
        frontright = hardwareMap.get(DcMotorEx.class, "fr");
        backleft   = hardwareMap.get(DcMotorEx.class, "bl");
        backright  = hardwareMap.get(DcMotorEx.class, "br");

        frontleft.setDirection(DcMotorEx.Direction.FORWARD);
        backleft.setDirection(DcMotorEx.Direction.FORWARD);
        frontright.setDirection(DcMotorEx.Direction.REVERSE);
        backright.setDirection(DcMotorEx.Direction.REVERSE);

        frontleft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontright.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backleft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backright.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void drive(double forward, double strafe, double rotate) {
        drive(forward, strafe, rotate, 1.0);
    }

    public void drive(double forward, double strafe, double rotate, double maxPower) {

//        old one -
//        forward = Math.pow(forward, 3);
//        strafe  = Math.pow(strafe,  3) * 0.8;
//        rotate  = Math.pow(rotate,  3);

        double fl = forward + strafe + rotate;
        double bl = forward - strafe + rotate;
        double fr = forward - strafe - rotate;
        double br = forward + strafe - rotate;

        // Scale after normalization so combined inputs still respect the power limit.
        double max = Math.max(Math.max(Math.abs(fl), Math.abs(bl)),
                              Math.max(Math.abs(fr), Math.abs(br)));
        double scale = maxPower / Math.max(1.0, max);
        frontleft.setPower(fl * scale);
        frontright.setPower(fr * scale);
        backleft.setPower(bl * scale);
        backright.setPower(br * scale);
    }

    public void stop() {
        drive(0, 0, 0);
    }
}
