package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;

import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {

    // ============================================================
    // DRIVETRAIN
    // ============================================================
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("LF");
        c.frontRightName.set("RF");
        c.backLeftName.set("LB");
        c.backRightName.set("RB");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
    });



    // ============================================================
    // PINPOINT LOCALIZER
    // ============================================================

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_SWINGARM_POD);
        c.xPodOffset.set(7.302544060654528);
        c.yPodOffset.set(-7.23833738312008);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });













    // ============================================================
    // FORESIGHT
    // ============================================================

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.49447305618874066);
                Controller secondaryTranslationalForward = Controller.proportional(0.18269458169833908);
                Controller primaryTranslationalLateral = Controller.proportional(0.5053653751075953);
                Controller secondaryTranslationalLateral = Controller.proportional(0.3714556422446748);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.014446103282433304));
                c.brake.set(Controller.proportionalFeedforward(0.012279187790068308));

                c.headingFeedback.set(Controller.proportional(1.21850909726601));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.04857438847478026, 0.011737124337672137));

                c.linearBrakeCoefficients.set(Matrix.diag(0.08751802616774064, 0.07157351487350933));
                c.quadraticBrakeCoefficients.set(Matrix.diag(0.001626610941960384, 0.0016047872806132005));

                c.maxAchievableForwardVelocity.set(63.54716411203744);
                c.maxAchievableStrafeVelocity.set(44.95388948786287);
                c.naturalForwardDeceleration.set(31.594548497083295);
                c.naturalStrafeDeceleration.set(82.14730667124697);
            }
    );


    // ============================================================
    // FOLLOWER CREATION
    // ============================================================

    public static Follower create(HardwareMap h) {

        return new Follower(

                new PinpointLocalizer(
                        h,
                        localizerConfig
                ),

                new Mecanum(
                        h,
                        drivetrainConfig
                ),

                new Foresight(
                        foresightConfig
                )
        );
    }
}