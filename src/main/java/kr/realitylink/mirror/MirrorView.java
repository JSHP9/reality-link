package kr.realitylink.mirror;

import kr.realitylink.ai.CameraService;
import kr.realitylink.common.ItemType;
import kr.realitylink.common.ItemAcquiredListener;
import kr.realitylink.ui.InteractionConfig;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import org.opencv.videoio.Videoio;
import java.awt.geom.Ellipse2D;

// 거울 화면 및 아이템 획득 관리
public class MirrorView extends JPanel {

	private static final Color PANEL = new Color(33, 27, 29);
	private static final Color INK = new Color(232, 223, 217);

	private final MirrorScanner scanner;
	private final CameraService camera;
	private final ItemAcquiredListener listener;

	private ItemType pendingItem; // 발견한 아이템

	// 거울 배경 & 돌아가기 버튼
	private final ImageIcon mirrorWall = new ImageIcon(getClass().getResource("/assets/room/wall1.png"));
	private final ImageIcon backImage = new ImageIcon(getClass().getResource("/assets/objects/back.png"));

	private final JPanel body = new JPanel(new BorderLayout(0, 12));
	private final MirrorPanel mirrorPanel = new MirrorPanel();
	private final Timer timer = new Timer(80, e -> updateCameraView()); // 영상 갱신

	private final JLabel status = label("카메라를 연결하는 중입니다.");

	private final JButton captureButton = button("스캔하기");
	private final JButton claim = button("인벤토리에 가져오기");
	private final JButton discard = button("버리기");
	private final JButton closeButton = button("뒤로 가기");

	private boolean attached; // 스캐너 연결 여부
	private boolean waitingForCamera; // 카메라 시작 대기
	private boolean scanning; // 스캔 중
	private boolean closed; // 창 종료 여부

	private final Runnable onClose;

	public MirrorView(MirrorScanner scanner, ItemAcquiredListener listener, Runnable onClose) {

		this.scanner = scanner;
		this.camera = scanner.camera();
		this.listener = listener;
		this.onClose = onClose;

		createScreen();

		claim.setVisible(false);
		discard.setVisible(false);
		captureButton.setEnabled(false);

		// 버튼 이벤트
		captureButton.addActionListener(e -> capture());
		claim.addActionListener(e -> claimItem());
		discard.addActionListener(e -> discardItem());
		closeButton.addActionListener(e -> close());
	}

	// 카메라, 가져오기, 버리기 버튼 이미지 설정
	private void setButtonImage(JButton button, String name) {
		String path = "/assets/objects/" + name;

		button.setIcon(new ImageIcon(getClass().getResource(path + ".png")));
		button.setPressedIcon(new ImageIcon(getClass().getResource(path + "_down.png")));

		button.getAccessibleContext().setAccessibleName(button.getText());
		button.setText(null);
		button.setBorder(null);
		button.setContentAreaFilled(false);
		button.setFocusPainted(false);
	}

	// 화면 구성
	private void createScreen() {
	    body.setBackground(PANEL);
	    body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

	    // 거울 배경이 보이도록 패널 투명 처리
	    body.setOpaque(false);
	    mirrorPanel.setOpaque(false);
	    body.add(mirrorPanel, BorderLayout.CENTER);

	    // 카메라
	    setButtonImage(captureButton, "scan");
	    captureButton.setDisabledIcon(new ImageIcon(getClass().getResource("/assets/objects/scan_disabled.png")));

	    // 아이템 가져오기 & 버리기
	    setButtonImage(claim, "claim");
	    setButtonImage(discard, "discard");

	    // 돌아가기 버튼 크기에 맞춰 화살표 그리기
	    closeButton.setIcon(new ImageIcon(backImage.getImage()) {
	        @Override
	        public void paintIcon(Component c, Graphics g, int x, int y) {
	            g.drawImage(getImage(), 0, 0, c.getWidth(), c.getHeight(), c);
	        }
	    });
	    closeButton.getAccessibleContext().setAccessibleName(closeButton.getText());
	    closeButton.setText(null);
	    closeButton.setBorder(null);
	    closeButton.setContentAreaFilled(false);
	    closeButton.setFocusPainted(false);

	    // 아이템 인식 전에도 버튼 자리를 비워 카메라 위치 고정
	    JPanel buttons = new JPanel(new GridLayout(2, 1, 0, 10));
	    buttons.setOpaque(false);
	    buttons.add(claim);
	    buttons.add(discard);

	    // 오른쪽 가운데에 버튼 배치
	    JPanel sidePanel = new JPanel(new GridBagLayout());
	    sidePanel.setOpaque(false);

	    // 상태 문구와 버튼을 세로로 배치
	    Box column = Box.createVerticalBox();
	    status.setAlignmentX(Component.CENTER_ALIGNMENT);
	    status.setMaximumSize(new Dimension(Integer.MAX_VALUE, status.getPreferredSize().height));
	    captureButton.setAlignmentX(Component.CENTER_ALIGNMENT);
	    buttons.setMaximumSize(buttons.getPreferredSize());

	    column.add(Box.createRigidArea(new Dimension(174, 98)));
	    column.add(status);
	    column.add(Box.createVerticalStrut(10));
	    column.add(captureButton);
	    column.add(Box.createVerticalStrut(10));
	    column.add(buttons);
	    sidePanel.add(column);

	    body.add(sidePanel, BorderLayout.EAST);

	    // 거울 가운데 정렬 왼쪽 여백
	    JPanel leftPanel = new JPanel();
	    leftPanel.setOpaque(false);
	    leftPanel.setPreferredSize(sidePanel.getPreferredSize());

	    body.add(leftPanel, BorderLayout.WEST);

	    setLayout(null);
	    add(closeButton);
	    add(body);
	}

	@Override
	public void doLayout() {
		int width = getWidth();
		int height = getHeight();

		body.setBounds(0, 0, width, height);

		// 돌아가기 버튼
		closeButton.setBounds((int) (width * InteractionConfig.BACK_X_MIN),
				(int) (height * InteractionConfig.BACK_Y_MIN),
				(int) (width * (InteractionConfig.BACK_X_MAX - InteractionConfig.BACK_X_MIN)),
				(int) (height * (InteractionConfig.BACK_Y_MAX - InteractionConfig.BACK_Y_MIN)));
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);

		// 1번 벽의 거울 중심(535, 295)을 기준으로 확대
		double zoom = Math.max(getHeight() / 280.0, getWidth() / 1070.0);
		int x = (int) Math.round(getWidth() / 2.0 - 535 * zoom);
		int y = (int) Math.round(getHeight() / 2.0 - 295 * zoom);
		int width = (int) Math.round(1200 * zoom);
		int height = (int) Math.round(620 * zoom);

		// 거울 배경 & 카메라 영상 그리기
		g.drawImage(mirrorWall.getImage(), x, y, width, height, this);
		mirrorPanel.drawCamera(g, getWidth(), getHeight(), zoom);
	}

	// 카메라 사용 준비
	public void open() {
		if (closed)
			return;

		attached = scanner.attach();

		if (!attached) {
			status.setText("거울을 열 수 없습니다.");
			return;
		}

		waitingForCamera = true;

		if (camera.isRunning())
			status.setText("이전 카메라 연결 정리 중...");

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
			// CAP_DSHOW로 일단 아무거나 연결. 종료 후 runUI 실행
			camera.start(0, Videoio.CAP_DSHOW, () -> runUI(() -> {
				status.setText("카메라 종료");
			}));
		}

		// 최신 영상 표시
		BufferedImage frame = camera.latest();
		mirrorPanel.setFrame(frame);

		if (frame != null && status.getText().equals("카메라 연결 중"))
			status.setText("카메라 연결 완료");

		captureButton.setEnabled(frame != null && !scanning && pendingItem == null);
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
		status.setText("물체를 찾는 중...");

		scanner.scanYolo(frame, item -> runUI(() -> showDetectedItem(item)));
	}

	// 탐지 결과 표시
	private void showDetectedItem(ItemType item) {
		scanning = false;
		pendingItem = item;

		if (item == null) {
			status.setText("물체 미발견. 다시 스캔하세요.");
		} else {
			mirrorPanel.showAcquired(item);
			status.setText("아이템 발견");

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
		close();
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
	private void runUI(Runnable task) {
		SwingUtilities.invokeLater(() -> {
			if (!closed && isDisplayable())
				task.run();
		});
	}

	// 거울 종료 및 방으로 돌아가기
	public void close() {
	    if (closed)
	        return;

	    closed = true;
	    timer.stop();

	    if (attached)
	        scanner.close();

	    onClose.run();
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

		private JLabel itemPicture = label("");

		MirrorPanel() {
			super(new GridLayout(1, 1));

			setBackground(PANEL);
			card.setOpaque(false);

			card.add(itemPicture, BorderLayout.CENTER);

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
			ImageIcon icon = new ImageIcon(MirrorView.class.getResource(path));
			Image image = icon.getImage().getScaledInstance(520, 520, Image.SCALE_SMOOTH);

			itemPicture.setIcon(new ImageIcon(image));

			card.setVisible(true);
		}

		// 카메라 영상이 바뀌면 거울 전체를 다시 그리기
		@Override
		public void repaint() {
			if (getParent() != null) {
				getParent().repaint();
			} else {
				super.repaint();
			}
		}

		// 거울에 카메라 영상 그리기
		void drawCamera(Graphics g, int viewWidth, int viewHeight, double zoom) {
			if (frame == null || card.isVisible())
				return;

			Graphics2D g2 = (Graphics2D) g.create();

			// 거울 안쪽에 맞춰 타원형으로 자르기
			double width = 198 * zoom;
			double height = 402 * zoom;
			double x = (viewWidth - width) / 2;
			double y = (viewHeight - height) / 2;
			g2.clip(new Ellipse2D.Double(x, y, width, height));

			// 카메라 영상 비율 유지
			double scale = Math.max(width / frame.getWidth(), (double) viewHeight / frame.getHeight());
			int frameWidth = (int) Math.ceil(frame.getWidth() * scale);
			int frameHeight = (int) Math.ceil(frame.getHeight() * scale);

			g2.drawImage(frame, (viewWidth - frameWidth) / 2, (viewHeight - frameHeight) / 2,
					frameWidth, frameHeight, null);
			g2.dispose();
		}
	}
}