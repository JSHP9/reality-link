package kr.realitylink.mirror;

import kr.realitylink.ai.CameraService;
import kr.realitylink.common.ItemType;
import kr.realitylink.common.ItemAcquiredListener;
import kr.realitylink.ui.InteractionConfig;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import org.opencv.videoio.Videoio;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

// 거울 화면 및 아이템 획득 관리
public class MirrorView extends JPanel {

	private static final Color PANEL = new Color(33, 27, 29);
	private static final Color INK = new Color(232, 223, 217);

	private final MirrorScanner scanner;
	private final CameraService camera;
	private final ItemAcquiredListener listener;

	private ItemType pendingItem; // 발견한 아이템

	private final MirrorPanel mirrorPanel = new MirrorPanel();
	private final Timer timer = new Timer(80, e -> updateCameraView()); // 영상 갱신

	private final JLabel status = label("카메라를 연결하는 중입니다.");

	private final JButton captureButton = button("scan", "카메라로 물체 인식");
	private final JButton claim = button("claim", "인벤토리에 가져오기");
	private final JButton discard = button("discard", "버리기");

	private final ImageIcon backImage = new ImageIcon(getClass().getResource("/assets/objects/back.png"));
	private final JButton closeButton = new JButton() {
		@Override
		protected void paintComponent(Graphics g) {
			g.drawImage(backImage.getImage(), 0, 0, getWidth(), getHeight(), this);
		}
	};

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

	// 화면 구성
	private void createScreen() {
	    // 안내문과 버튼 뒤까지 거울 화면이 이어지도록 패널 전체에 그리기
	    JPanel body = mirrorPanel;
	    body.setBackground(PANEL);
	    body.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

	    JLabel instruction = label("<html><div align='right'>물체가 거울에 보이면<br>카메라 버튼을 눌러 주세요.</div></html>");
	    instruction.setFont(instruction.getFont().deriveFont(instruction.getFont().getSize2D() + 12f));
	    instruction.setHorizontalAlignment(SwingConstants.RIGHT);
	    body.add(instruction, BorderLayout.NORTH);

	    captureButton.setDisabledIcon(new ImageIcon(getClass().getResource("/assets/objects/scan_disabled.png")));

	    // 인식 결과가 나오기 전에도 두 버튼의 자리는 비워 두기
	    JPanel actions = new JPanel(new GridLayout(2, 1, 0, 10));
	    actions.setOpaque(false);
	    actions.add(claim);
	    actions.add(discard);

	    // 상태 문구가 바뀌어도 카메라 버튼이 움직이지 않도록 두 줄 높이로 고정
	    status.setPreferredSize(new Dimension(174, status.getPreferredSize().height * 2));
	    status.setMinimumSize(status.getPreferredSize());
	    status.setVerticalAlignment(SwingConstants.BOTTOM);

	    JPanel sidePanel = new JPanel(new GridBagLayout());
	    sidePanel.setOpaque(false);
	    GridBagConstraints gbc = new GridBagConstraints();
	    gbc.gridx = 0;
	    gbc.insets = new Insets(5, 0, 5, 0);
	    sidePanel.add(status, gbc);
	    sidePanel.add(captureButton, gbc);
	    sidePanel.add(actions, gbc);
	    body.add(sidePanel, BorderLayout.EAST);

	    // 공용 돌아가기 버튼을 거울 화면 위에 표시
	    closeButton.setBorderPainted(false);
	    closeButton.setContentAreaFilled(false);
	    closeButton.getAccessibleContext().setAccessibleName("뒤로 가기");

	    setLayout(null);
	    add(closeButton);
	    add(body);
	}

	@Override
	public void doLayout() {
		int width = getWidth();
		int height = getHeight();
		mirrorPanel.setBounds(0, 0, width, height);
		closeButton.setBounds(
				(int) (width * InteractionConfig.BACK_X_MIN),
				(int) (height * InteractionConfig.BACK_Y_MIN),
				(int) (width * (InteractionConfig.BACK_X_MAX - InteractionConfig.BACK_X_MIN)),
				(int) (height * (InteractionConfig.BACK_Y_MAX - InteractionConfig.BACK_Y_MIN)));
	}

	// 카메라 영상이 갱신될 때 겹쳐 있는 버튼도 다시 그리기
	@Override
	public boolean isOptimizedDrawingEnabled() {
		return false;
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
			status.setText("<html><center>이전 카메라 연결을<br>정리하는 중입니다.</center></html>");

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
				status.setText("<html><center>카메라가 종료되었습니다.<br>거울을 다시 열어 주세요.</center></html>");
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
		status.setText("물체를 찾는 중입니다.");

		scanner.scanYolo(frame, item -> runUI(() -> showDetectedItem(item)));
	}

	// 탐지 결과 표시
	private void showDetectedItem(ItemType item) {
		scanning = false;
		pendingItem = item;

		if (item == null) {
			status.setText("<html><center>물체를 찾지 못했습니다.<br>다시 스캔하세요.</center></html>");
		} else {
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
		close();
	}

	// 아이템 버리기
	private void discardItem() {
		pendingItem = null;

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

	// 카메라와 인식 결과 버튼에 기본 이미지와 누른 이미지 적용
	private static JButton button(String name, String description) {
		String path = "/assets/objects/" + name;
		JButton button = new JButton(new ImageIcon(MirrorView.class.getResource(path + ".png")));
		button.setPressedIcon(new ImageIcon(MirrorView.class.getResource(path + "_down.png")));
		button.setBorder(null);
		button.setContentAreaFilled(false);
		button.setFocusPainted(false);
		button.getAccessibleContext().setAccessibleName(description);
		return button;
	}

	// 카메라 영상 및 아이템 출력 패널
	private final class MirrorPanel extends JPanel {
		private BufferedImage frame;

		MirrorPanel() {
			super(new BorderLayout(0, 12));
		}

		// 카메라 영상 갱신
		void setFrame(BufferedImage image) {
			frame = image;
			repaint();
		}

		// 거울 화면에 사용할 1번 벽
		private static final ImageIcon mirrorWall = new ImageIcon(MirrorView.class.getResource("/assets/room/wall1.png"));

		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);

			// 1번 벽 원화(1200 x 620)의 거울 중심(535, 295)을 화면 가운데에 맞추기
			double zoom = Math.max(getHeight() / 280.0, getWidth() / (535.0 * 2));
			double centerX = getWidth() / 2.0;
			double centerY = getHeight() / 2.0;
			int x = (int) Math.round(centerX - 535 * zoom);
			int y = (int) Math.round(centerY - 295 * zoom);
			int width = (int) Math.round(1200 * zoom);
			int height = (int) Math.round(620 * zoom);
			g.drawImage(mirrorWall.getImage(), x, y, width, height, this);

			double mirrorWidth = 198 * zoom;
			if (pendingItem != null) {
				// 인식한 아이템은 원래 비율을 유지해 거울 가운데에 표시
				ImageIcon icon = pendingItem.image();
				double scale = Math.min(mirrorWidth * 0.6 / icon.getIconWidth(), getHeight() * 0.45 / icon.getIconHeight());
				int w = (int) Math.round(icon.getIconWidth() * scale);
				int h = (int) Math.round(icon.getIconHeight() * scale);
				g.drawImage(icon.getImage(), (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
				return;
			}

			if (frame == null)
				return;

			// 거울 안쪽에만 카메라 영상 표시
			double mirrorHeight = 402 * zoom;
			Shape clip = g.getClip();
			Area mirror = new Area(new Ellipse2D.Double(centerX - mirrorWidth / 2, centerY - mirrorHeight / 2,
					mirrorWidth, mirrorHeight));
			if (clip != null)
				mirror.intersect(new Area(clip));
			g.setClip(mirror);

			// 영상 비율을 유지하면서 거울에 보이는 영역 채우기
			double scale = Math.max(mirrorWidth / frame.getWidth(), (double) getHeight() / frame.getHeight());
			int w = (int) Math.ceil(frame.getWidth() * scale);
			int h = (int) Math.ceil(frame.getHeight() * scale);
			g.drawImage(frame, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
			g.setClip(clip);
		}
	}
}
