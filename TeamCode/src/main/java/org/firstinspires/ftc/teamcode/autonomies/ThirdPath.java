package org.firstinspires.ftc.teamcode.autonomies;


import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.commands.Commands.waitMs;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.hardwareMap;
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "ThirdPath", group = "Autonomous")
public class ThirdPath extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose scorePose = poseFactory.of(83.847, 115, 90);
    private final Pose flowerPose1 = poseFactory.of(126, 97, 0);




    @Override
    public void init(){
        Scheduler.reset();

        follower = Constants.create(hardwareMap);

        follower.setPose(flowerPose1);
        follower.update();

        telemetry.addLine("Autonomous initialized");
        telemetry.addData("Start X", scorePose.x());
        telemetry.addData("Start Y", scorePose.y());
        telemetry.addData("Start Heading",
                Math.toDegrees(follower.pose().heading()));
        telemetry.update();
    }
    @Override
    public void start() {
        schedule(autoRoutine());

    }

    @Override
    public void loop() {
        follower.update();
        Scheduler.execute();

        telemetry.addData("X", follower.pose().x());
        telemetry.addData("Y", follower.pose().y());
        telemetry.addData("Heading", Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Follower Mode", follower.mode());
        telemetry.addData("Robot Heading",
                Math.toDegrees(follower.pose().heading()));


        telemetry.update();

    }


    private Path flowerToScore() {
        return line(flowerPose1, scorePose).linear(flowerPose1, scorePose).constant(scorePose);
    }
    private Command autoRoutine() {
        return sequential(
                follow(follower,flowerToScore())
        );
    }
}
