package org.firstinspires.ftc.teamcode.teleops;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp (name = "test_outtake", group = "Test")
public class test_outtake extends OpMode {
    DcMotorEx outtake;
    double tick_rpm = 28;
    double rpm_fly = 4500;
    boolean ldpl = false;
    boolean ldpr = false;
    double current_fly = 0;
    double velocity = 0;
    double currentVelocityTicks;

    public void init() {
        outtake = hardwareMap.get(DcMotorEx.class , "outtake");
        outtake.setDirection(DcMotor.Direction.REVERSE);
        outtake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);


    }
    public void loop(){
        setRpm();
        outtake();
        currentVelocityTicks = outtake.getVelocity();
        velocity = (rpm_fly * tick_rpm)/60;
        current_fly = currentVelocityTicks * 60.0 / tick_rpm;
        telemetry.addData("Target RPM", rpm_fly);
        telemetry.addData("Current RPM", current_fly);
        telemetry.addData("RT", gamepad1.right_trigger);
        telemetry.addData("current velocity ticks", currentVelocityTicks);


        telemetry.update();

    }
    public void setRpm() {
        boolean dpl = gamepad1.dpad_left;
        boolean dpr = gamepad1.dpad_right;

        if (dpl && !ldpl) {
             rpm_fly += 50;
        }

        if (dpr && !ldpr) {
            rpm_fly -= 50;
        }

        ldpl = dpl;
        ldpr = dpr;
    }
    public void outtake(){
        if(gamepad1.right_trigger > 0.5){
            outtake.setVelocity(velocity);
        }
        else{
            outtake.setVelocity(0);
        }
    }

}