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
import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

@Autonomous(name = "SecondPath", group = "Autonomous")
public class SecondPath extends OpMode{
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose scorePose = poseFactory.of(85.3375, 106.3881, 90);
    private final Pose flowerPose1 = poseFactory.of(131.6418, 94.6157, 360);




    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);

        follower.setPose(scorePose);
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
        if(follower.currentSegment() != null) {
            telemetry.addData("target start heading", Math.toDegrees(follower.poseAt(0.0).heading()));
            telemetry.addData("target end heading", Math.toDegrees(follower.poseAt(1.0).heading()));
        }


        telemetry.update();

    }

    private Path flower() {
        return line(scorePose, flowerPose1).linear(scorePose, flowerPose1).facingPoint(flowerPose1);
    }

    private Command autoRoutine() {
        return sequential(
                follow(follower, flower()),
                waitMs(6700)
        );
    }
}
