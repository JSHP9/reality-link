package kr.realitylink.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class KeyPanel extends JPanel {

    private final Runnable onExit;

    // 각 홈의 높이 (1~3단계)
    private final int[] depths = {1, 1, 1, 1};

    // 돌출부 시작 높이
    private static final double IMAGE_HEIGHT = 224.0;
    private final double baseY = 99.0 / IMAGE_HEIGHT;

    private ImageIcon background;
    private JLabel label;

    private final ImageIcon backImage = new ImageIcon(
            getClass().getResource("/assets/objects/back.png"));

    public KeyPanel(Runnable onExit) {

        this.onExit = onExit;

        setLayout(new BorderLayout());

        background = new ImageIcon(
                getClass().getResource("/assets/room/key_background.png"));

        label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int width = getWidth();
                int height = getHeight();

                // 기본 열쇠 이미지
                g.drawImage(background.getImage(),
                        0, 0, width, height, this);

                // 열쇠 색상
                g.setColor(new Color(170, 170, 170));

                // 홈 4개 출력
                for (int i = 0; i < depths.length; i++) {

                    double[] bounds = InteractionConfig.getKeyGrooveBounds(i);
                    int x = (int) (width * bounds[0]);
                    int groovePixelWidth = (int) (width * InteractionConfig.KEY_GROOVE_WIDTH);

                    // 높이: 11px / 22px / 33px
                    int groovePixelHeight = (int) (height * (depths[i] * 11.0 / IMAGE_HEIGHT));

                    // 열쇠 몸체 위쪽부터 돌출
                    int y = (int) (height * baseY) - groovePixelHeight;

                    g.fillRect(x, y, groovePixelWidth, groovePixelHeight);
                }

                // 돌아가기 버튼
                g.drawImage(backImage.getImage(),
                        (int) (width * InteractionConfig.BACK_X_MIN),
                        (int) (height * InteractionConfig.BACK_Y_MIN),
                        (int) (width * (InteractionConfig.BACK_X_MAX
                                - InteractionConfig.BACK_X_MIN)),
                        (int) (height * (InteractionConfig.BACK_Y_MAX
                                - InteractionConfig.BACK_Y_MIN)),
                        this);
            }
        };

        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                // 홈 클릭 판정
                for (int i = 0; i < depths.length; i++) {
                    if (InteractionConfig.isInside(e, InteractionConfig.getKeyGrooveBounds(i))) {
                        depths[i]++;

                        if (depths[i] > 3) {
                            depths[i] = 1;
                        }

                        label.repaint();
                        return;
                    }
                }

                // 돌아가기 버튼 클릭
                if (InteractionConfig.isInside(e,
                        InteractionConfig.getBounds("BACK"))) {

                    if (onExit != null) {
                        onExit.run();
                    }

                    return;
                }
            }
        });

        add(label, BorderLayout.CENTER);
    }

    public int[] getDepths() {
        return depths;
    }
}