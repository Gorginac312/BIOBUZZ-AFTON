package org.firstinspires.ftc.teamcode.autonomies;



import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import com.pedropathing.follower.Follower;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSub;
import org.firstinspires.ftc.teamcode.subsystems.OuttakeSub;
import org.firstinspires.ftc.teamcode.subsystems.UnfoldSub;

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

@Autonomous(name = "AutoFlower", group = "Autonomous")
public class AutoFlower extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose startPose = poseFactory.of(86.4109, 133.579, 90);
    private final Pose scorePose = poseFactory.of(90, 115, 90);
    private final Pose flowerPose1 = poseFactory.of(130, 97, 360);
    private final Pose parkPose = poseFactory.of(133.4307, 21.2718, 270);
    OuttakeSub outtake;
    IntakeSub intake;
    UnfoldSub unfold;



    @Override
    public void init() {
        Scheduler.reset();

        follower = Constants.create(hardwareMap);

        follower.setPose(startPose);
        follower.update();
        outtake = new OuttakeSub(hardwareMap);
        intake = new IntakeSub(hardwareMap);
        unfold = new UnfoldSub(hardwareMap);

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
        if(follower.currentSegment() != null) {
            telemetry.addData("target start heading", Math.toDegrees(follower.poseAt(0.0).heading()));
            telemetry.addData("target end heading", Math.toDegrees(follower.poseAt(1.0).heading()));
        }





        telemetry.update();

    }
    private Path startToScore() {
        return line(startPose, scorePose).linear(startPose, scorePose).constant(startPose);
    }
    private Path flower() {
        return line(scorePose, flowerPose1).linear(scorePose, flowerPose1).facingPoint(flowerPose1);
    }
    private Path flowerToScore() {
        return line(flowerPose1, scorePose).linear(flowerPose1, scorePose).constant(scorePose);
    }
    public Path park() {
        return line(scorePose, parkPose).linear(scorePose, parkPose).constant(parkPose);
    }
    private Command autoRoutine() {
        return sequential(
                follow(follower, startToScore()),
                unfold.unfoldAuto(),
                outtake.outtakeAuto(),
                waitMs(3000),
                follow(follower, flower()),
                intake.intakeAutoRamp(),
                waitMs(3000),
                follow(follower,flowerToScore()),
                outtake.outtakeAuto()
        );
    }
}
