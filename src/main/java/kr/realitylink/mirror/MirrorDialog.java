
package kr.realitylink.mirror;

import kr.realitylink.ai.CameraService;
import kr.realitylink.common.ItemType;
import kr.realitylink.common.ItemAcquiredListener;

import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;

import javax.swing.*;
import org.opencv.videoio.Videoio;

// 거울 화면 및 아이템 획득 관리
public final class MirrorDialog extends JDialog {

    private static final Color PANEL = new Color(33, 27, 29);
    private static final Color INK = new Color(232, 223, 217);

    private final MirrorScanner scanner;
    private final CameraService camera;
    private final ItemAcquiredListener listener;

    private ItemType pendingItem; // 발견한 아이템

    private final MirrorPanel mirrorPanel = new MirrorPanel();
    private final Timer timer = new Timer(80, e -> updateCameraView());

    private final JLabel status = label("카메라를 연결하는 중입니다.");

    private final JButton captureButton = button("스캔하기");
    private final JButton claim = button("인벤토리에 가져오기");
    private final JButton discard = button("버리기");
    private final JButton closeButton = button("닫기");

    private boolean attached; // 스캐너 연결 여부
    private boolean waitingForCamera; // 카메라 시작 대기
    private boolean scanning; // 스캔 중
    private boolean closed; // 창 종료 여부

    public MirrorDialog(Window owner, MirrorScanner scanner,
                        ItemAcquiredListener listener) {

        super(owner, "거울", ModalityType.APPLICATION_MODAL);

        this.scanner = scanner;
        this.camera = scanner.camera();
        this.listener = listener;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        createScreen();

        claim.setVisible(false);
        discard.setVisible(false);
        captureButton.setEnabled(false);

        // 버튼 이벤트
        captureButton.addActionListener(e -> capture());
        claim.addActionListener(e -> claimItem());
        discard.addActionListener(e -> discardItem());
        closeButton.addActionListener(e -> dispose());

        // 거울을 열면 카메라 준비
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                onWindowOpened();
            }
        });

        setSize(780, 665);
        setMinimumSize(new Dimension(640, 490));
        setLocationRelativeTo(owner);
    }

    // 화면 구성
    private void createScreen() {

        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setBackground(PANEL);
        body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel instruction = label("물체를 화면에 보이도록 놓고 스캔하기를 누르세요.");

        body.add(instruction, BorderLayout.NORTH);
        body.add(mirrorPanel, BorderLayout.CENTER);

        // 버튼 패널
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 4));
        buttons.setOpaque(false);

        buttons.add(captureButton);
        buttons.add(claim);
        buttons.add(discard);
        buttons.add(closeButton);

        // 상태 및 버튼 표시
        JPanel footer = new JPanel(new BorderLayout(0, 4));
        footer.setOpaque(false);

        footer.add(status, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);

        body.add(footer, BorderLayout.SOUTH);

        setContentPane(body);
    }

    // 카메라 사용 준비
    private void onWindowOpened() {

        if (closed)
            return;

        attached = scanner.attach();

        if (!attached) {
            status.setText("거울을 열 수 없습니다.");
            return;
        }

        waitingForCamera = true;

        if (camera.isRunning())
            status.setText("이전 카메라 연결을 정리하는 중입니다.");

        timer.start();
        updateCameraView();
    }

    // 카메라 실행 및 영상 갱신
    private void updateCameraView() {

        if (closed)
            return;

        // 이전 카메라가 종료되면 시작
        if (waitingForCamera) {

            if (camera.isRunning())
                return;

            waitingForCamera = false;
            status.setText("카메라 연결 중");

            camera.start(0, Videoio.CAP_DSHOW, () -> onEdt(() -> {
                status.setText("카메라가 종료되었습니다. 거울을 다시 열어 주세요.");
            }));
        }

        // 최신 영상 표시
        BufferedImage frame = camera.latest();
        mirrorPanel.setFrame(frame);

        if (frame != null && status.getText().equals("카메라 연결 중"))
            status.setText("물체를 화면에 올리고 스캔하기를 누르세요.");

        captureButton.setEnabled(
            frame != null && !scanning && pendingItem == null
        );
    }

    // 사진 촬영 및 YOLO 실행
    private void capture() {

        if (closed || waitingForCamera || scanning || pendingItem != null)
            return;

        BufferedImage frame = camera.latest();

        if (frame == null)
            return;

        scanning = true;
        captureButton.setEnabled(false);
        status.setText("물체를 찾는 중입니다.");

        scanner.scanYolo(frame, item -> onEdt(() -> showDetectedItem(item)));
    }

    // 탐지 결과 표시
    private void showDetectedItem(ItemType item) {

        scanning = false;
        pendingItem = item;

        if (item == null) {
            status.setText("물체를 찾지 못했습니다. 다시 스캔하세요.");
        } else {
            mirrorPanel.showAcquired(item);
            status.setText("아이템을 발견했습니다.");

            claim.setVisible(true);
            discard.setVisible(true);
        }

        updateCameraView();
    }

    // 아이템 획득
    private void claimItem() {

        if (closed || pendingItem == null)
            return;

        listener.onItemAcquired(pendingItem);
        dispose();
    }

    // 아이템 버리기
    private void discardItem() {

        pendingItem = null;

        mirrorPanel.card.setVisible(false);
        claim.setVisible(false);
        discard.setVisible(false);

        status.setText("다시 스캔하세요.");
        updateCameraView();
    }

    // 화면 스레드에서 작업 실행
    private void onEdt(Runnable task) {

        SwingUtilities.invokeLater(() -> {
            if (!closed && isDisplayable())
                task.run();
        });
    }

    // 거울 종료
    @Override
    public void dispose() {

        if (closed)
            return;

        closed = true;
        timer.stop();

        if (attached)
            scanner.detach();

        super.dispose();
    }

    // 레이블 생성
    private static JLabel label(String text) {

        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setForeground(INK);

        return label;
    }

    // 버튼 생성
    private static JButton button(String text) {

        JButton button = new JButton(text);
        button.setBackground(PANEL);
        button.setForeground(INK);

        return button;
    }

    // 카메라 영상 및 아이템 출력 패널
    private static final class MirrorPanel extends JPanel {

        private BufferedImage frame;

        private JPanel card = new JPanel(new BorderLayout(0, 8));

        private JLabel itemName = label("");
        private JLabel itemPicture = label("");

        MirrorPanel() {

            super(new GridLayout(1, 1));

            setBackground(PANEL);
            card.setBackground(PANEL);

            card.add(label("아이템 발견"), BorderLayout.NORTH);
            card.add(itemPicture, BorderLayout.CENTER);
            card.add(itemName, BorderLayout.SOUTH);

            add(card);
            card.setVisible(false);
        }

        // 카메라 영상 갱신
        void setFrame(BufferedImage image) {

            frame = image;
            repaint();
        }

        // 획득한 아이템 이미지 표시
        void showAcquired(ItemType item) {

            String path = item.imageFile();

            ImageIcon icon = new ImageIcon(MirrorDialog.class.getResource(path));

            Image image = icon.getImage()
                .getScaledInstance(520, 520, Image.SCALE_SMOOTH);

            itemPicture.setIcon(new ImageIcon(image));
            itemName.setText("발견한 아이템: " + item.displayName());

            card.setVisible(true);
        }

        // 카메라 영상 그리기
        @Override
        protected void paintComponent(Graphics g) {

            super.paintComponent(g);

            if (frame == null || card.isVisible())
                return;

            // 영상 비율 유지
            double scale = Math.min(
                (double) getWidth() / frame.getWidth(),
                (double) getHeight() / frame.getHeight()
            );

            int width = (int) (frame.getWidth() * scale);
            int height = (int) (frame.getHeight() * scale);

            // 화면 가운데 배치
            int x = (getWidth() - width) / 2;
            int y = (getHeight() - height) / 2;

            g.drawImage(frame, x, y, width, height, null);
        }
    }
}
