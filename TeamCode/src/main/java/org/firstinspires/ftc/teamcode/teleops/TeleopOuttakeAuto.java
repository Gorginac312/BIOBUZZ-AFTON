package org.firstinspires.ftc.teamcode.teleops;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subsystems.DriveSub;
import org.firstinspires.ftc.teamcode.subsystems.ShootSub;
import org.firstinspires.ftc.teamcode.subsystems.UnfoldSub;
import org.firstinspires.ftc.teamcode.subsystems.ValuesSub;

@TeleOp(name = "TeleopOuttakeAuto", group = "Vision")

public class TeleopOuttakeAuto extends OpMode {
    DriveSub drive;
    ShootSub shoot;
    UnfoldSub unfold;
    double ticksPerSecondOuttake;
    double currentOuttake;
    double currentIntakeOut;
    double ticksPerSecondIntakeOut;
    double currentIntakeIn;
    double ticksPerSecondIntakeIn;
    @Override
    public void init() {
        drive = new DriveSub(hardwareMap);
        shoot = new ShootSub(hardwareMap);
        unfold = new UnfoldSub(hardwareMap);
    }

    @Override
    public void loop() {
        shoot.outtake(gamepad1.left_trigger > 0.5);
        shoot.intake(gamepad1.left_trigger > 0.5);
        shoot.ramp(gamepad1.left_bumper);
        shoot.Reverse(gamepad1.b);
        shoot.block(gamepad1.right_bumper);
        drive.drive(-gamepad1.left_stick_y,
                gamepad1.left_stick_x,
                gamepad1.right_stick_x,
                false);


        ticksPerSecondOuttake = shoot.getMotor().getVelocity();
        ticksPerSecondIntakeIn = shoot.getMotorIn().getVelocity();
        ticksPerSecondIntakeOut = shoot.getMotorOut().getVelocity();
        currentOuttake = (ticksPerSecondOuttake * 60) / ValuesSub.TicksPerRev;
        currentIntakeIn = (ticksPerSecondIntakeIn * 60) / ValuesSub.TicksPerRev;
        currentIntakeOut = (ticksPerSecondIntakeOut * 60) / ValuesSub.TicksPerRev;
        telemetry.addData("outtake rpm", currentOuttake);
        telemetry.addData("IntakeIn rpm" , currentIntakeIn);
        telemetry.addData("IntakeOut rpm" , currentIntakeOut);

    }
}

