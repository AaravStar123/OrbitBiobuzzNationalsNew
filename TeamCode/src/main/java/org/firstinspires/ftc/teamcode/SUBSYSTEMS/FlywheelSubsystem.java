/*package org.firstinspires.ftc.teamcode.SUBSYSTEMS;

import com.arcrobotics.ftclib.controller.PIDController;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.robotcore.external.navigation.CurrentUnit;

public class FlywheelSubsystem {
    // goBILDA 5203 bare motor, with the flywheel mounted 1:1.
    private static final double TICKS_PER_REV = 28;
    private static final double MAX_RPM = 6000;
    private static final long NO_MOTION_TIMEOUT_NS = 1_000_000_000L;

    private final DcMotorEx motor;
    private final VoltageSensor voltageSensor;
    private final PIDFCoefficients hubGains;
    private final PIDController pid = new PIDController(0, 0, 0);
    private boolean usingHubVelocity = true;
    private double targetRpm;
    private double measuredRpm;
    private double voltage;
    private double power;
    private long stationarySince;
    private String fault;
    private double faultCurrent;

    public FlywheelSubsystem(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, "flywheel");
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motor.setDirection(DcMotorSimple.Direction.REVERSE);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        stop();
        hubGains = motor.getPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    public void showSetup(Telemetry telemetry) {
        telemetry.addData("Flywheel port", motor.getConnectionInfo());
        telemetry.addData("Flywheel motor", motor.getMotorType().getName());
        telemetry.addData("Hub velocity PIDF", hubGains);
        telemetry.addData("Flywheel encoder ticks", getEncoderTicks());
    }

    private void setTargetRpm(double rpm) {
        if (!Double.isFinite(rpm) || rpm <= 0) {
            stop();
            return;
        }
        double newTarget = Math.min(rpm, MAX_RPM);
        if (newTarget != targetRpm) {
            fault = null;
            faultCurrent = Double.NaN;
            pid.reset();
            targetRpm = newTarget;
        }
    }

    // Call once per loop, even when the driver hasn't changed the target.
    public void spinUp(double rpm, double kP, double kI, double kD, double kF) {
        boolean useHub = kP == 0 && kI == 0 && kD == 0 && kF == 0;
        if (useHub != usingHubVelocity) {
            stop();
            motor.setMode(useHub ? DcMotor.RunMode.RUN_USING_ENCODER
                                 : DcMotor.RunMode.RUN_WITHOUT_ENCODER);
            usingHubVelocity = useHub;
        }

        setTargetRpm(rpm);
        measuredRpm = getMeasuredRpm();
        voltage = voltageSensor.getVoltage();
        if (targetRpm == 0) return;
        if (!Double.isFinite(measuredRpm) || !Double.isFinite(voltage) || voltage <= 0) {
            fault = "Invalid encoder or voltage reading";
            stop();
            return;
        }

        // Do not keep driving a stalled motor or one with no encoder feedback.
        if (measuredRpm != 0) {
            stationarySince = 0;
        } else if (stationarySince == 0) {
            stationarySince = System.nanoTime();
        } else if (System.nanoTime() - stationarySince >= NO_MOTION_TIMEOUT_NS) {
            fault = "No encoder motion for 1 s";
            faultCurrent = motor.getCurrent(CurrentUnit.AMPS);
            stop();
            return;
        }

        if (usingHubVelocity) {
            // The Hub takes encoder ticks per second and regulates power itself.
            motor.setVelocity(targetRpm * TICKS_PER_REV / 60.0);
            return;
        }

        pid.setPID(kP, kI, kD);
        // Limit the integral correction to 15% power before voltage compensation.
        double limit = kI == 0 ? 0 : 0.15 / Math.abs(kI);
        pid.setIntegrationBounds(-limit, limit);

        double feedforward = kF * (targetRpm / MAX_RPM);
        double correction = pid.calculate(measuredRpm, targetRpm);
        double requestedPower = (feedforward + correction) * 12.0 / voltage;
        if (!Double.isFinite(requestedPower)) {
            fault = "Invalid PIDF output";
            stop();
            return;
        }

        // Reduce power on overspeed without driving the flywheel backwards.
        power = Range.clip(requestedPower, 0, 1);
        motor.setPower(power);
    }

    public void addTelemetry(Telemetry telemetry) {
        if (fault != null) {
            telemetry.addData("Flywheel stopped", fault);
            telemetry.addData("Flywheel port", motor.getConnectionInfo());
            if (Double.isFinite(faultCurrent)) telemetry.addData("Current at stop (A)", faultCurrent);
        }
        telemetry.addData("Flywheel enabled", targetRpm > 0);
        telemetry.addData("Target RPM", targetRpm);
        telemetry.addData("Measured RPM", measuredRpm);
        telemetry.addData("RPM error", targetRpm - measuredRpm);
        telemetry.addData("Flywheel control", usingHubVelocity ? "Hub velocity" : "Custom PIDF");
        if (!usingHubVelocity) telemetry.addData("Flywheel power", power);
        telemetry.addData("Battery voltage", voltage);
    }

    public double getTargetRpm() {
        return targetRpm;
    }

    public double getMeasuredRpm() {
        return motor.getVelocity() * 60.0 / TICKS_PER_REV;
    }

    public int getEncoderTicks() {
        return motor.getCurrentPosition();
    }

    public void stop() {
        stationarySince = 0;
        targetRpm = 0;
        power = 0;
        if (usingHubVelocity) {
            motor.setVelocity(0);
        } else {
            motor.setPower(0);
        }
        pid.reset();
    }
}

 */

package org.firstinspires.ftc.teamcode.SUBSYSTEMS;


import com.arcrobotics.ftclib.controller.PIDController;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.VoltageSensor;

public class FlywheelSubsystem {

    public DcMotorEx shooter;

    public double max_RPM = 6000;

    private PIDController pid;

    private VoltageSensor voltageSensor;

    public FlywheelSubsystem(HardwareMap hardwareMap) {
    }

    public void init(HardwareMap hardwareMap){

        shooter = hardwareMap.get(DcMotorEx.class, "flywheel");
        shooter.setDirection(DcMotorSimple.Direction.REVERSE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        shooter.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        pid = new PIDController(0,0,0);
        voltageSensor = hardwareMap.voltageSensor.iterator().next();
    }


    public void spinUp (double rpm, double kP, double kI, double kD, double kF) {


        double targetRPM = rpm;
        double actualRPM = shooter.getVelocity() * 60.0 / 28; // Ticks/rev is 28 for bare motor;

        //Update PID values every tick
        pid.setPID(kP, kI, kD);

        //FeedForward
        double ff = kF * (targetRPM / max_RPM);

        //Voltage Compensation
        double voltageScale = 12.0 / voltageSensor.getVoltage();

        //Clamp
        double power = ff + pid.calculate(actualRPM, targetRPM);


        power *= voltageScale;


        power = Math.max(-1, Math.min(1, power));

        shooter.setPower(power);

    }

    public void stop() {
        shooter.setPower(0);
        pid.reset();
    }

    public double getRPM() {
        return shooter.getVelocity() * 60.0 / 28;
    }

}