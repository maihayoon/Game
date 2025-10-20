package org.example;

import javax.sound.sampled.*;
import java.io.IOException;
import java.net.URL;

public class BackgroundSound {
    private static Clip clip; // סטטי — כך שכל המחלקות ישתפו את אותו הסאונד
    private static boolean isPlaying = false; // נוודא שלא מתחילים פעמיים

    public BackgroundSound(String soundFileName) {
        if (clip != null) return; // אם כבר טענו — לא נטען שוב

        try {
            URL soundURL = getClass().getResource("/aspose_8_Bit_Go!_Action_Video_Game_Rock_Music_by_HeatleyB.wav" );
            if (soundURL == null) {
                throw new IllegalArgumentException("לא נמצא קובץ סאונד בשם: " + soundFileName);
            }

            AudioInputStream audioIn = AudioSystem.getAudioInputStream(soundURL);
            clip = AudioSystem.getClip();
            clip.open(audioIn);
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
            e.printStackTrace();
        }
    }

    public void playLoop() {
        if (clip != null && !isPlaying) {
            clip.loop(Clip.LOOP_CONTINUOUSLY);
            clip.start();
            isPlaying = true;
        }
    }

    public static void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
            isPlaying = false;
        }
    }

    public static void close() {
        if (clip != null) {
            clip.close();
            clip = null;
            isPlaying = false;
        }
    }
}
