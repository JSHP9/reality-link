package kr.realitylink.audio;

import javax.sound.sampled.*;
import java.io.IOException;

public class BackgroundMusic {

    private static Clip clip;

    public static void play() {
        try {
            // 배경음 파일 불러오기
            AudioInputStream audioStream = AudioSystem.getAudioInputStream(
                BackgroundMusic.class.getResource("/assets/sound/bgm.wav"));

            clip = AudioSystem.getClip();
            clip.open(audioStream);
            audioStream.close();

            // 배경음 무한 반복
            clip.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
