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

@Autonomous(name = "AutoGardenFlower", group = "Autonomous")
public class AutoGardenFlower extends OpMode {

    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startPose = poseFactory.of(54.9267, 8, 270);
    private final Pose scorePose = poseFactory.of(54.7202, 27.7118, 270);
    private final Pose gardenPose = poseFactory.of(8.6203, 10.8425, 270);
    private final Pose controlPose1 = poseFactory.of(22.3674, 76.5616, 90);
    private final Pose controlPose2 = poseFactory.of(32.6116, 102.0955, 90);
    private final Pose scorePose2 = poseFactory.of(59.576, 117.3479, 90);
    private final Pose flowerPose1 = poseFactory.of(46.9226, 128.5709, 90);
    private final Pose parkPose = poseFactory.of(8.2088, 123.9514, 90);
    OuttakeSub outtake;
    IntakeSub intake;
    UnfoldSub unfold;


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

    public Path garden() {
        return line(scorePose, gardenPose).linear(scorePose,gardenPose).constant(gardenPose);
    }
    public Path score() {
        return curve(gardenPose,controlPose1,controlPose2, scorePose2).constant(scorePose2);
    }
    public Path flower()
    {
        return line(scorePose2, flowerPose1).linear(scorePose2, flowerPose1).constant(flowerPose1);
    }
    public Path score2() {
        return line(flowerPose1, scorePose2).linear(flowerPose1, scorePose2).constant(scorePose2);
    }
    public Path park() {
        return line(scorePose2, parkPose).linear(scorePose2, parkPose).constant(parkPose);
    }
    private Command autoRoutine() {
        return sequential(
                parallel(
                        follow(follower, startToScore()),
                        outtake.blockSetModeIn(),
                        unfold.unfoldAuto()
                ),
                outtake.outtakeAuto(),
                waitMs(3000),
                follow(follower, garden()),
                intake.intakeAuto(),
                waitMs(3000),
                follow(follower, score()),
                parallel(
                        intake.rampSetModeOut(),
                        outtake.outtakeAuto()
                ),
                waitMs(3000),
                follow(follower, flower()),
                intake.intakeAutoRamp(),
                waitMs(3000),
                parallel(follow(follower, score2()),
                        intake.rampSetModeIn()
                ),
                outtake.outtakeAuto(),
                follow(follower, park())
        );
    }


}
