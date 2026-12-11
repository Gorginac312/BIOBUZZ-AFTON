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
import static com.pedropathing.ivy.groups.Groups.parallel;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;


import com.pedropathing.ivy.Command;
import static com.pedropathing.ivy.commands.Commands.waitMs;

@Autonomous(name = "AutoLate", group = "Autonomous")
public class AutoLate extends OpMode {

//5280
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPose = poseFactory.of(79.6131, 7.6422, 270);
    private final Pose scorePose = poseFactory.of(81, 20.2579, 277);
    private final Pose flowerPose = poseFactory.of(94.151, 15, 270);
    private final Pose flowerPoseControl1 = poseFactory.of(102.2338, 40.1865, 0);
    private final Pose parkPose = poseFactory.of(132, 22, 270);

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
        if (follower.currentSegment() != null) {
            telemetry.addData("target start heading", Math.toDegrees(follower.poseAt(0.0).heading()));
            telemetry.addData("target end heading", Math.toDegrees(follower.poseAt(1.0).heading()));
        }
    }
    public Path startToScore() {
        return line(startPose, scorePose).constant(scorePose);
    }
    public Path scoreToFlower() {
        return curve(scorePose,flowerPoseControl1, flowerPose).linear(scorePose, flowerPose).constant(flowerPose);
    }
    public Path flowerToScore() {
        return line(flowerPose, scorePose).linear(flowerPose, scorePose).constant(scorePose);
    }
    public Path park() {
        return line(scorePose, parkPose).linear(scorePose, parkPose).constant(parkPose);
    }

    private Command autoRoutine() {
        return sequential(
                parallel(
                        unfold.unfoldAuto(),
                        outtake.blockSetModeIn(),
                        follow(follower, startToScore())
                ),
                waitMs(7000),
                outtake.outtakeSetMode(),
                waitMs(1000),
                parallel(
                        outtake.outtakeAuto(),
                        intake.rampSetModeOut(),
                        intake.intakeSetMode()
                ),
                follow(follower, scoreToFlower()),
                intake.intakeAutoRamp(),
                //follow(follower,flowerToScore()),
                //outtake.outtakeAuto(),
                parallel(
                        intake.rampSetModeIn(),
                        follow(follower, park())
                )
        );
    }
}
