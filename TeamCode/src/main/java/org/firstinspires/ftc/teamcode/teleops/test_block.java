package org.firstinspires.ftc.teamcode.teleops;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp (name = "test_block", group = "Test")
public class test_block extends OpMode{
    Servo block;

    boolean ldpl = false;
    boolean ldpr = false;
    double position = 0.0;

    public void init() {
        block = hardwareMap.get(Servo.class , "block");

    }
    public void loop(){
        setPosition();
        intake();

        telemetry.addData("Target Position", position);
        telemetry.addData("RT", gamepad1.right_trigger);


        telemetry.update();

    }
    public void setPosition() {
        boolean dpl = gamepad1.dpad_left;
        boolean dpr = gamepad1.dpad_right;

        if (dpl && !ldpl) {
            position += 0.01;
        }

        if (dpr && !ldpr) {
            position -= 0.01;
        }

        ldpl = dpl;
        ldpr = dpr;
    }
    public void intake(){
        if(gamepad1.left_bumper){
            block.setPosition(position);
        }
        else {
            block.setPosition(0.0);
        }
    }
}
