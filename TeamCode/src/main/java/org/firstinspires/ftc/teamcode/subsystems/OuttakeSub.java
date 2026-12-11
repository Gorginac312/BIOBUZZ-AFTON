package org.firstinspires.ftc.teamcode.subsystems;


import static android.os.SystemClock.sleep;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.teamcode.subsystems.ValuesSub;
import com.pedropathing.ivy.Command;

import static com.pedropathing.ivy.commands.Commands.*;
import static com.pedropathing.ivy.groups.Groups.sequential;
public class OuttakeSub {
    DcMotorEx outtake;
    Servo block;
    double OuttakeRPM = (ValuesSub.TargetOuttake * ValuesSub.TicksPerRev)/60;
    double OuttakeRPM2 = OuttakeRPM - (250*ValuesSub.TicksPerRev)/60;
    IntakeSub intake;

    public OuttakeSub(HardwareMap hardwareMap){
        outtake = hardwareMap.get(DcMotorEx.class ,"outtake");
        block = hardwareMap.get(Servo.class , "block");

        outtake.setDirection(DcMotorSimple.Direction.REVERSE);
        block.setDirection(Servo.Direction.FORWARD);

        outtake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        outtake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        intake = new IntakeSub(hardwareMap);


    }
    public void outtake(boolean out){


        if(out){
            outtake.setVelocity(OuttakeRPM);
        }
        else{
            outtake.setVelocity(0.0);
        }
    }
    public void block(boolean Block){
        if(Block){
            block.setPosition(ValuesSub.BlockOut);
        }
        else{
            block.setPosition(ValuesSub.BlockIn);
        }
    }
    public Command outtakeAuto() {
        return sequential(
                instant(() -> block.setPosition(ValuesSub.BlockIn)),
                instant(() -> outtake.setVelocity(OuttakeRPM2)),
                instant(() -> block.setPosition(ValuesSub.BlockOut)),
                waitMs(1000),
                //instant(() -> outtake.setVelocity(OuttakeRPM)),
                waitMs(3500),
                instant(() -> block.setPosition(ValuesSub.BlockIn)),
                instant(() -> outtake.setVelocity(0))
        );
    }
    public Command blockSetModeIn() {
        return sequential(
                instant(() -> block.setPosition(ValuesSub.BlockIn))
        );
    }
    public Command outtakeSetMode() {
        return sequential(
                instant(() -> outtake.setVelocity(OuttakeRPM2))
        );
    }
    public DcMotorEx getMotor() {
        return outtake;
    }

}
