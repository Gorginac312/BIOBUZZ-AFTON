package org.firstinspires.ftc.teamcode.autonomies;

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
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import static com.pedropathing.ivy.commands.Commands.waitMs;
@Autonomous(name = "FirstPath", group = "Autonomous")
public class FirstPath extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose startPose = poseFactory.of(133.6372, 54.8685, 90);
    private final Pose controlPose = poseFactory.of(125, 87.1024, 90);
    private final Pose controlPose2 = poseFactory.of(115.542, 102.129, 360);
    private final Pose scorePose = poseFactory.of(83.847, 115, 90);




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
        telemetry.addData("Robot Heading",
                Math.toDegrees(follower.pose().heading()));
        if(follower.currentSegment() != null) {
            telemetry.addData("target start heading", Math.toDegrees(follower.poseAt(0.0).heading()));
            telemetry.addData("target end heading", Math.toDegrees(follower.poseAt(1.0).heading()));
        }


        telemetry.update();

    }
    private Path startToScore() {
        return curve(startPose, controlPose, controlPose2, scorePose).constant(startPose);
    }

    private Command autoRoutine() {
        return sequential(
                follow(follower, startToScore()),
                waitMs(6700)
        );
    }
}
