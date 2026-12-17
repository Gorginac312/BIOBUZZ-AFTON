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

@Autonomous(name = "AutoFlowerhoot", group = "Autonomous")
public class AutoFlowerShoot extends OpMode {
    private Follower follower;
    private final PoseFactory poseFactory = PoseFactory.degrees();
    private final Pose startPose = poseFactory.of(86.4109, 133.579, 90);
    private final Pose scorePose = poseFactory.of(88, 118, 90);
    private final Pose scorePoseControl1 = poseFactory.of(131.9058, 80.3924, 0);
    private final Pose flowerPose1 = poseFactory.of(128.5, 97, 360);
    private final Pose scorePose2Control1 = poseFactory.of(141.5, 23.7428, 0);
    private final Pose scorePose2 = poseFactory.of(83, 19, 270);
    private final Pose parkPose = poseFactory.of(135, 48, 270);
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
        return line(scorePose, flowerPose1).linear(scorePose, flowerPose1).facingPoint(flowerPose1).with(Constants.foresightConfig.maxPathSpeed.at(0.5));
    }
    private Path flowerToScore() {
        return curve(flowerPose1,scorePose2Control1, scorePose2).linear(flowerPose1, scorePose2).constant(scorePose2);
    }
    public Path park() {
        return curve(scorePose,scorePoseControl1, parkPose).linear(scorePose, parkPose).constant(parkPose);
    }
    private Command autoRoutine() {
        return sequential(
                parallel(
                        follow(follower, startToScore()),
                        outtake.blockSetModeIn(),
                        unfold.unfoldAuto(),
                        outtake.outtakeSetMode()
                ),
                parallel(
                        outtake.outtakeAuto(),
                        intake.rampSetModeOut(),
                        intake.intakeSetMode()
                ),
                follow(follower, flower()),
                intake.intakeAutoRamp(),
                parallel(
                        outtake.outtakeSetMode(),
                        follow(follower,flowerToScore()),
                        intake.rampSetModeIn()
                ),
                parallel(
                        outtake.outtakeAuto(),
                        intake.intakeSetModeOffNoWait()
                ),
                follow(follower,park())
        );
    }
}
