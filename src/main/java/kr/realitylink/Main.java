package kr.realitylink;

import kr.realitylink.ui.MainFrame;
import kr.realitylink.audio.BackgroundMusic;
import javax.swing.SwingUtilities;

public final class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new MainFrame().setVisible(true);
                BackgroundMusic.play();
            }
        });
    }
}