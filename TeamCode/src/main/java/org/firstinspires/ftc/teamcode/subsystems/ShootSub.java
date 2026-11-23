package org.firstinspires.ftc.teamcode.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;

public class ShootSub {
    DcMotorEx intakeout;
    DcMotorEx intakein;
    DcMotorEx outtake;
    Servo block;
    Servo ramp;
    int r = 0;
    boolean lastB = false;

    public ShootSub(HardwareMap hardwareMap){
        intakeout = hardwareMap.get(DcMotorEx.class ,"intakeout");
        intakein = hardwareMap.get(DcMotorEx.class , "intakein");
        ramp = hardwareMap.get(Servo.class , "ramp");
        outtake = hardwareMap.get(DcMotorEx.class ,"outtake");
        block = hardwareMap.get(Servo.class , "block");

        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
        block.setDirection(Servo.Direction.FORWARD);

        outtake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        intakeout.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intakeout.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakein.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intakein.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


    }
    public void block(boolean Block){
        if(Block){
            block.setPosition(ValuesSub.BlockOut);
        }
        else{
            block.setPosition(ValuesSub.BlockIn);
        }
    }
    public void outtake(){
        double OuttakeRPM = (ValuesSub.TargetOuttake * ValuesSub.TicksPerRev)/60;
        double intinrpm = intakein.getVelocity();
        double intoutrpm = intakeout.getVelocity();
       if((intinrpm > 10 )|| (intoutrpm > 10)){
           outtake.setVelocity(0);
       }
       else{
           outtake.setVelocity(OuttakeRPM);
       }
    }
    public void intake(boolean Intake){
        double IntakeRPM = (ValuesSub.TargetIntake * ValuesSub.TicksPerRev)/60;
        if(Intake){
            intakeout.setVelocity(IntakeRPM);
            intakein.setVelocity(IntakeRPM);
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
    public DcMotorEx getMotorIn() {
        return intakein;
    }
    public DcMotorEx getMotorOut() {
        return intakeout;
    }
    public DcMotorEx getMotor() {
        return outtake;
    }
}
