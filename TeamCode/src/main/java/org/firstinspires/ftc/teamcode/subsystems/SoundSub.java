package org.firstinspires.ftc.teamcode.subsystems;

import android.content.Context;

import com.qualcomm.ftccommon.SoundPlayer;
import com.qualcomm.robotcore.hardware.HardwareMap;

public class SoundSub {
    private final Context context;
    private final int initSoundId ;
    public SoundSub(HardwareMap hardwareMap) {
        context = hardwareMap.appContext;

        initSoundId = context.getResources().getIdentifier(
                "producer_tag",
                "raw",
                context.getPackageName()
        );
    }

    public void playInitSound() {
        if(initSoundId != 0) {
            SoundPlayer player = SoundPlayer.getInstance();
            player.setMasterVolume(1.0f);
            SoundPlayer.PlaySoundParams params =
                    new SoundPlayer.PlaySoundParams();
            params.volume = 1.0f;
            player.startPlaying(
                    context,
                    initSoundId,
                    params,
                    null,
                    null
            );
        }
    }
}