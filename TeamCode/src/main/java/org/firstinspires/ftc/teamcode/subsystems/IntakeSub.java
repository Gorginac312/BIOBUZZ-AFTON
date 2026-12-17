package org.firstinspires.ftc.teamcode.subsystems;


import static com.pedropathing.ivy.commands.Commands.instant;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class IntakeSub {
    DcMotorEx intakeout;
    DcMotorEx intakein;
    Servo ramp;
    int r = 0;
    boolean lastB = false;
    double IntakeInRPM = (ValuesSub.TargetIntakeIn * ValuesSub.TicksPerRev)/60;
    double IntakeOutRPM = (ValuesSub.TargetIntakeOut * ValuesSub.TicksPerRev)/60;

    public IntakeSub(HardwareMap hardwareMap){
        intakeout = hardwareMap.get(DcMotorEx.class ,"intakeout");
        intakein = hardwareMap.get(DcMotorEx.class , "intakein");
        ramp = hardwareMap.get(Servo.class , "ramp");

        intakeout.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intakeout.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakein.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intakein.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakein.setVelocityPIDFCoefficients(250,0.0,90.0,18.55);
        intakeout.setVelocityPIDFCoefficients(23,0.0,10.0,15);


    }
    public void intake(boolean Intake){
        if(Intake){
            intakeout.setVelocity(IntakeOutRPM);
            intakein.setVelocity(IntakeInRPM);
        }
        else{
            intakeout.setPower(0);
            intakein.setPower(0);
        }

    }
    public void ramp(boolean Ramp){
        if(Ramp){
            ramp.setPosition(ValuesSub.RampOut);
        }
        else{
            ramp.setPosition(ValuesSub.RampIn);
        }
    }
    public void Reverse(boolean currentB) {
        if (currentB && !lastB) {
            if (r == 0) {
                intakein.setDirection(DcMotorSimple.Direction.REVERSE);
                intakeout.setDirection(DcMotorSimple.Direction.REVERSE);
                r = 1;
            }
            else {
                intakein.setDirection(DcMotorSimple.Direction.FORWARD);
                intakeout.setDirection(DcMotorSimple.Direction.FORWARD);
                r = 0;
            }
        }
        lastB = currentB;
    }
    public Command intakeAutoRamp() {
        return sequential(
                instant(() -> intakein.setVelocity(IntakeInRPM)),
                instant(() -> intakeout.setVelocity(IntakeOutRPM)),
                instant(() -> ramp.setPosition(ValuesSub.RampOut)),
                waitMs(3000)
        );
    }
    public Command intakeAuto() {
        return sequential(
                instant(() -> intakein.setVelocity(IntakeInRPM)),
                instant(() -> intakeout.setVelocity(IntakeOutRPM)),
                waitMs(6000),
                instant(() -> intakein.setVelocity(0)),
                instant(() -> intakeout.setVelocity(0))
        );
    }
    public Command rampSetModeOut() {
        return sequential(
                waitMs(3000),
                instant(() -> ramp.setPosition(ValuesSub.RampOut))

        );
    }
    public Command rampSetModeIn() {
        return sequential(
                instant(() -> ramp.setPosition(ValuesSub.RampIn))

        );
    }
    public Command intakeSetMode() {
        return sequential(
                waitMs(5000),
                instant(() -> intakein.setVelocity(IntakeInRPM)),
                instant(() -> intakeout.setVelocity(IntakeOutRPM))
        );
    }
    public Command intakeSetModeNoWait() {
        return sequential(
                instant(() -> intakein.setVelocity(IntakeInRPM)),
                instant(() -> intakeout.setVelocity(IntakeOutRPM))
        );
    }
    public Command intakeSetModeOffNoWait() {
        return sequential(
                instant(() -> intakein.setVelocity(0)),
                instant(() -> intakeout.setVelocity(0))
        );
    }
    public DcMotorEx getMotorIn() {
        return intakein;
    }
    public DcMotorEx getMotorOut() {
        return intakeout;
    }

}
