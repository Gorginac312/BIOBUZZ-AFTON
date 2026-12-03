package org.firstinspires.ftc.teamcode.autonomies;



import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import static com.pedropathing.api.Paths.*;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;


import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.commands.Commands.waitMs;

@Autonomous(name = "AutoTest1", group = "Autonomous")
public class AutoTest1 extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose startPose = poseFactory.of(133.6372, 54.8685, 90);
    private final Pose controlPose = poseFactory.of(131.2841, 77.8003, 90);
    private final Pose controlPose2 = poseFactory.of(116.0468, 94.2845, 90);
    private final Pose scorePose = poseFactory.of(85.1311, 106.0645, 90);
    private final Pose flowerPose1 = poseFactory.of(131.7841, 94.2834, 360);




    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);

        follower.setPose(startPose);
        follower.update();

        telemetry.addLine("Autonomous initialized");
        telemetry.addData("Start X", startPose.x());
        telemetry.addData("Start Y", startPose.y());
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
        telemetry.addData("Actual Heading",
                Math.toDegrees(follower.pose().heading()));
        telemetry.addData("target start heading", Math.toDegrees(follower.poseAt(0.0).heading()));
        telemetry.addData("target end heading", Math.toDegrees(follower.poseAt(1.0).heading()));




        telemetry.update();

    }
    private Path startToScore() {
        return curve(startPose,controlPose,controlPose2, scorePose).constant(startPose);
    }
    private Path flower() {
        return line(scorePose, flowerPose1).linear(scorePose, flowerPose1);
    }
    private Path flowerToScore() {
        return line(flowerPose1, scorePose).linear(flowerPose1, scorePose);
    }
    private Command autoRoutine() {
        return sequential(
                follow(follower, startToScore()),
                waitMs(6700),
                follow(follower, flower()),
                waitMs(6700),
                follow(follower,flowerToScore())
        );
    }
}
