package org.firstinspires.ftc.teamcode.SUBSYSTEMS;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class IntakeTransferSubsystem {
    private static final double INTAKE_POWER = 1;
    private static final double TRANSFER_POWER = 1;

    private final DcMotorEx transfer;
    private final DcMotorEx intake;

    public IntakeTransferSubsystem(HardwareMap hardwareMap) {
        intake = hardwareMap.get(DcMotorEx.class, "intake");
        transfer = hardwareMap.get(DcMotorEx.class, "transfer");

        // Use REVERSE on any motor that moves game pieces outward during collect().
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        transfer.setDirection(DcMotorSimple.Direction.REVERSE);
        stop();
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        transfer.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
    }

    public void intake() {
        intake.setPower(INTAKE_POWER);
        transfer.setPower(TRANSFER_POWER);
    }

    public void reverseintake() {
        intake.setPower(-INTAKE_POWER);
        transfer.setPower(-TRANSFER_POWER);
    }

    public void stop() {
        intake.setPower(0);
        transfer.setPower(0);
    }
}
