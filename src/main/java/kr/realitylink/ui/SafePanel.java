package kr.realitylink.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Image;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import kr.realitylink.common.ItemType;
import kr.realitylink.game.GameState;
import kr.realitylink.game.InteractionManager;

public class SafePanel extends JPanel {

    private final Runnable onExit;
    private final GameState gameState;
    private final InteractionManager interactionManager;

    private final String[] numbers = {
        "1", "2", "3",
        "4", "5", "6",
        "7", "8", "9",
        "C", "0", "OK"
    };

    private final JButton[] buttons = new JButton[numbers.length];
    private final ImageIcon[] buttonImages = new ImageIcon[numbers.length];
    private final ImageIcon[] buttonDownImages = new ImageIcon[numbers.length];

    private String input = "";

    private ImageIcon background;
    private ImageIcon opened;
    private ImageIcon displayActive;

    private final ImageIcon backImage = new ImageIcon(
            getClass().getResource("/assets/objects/back.png"));

    private JLabel label;
    private JLabel display;
    private JButton backButton;

    public SafePanel(Runnable onExit, GameState gameState,
            InteractionManager interactionManager) {

        this.onExit = onExit;
        this.gameState = gameState;
        this.interactionManager = interactionManager;

        setLayout(null);
        setBackground(Color.DARK_GRAY);

        background = new ImageIcon(
                getClass().getResource("/assets/safe/background.png"));

        opened = new ImageIcon(
                getClass().getResource("/assets/safe/opened.png"));

        displayActive = new ImageIcon(
                getClass().getResource("/assets/safe/display_active.png"));

        // 금고 이미지 출력
        label = new JLabel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);

                int width = getWidth();
                int height = getHeight();

                // 열린 금고
                if (gameState.isSafeOpened()) {
                    g.drawImage(opened.getImage(),
                            0, 0, width, height, this);
                    return;
                }

                // 닫힌 금고
                g.drawImage(background.getImage(),
                        0, 0, width, height, this);

                // 디스플레이
                g.drawImage(displayActive.getImage(),
                        (int) (width * InteractionConfig.SAFE_DISPLAY_X_MIN),
                        (int) (height * InteractionConfig.SAFE_DISPLAY_Y_MIN),
                        (int) (width * (InteractionConfig.SAFE_DISPLAY_X_MAX
                                - InteractionConfig.SAFE_DISPLAY_X_MIN)),
                        (int) (height * (InteractionConfig.SAFE_DISPLAY_Y_MAX
                                - InteractionConfig.SAFE_DISPLAY_Y_MIN)),
                        this);
            }
        };

        label.setLayout(null);

        // 금고 내부 상호작용
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {

                System.out.println("금고 내부 클릭");
                System.out.println("X: " + (double) e.getX() / label.getWidth());
                System.out.println("Y: " + (double) e.getY() / label.getHeight());

                if (gameState.isInputLocked()) {
                    System.out.println("입력이 잠겨 있음");
                    return;
                }

                if (!SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }

                if (!gameState.isSafeOpened()) {
                    System.out.println("금고가 열리지 않음");
                    return;
                }

                boolean keyClicked = InteractionConfig.isInside(e,
                        InteractionConfig.getBounds("SAFE_KEY"));

                System.out.println("열쇠 클릭 범위: " + keyClicked);
                System.out.println("열쇠 획득 이력: " + gameState.hasCollected(ItemType.KEY));

                // 열쇠 획득
                if (interactionManager.getItem(keyClicked, ItemType.KEY)) {

                    System.out.println("열쇠 획득 성공");

                    if (onExit != null) {
                        onExit.run();
                    }

                    return;
                }

                System.out.println("열쇠 획득 실패");
            }
        });

        // 비밀번호 표시
        display = new JLabel("", JLabel.CENTER);
        display.setForeground(new Color(145, 255, 145));

        label.add(display);

        // 키패드 버튼 생성
        for (int i = 0; i < numbers.length; i++) {

            final String number = numbers[i];
            String fileName = number;

            if (number.equals("C")) {
                fileName = "clear";
            } else if (number.equals("OK")) {
                fileName = "enter";
            }

            buttonImages[i] = new ImageIcon(
                    getClass().getResource(
                            "/assets/safe/" + fileName + ".png"));

            buttonDownImages[i] = new ImageIcon(
                    getClass().getResource(
                            "/assets/safe/" + fileName + "_down.png"));

            JButton button = new JButton();

            button.setBorder(null);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);

            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    inputNumber(number);
                }
            });

            buttons[i] = button;
            label.add(button);
        }

        // 돌아가기 버튼
        backButton = new JButton();

        backButton.setBorder(null);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);

        backButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {

                if (onExit != null) {
                    onExit.run();
                }
            }
        });

        add(label);
        add(backButton);
    }

    // 금고 및 버튼 배치
    @Override
    public void doLayout() {

        double imageWidth = InteractionConfig.SAFE_IMAGE_WIDTH;
        double imageHeight = InteractionConfig.SAFE_IMAGE_HEIGHT;

        // 열린 금고 이미지 크기
        if (gameState.isSafeOpened()) {
            imageWidth = InteractionConfig.SAFE_OPENED_WIDTH;
            imageHeight = InteractionConfig.SAFE_OPENED_HEIGHT;
        }

        int height = Math.min(getHeight() - 40,
                (int) (getWidth() * 0.7 * imageHeight / imageWidth));

        int width = (int) (height * imageWidth / imageHeight);

        if (width <= 0 || height <= 0) {
            return;
        }

        // 금고 배경
        label.setBounds(
                (getWidth() - width) / 2,
                (getHeight() - height) / 2,
                width, height);

        // 돌아가기 버튼 크기
        int backWidth = Math.max(1,
                (int) (getWidth() * (InteractionConfig.BACK_X_MAX
                        - InteractionConfig.BACK_X_MIN)));

        int backHeight = Math.max(1,
                (int) (getHeight() * (InteractionConfig.BACK_Y_MAX
                        - InteractionConfig.BACK_Y_MIN)));

        // 돌아가기 버튼 이미지
        if (backButton.getWidth() != backWidth
                || backButton.getHeight() != backHeight
                || backButton.getIcon() == null) {

            backButton.setIcon(new ImageIcon(
                    backImage.getImage().getScaledInstance(
                            backWidth, backHeight, Image.SCALE_SMOOTH)));
        }

        // 돌아가기 버튼 배치
        backButton.setBounds(
                (int) (getWidth() * InteractionConfig.BACK_X_MIN),
                (int) (getHeight() * InteractionConfig.BACK_Y_MIN),
                backWidth, backHeight);

        // 금고 개방 시 키패드 숨기기
        display.setVisible(!gameState.isSafeOpened());

        for (int i = 0; i < buttons.length; i++) {
            buttons[i].setVisible(!gameState.isSafeOpened());
        }

        if (gameState.isSafeOpened()) {
            return;
        }

        // 비밀번호 표시 위치
        display.setBounds(
                (int) (width * InteractionConfig.SAFE_DISPLAY_X_MIN),
                (int) (height * InteractionConfig.SAFE_DISPLAY_Y_MIN),
                (int) (width * (InteractionConfig.SAFE_DISPLAY_X_MAX
                        - InteractionConfig.SAFE_DISPLAY_X_MIN)),
                (int) (height * (InteractionConfig.SAFE_DISPLAY_Y_MAX
                        - InteractionConfig.SAFE_DISPLAY_Y_MIN)));

        display.setFont(new Font("Monospaced", Font.BOLD,
                Math.max(1, (int) (height * 0.06))));

        // 키패드 버튼 위치
        for (int i = 0; i < buttons.length; i++) {

            double[] bounds = InteractionConfig.getSafeButtonBounds(i);

            int x = (int) (width * bounds[0]);
            int y = (int) (height * bounds[2]);

            int buttonWidth = Math.max(1,
                    (int) (width * (bounds[1] - bounds[0])));

            int buttonHeight = Math.max(1,
                    (int) (height * (bounds[3] - bounds[2])));

            if (buttons[i].getWidth() != buttonWidth
                    || buttons[i].getHeight() != buttonHeight
                    || buttons[i].getIcon() == null) {

                // 기본 버튼 이미지
                buttons[i].setIcon(new ImageIcon(
                        buttonImages[i].getImage().getScaledInstance(
                                buttonWidth, buttonHeight,
                                Image.SCALE_SMOOTH)));

                // 눌린 버튼 이미지
                buttons[i].setPressedIcon(new ImageIcon(
                        buttonDownImages[i].getImage().getScaledInstance(
                                buttonWidth, buttonHeight,
                                Image.SCALE_SMOOTH)));
            }

            buttons[i].setBounds(x, y, buttonWidth, buttonHeight);
        }
    }

    // 비밀번호 입력 및 확인
    private void inputNumber(String number) {

        if (gameState.isInputLocked()
                || gameState.isSafeOpened()
                || !gameState.isCircuitCombined()) {
            return;
        }

        // 입력 초기화
        if (number.equals("C")) {
            input = "";

        // 정답 확인
        } else if (number.equals("OK")) {

            if (gameState.isCorrectSafeCode(input)) {
                gameState.setSafeOpened(true);

                doLayout();
                repaint();

            } else {
                input = "";
                display.setText("ERROR");
            }

            return;

        // 숫자 입력
        } else if (input.length() < 4) {
            input += number;
        }

        display.setText(input);
    }
}