package org.firstinspires.ftc.teamcode.OPMODES;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.SUBSYSTEMS.DriveSubsystem;
import org.firstinspires.ftc.teamcode.SUBSYSTEMS.FlywheelSubsystem;
import org.firstinspires.ftc.teamcode.SUBSYSTEMS.IntakeTransferSubsystem;

@Config
@TeleOp(name = "Orbit TeleOp Scrimmage")
public class TeleOp_Scrimmage extends OpMode {
    private static final double START_RPM = 1000;
    public static volatile double TARGET_RPM = START_RPM;
    // Tune in Dashboard. With all four gains at zero the flywheel stays off.
    public static volatile double kP = 0;
    public static volatile double kI = 0;
    public static volatile double kD = 0;
    public static volatile double kF = 0;

    private static final double RPM_STEP_BIG = 100;
    private static final double RPM_STEP_SMALL = 50;

    private DriveSubsystem drive;
    private FlywheelSubsystem flywheel;
    private IntakeTransferSubsystem intake;
    private IntakeTransferSubsystem transfer;

    @Override
    public void init() {
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
        drive = new DriveSubsystem(hardwareMap);
        flywheel = new FlywheelSubsystem(hardwareMap);
        flywheel.init(hardwareMap);
        flywheel.stop();
        intake = new IntakeTransferSubsystem(hardwareMap);
        transfer = new IntakeTransferSubsystem(hardwareMap);
    }

    @Override
    public void init_loop() {
        telemetry.addLine("D-pad adjusts RPM. B stops the flywheel.");
        telemetry.addData("Target RPM at PLAY", START_RPM);
        telemetry.addData("Measured RPM", flywheel.getRPM());
    }

    @Override
    public void start() {
        // Dashboard variables can retain the previous run's values.
        TARGET_RPM = START_RPM;
        FtcDashboard.getInstance().updateConfig();
    }

    @Override
    public void loop() {
        double forward = -gamepad1.left_stick_y;
        double strafe = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;
        drive.drive(forward, strafe, rotate);

        boolean up = gamepad1.dpadUpWasPressed();
        boolean down = gamepad1.dpadDownWasPressed();
        boolean right = gamepad1.dpadRightWasPressed();
        boolean left = gamepad1.dpadLeftWasPressed();

        // Both controls use the same target. B takes priority over the D-pad.
        double dashboardRpm = TARGET_RPM;
        double targetRpm = dashboardRpm;
        if (gamepad1.b) {
            targetRpm = 0;
        } else if (up) {
            targetRpm += RPM_STEP_BIG;
        } else if (down) {
            targetRpm -= RPM_STEP_BIG;
        } else if (right) {
            targetRpm += RPM_STEP_SMALL;
        } else if (left) {
            targetRpm -= RPM_STEP_SMALL;
        }

        if (!Double.isFinite(targetRpm)) targetRpm = 0;
        targetRpm = Math.max(0, Math.min(targetRpm, flywheel.max_RPM));

        if (targetRpm == 0) {
            flywheel.stop();
        } else if (kP == 0 && kI == 0 && kD == 0 && kF == 0) {
            flywheel.stop();
            telemetry.addLine("Flywheel off. All PIDF gains are zero. Tune in Dashboard.");
        } else {
            flywheel.spinUp(targetRpm, kP, kI, kD, kF);
        }

        // Send D-pad changes and RPM limits back to Dashboard.
        boolean dashboardChanged = Double.compare(TARGET_RPM, dashboardRpm) != 0;
        if (targetRpm != dashboardRpm && (!dashboardChanged || targetRpm == 0)) {
            TARGET_RPM = targetRpm;
            FtcDashboard.getInstance().updateConfig();
        }

        if (gamepad1.right_trigger_pressed) {
            intake.intake();
            transfer.intake();
        }
        else if (gamepad1.left_trigger_pressed) {
            intake.reverseintake();
            transfer.reverseintake();
        }
        else {
            intake.stop();
            transfer.stop();
        }

        double measuredRpm = flywheel.getRPM();
        telemetry.addData("Target RPM", targetRpm);
        telemetry.addData("Measured RPM", measuredRpm);
        telemetry.addData("RPM error", targetRpm - measuredRpm);
    }

    @Override
    public void stop() {
        if (flywheel != null) flywheel.stop();
        if (drive != null) drive.stop();
        if (intake!= null) intake.stop();
        if (transfer!= null) transfer.stop();
    }
}
