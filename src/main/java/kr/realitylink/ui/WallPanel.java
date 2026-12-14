package kr.realitylink.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import kr.realitylink.common.ItemType;
import kr.realitylink.game.GameState;
import kr.realitylink.game.InteractionManager;
import kr.realitylink.mirror.MirrorView;

public class WallPanel extends JPanel {
	private CardLayout cardLayout;
	private InventoryPanel inventoryPanel;
	private JPopupMenu dialoguePopup;
	private Timer dialogueTimer;
	private final Timer dialogueCloseTimer = new Timer(1500, e -> dialoguePopup.setVisible(false));
	private KeyPanel keyPanel;
	private CircuitPanel circuitPanel;
	private SafePanel safePanel;
	private JPanel[] walls, walls_dark;
	private int currentwall = 0;
	private final Runnable onMirrorClick;
	private final GameState gameState;
	private final InteractionManager interactionManager;
	private final ImageIcon ladder = new ImageIcon(getClass().getResource("/assets/objects/ladder.png"));
	private final ImageIcon tie = new ImageIcon(getClass().getResource("/assets/objects/cable_tie.png"));
	private final ImageIcon vent = new ImageIcon(getClass().getResource("/assets/objects/vent.png"));
	private final ImageIcon plant1 = new ImageIcon(getClass().getResource("/assets/objects/planted_plant.png"));
	private final ImageIcon plant2 = new ImageIcon(getClass().getResource("/assets/objects/planted_plant2.png"));
	private final ImageIcon switchHandle = new ImageIcon(getClass().getResource("/assets/objects/switch_handle.png"));
	private final ImageIcon switchOn = new ImageIcon(getClass().getResource("/assets/objects/switch_on.png"));
	private final ImageIcon switchOff = new ImageIcon(getClass().getResource("/assets/objects/switch_off.png"));
	private final ImageIcon circuit = new ImageIcon(getClass().getResource("/assets/objects/circuit.png"));
	private final ImageIcon safePower = new ImageIcon(getClass().getResource("/assets/objects/safe_power.png"));

	private final ImageIcon picture = new ImageIcon(getClass().getResource("/assets/room/picture.png"));
	private final ImageIcon ending = new ImageIcon(getClass().getResource("/assets/room/ending.png"));
	private final ImageIcon backImage = new ImageIcon(getClass().getResource("/assets/objects/back.png"));

	private MirrorView mirrorView;

	private JPanel createWall(int index, boolean dark) {
		final int wallIndex = index;
		JPanel wall = new JPanel(new BorderLayout());
		String path;

		if (dark) {
			path = "/assets/room/wall" + (index + 1) + "_dark.png";
		} else {
			path = "/assets/room/wall" + (index + 1) + ".png";
		}
		ImageIcon image = new ImageIcon(getClass().getResource(path));

		// 벽 이미지 그리기 & 아이템 그리기
		JLabel label = new JLabel() {
			@Override
			protected void paintComponent(Graphics g) {
				super.paintComponent(g);

				g.drawImage(image.getImage(), 0, 0, getWidth(), getHeight(), this);

				// 사다리(획득 전)
				if (wallIndex == 0 && !gameState.hasCollected(ItemType.LADDER) && !gameState.isLadderPlaced()) {
					g.drawImage(ladder.getImage(), (int) (getWidth() * InteractionConfig.LADDER_PICKUP_X_MIN),
							(int) (getHeight() * InteractionConfig.LADDER_PICKUP_Y_MIN),
							(int) (getWidth()
									* (InteractionConfig.LADDER_PICKUP_X_MAX - InteractionConfig.LADDER_PICKUP_X_MIN)),
							(int) (getHeight()
									* (InteractionConfig.LADDER_PICKUP_Y_MAX - InteractionConfig.LADDER_PICKUP_Y_MIN)),
							this);
				}

				// 사다리(설치됨)
				if (wallIndex == 3 && gameState.isLadderPlaced()) {
					g.drawImage(ladder.getImage(), (int) (getWidth() * InteractionConfig.LADDER_PLACED_X_MIN),
							(int) (getHeight() * InteractionConfig.LADDER_PLACED_Y_MIN),
							(int) (getWidth()
									* (InteractionConfig.LADDER_PLACED_X_MAX - InteractionConfig.LADDER_PLACED_X_MIN)),
							(int) (getHeight()
									* (InteractionConfig.LADDER_PLACED_Y_MAX - InteractionConfig.LADDER_PLACED_Y_MIN)),
							this);
				}

				// 환풍구 덮개
				if (wallIndex == 3 && !gameState.isVentOpened()) {
					g.drawImage(vent.getImage(), (int) (getWidth() * InteractionConfig.VENT_X_MIN),
							(int) (getHeight() * InteractionConfig.VENT_Y_MIN),
							(int) (getWidth() * (InteractionConfig.VENT_X_MAX - InteractionConfig.VENT_X_MIN)),
							(int) (getHeight() * (InteractionConfig.VENT_Y_MAX - InteractionConfig.VENT_Y_MIN)), this);
				}

				// 케이블타이
				if (wallIndex == 3 && !gameState.isTieCut()) {
					// 위쪽 케이블 타이
					g.drawImage(tie.getImage(), (int) (getWidth() * InteractionConfig.TIE_UP_X_MIN),
							(int) (getHeight() * InteractionConfig.TIE_UP_Y_MIN),
							(int) (getWidth() * (InteractionConfig.TIE_UP_X_MAX - InteractionConfig.TIE_UP_X_MIN)),
							(int) (getHeight() * (InteractionConfig.TIE_UP_Y_MAX - InteractionConfig.TIE_UP_Y_MIN)),
							this);

					// 아래쪽 케이블 타이
					g.drawImage(tie.getImage(), (int) (getWidth() * InteractionConfig.TIE_LOW_X_MIN),
							(int) (getHeight() * InteractionConfig.TIE_LOW_Y_MIN),
							(int) (getWidth() * (InteractionConfig.TIE_LOW_X_MAX - InteractionConfig.TIE_LOW_X_MIN)),
							(int) (getHeight() * (InteractionConfig.TIE_LOW_Y_MAX - InteractionConfig.TIE_LOW_Y_MIN)),
							this);
				}

				// 화분 - 식물
				if (wallIndex == 0 && gameState.isPlantPlanted()) {
					if (gameState.isPlantWatered()) {
						g.drawImage(plant2.getImage(), (int) (getWidth() * InteractionConfig.PLANTED_X_MIN),
								(int) (getHeight() * InteractionConfig.PLANTED_Y_MIN),
								(int) (getWidth()
										* (InteractionConfig.PLANTED_X_MAX - InteractionConfig.PLANTED_X_MIN)),
								(int) (getHeight()
										* (InteractionConfig.PLANTED_Y_MAX - InteractionConfig.PLANTED_Y_MIN)),
								this);
					} else {
						g.drawImage(plant1.getImage(), (int) (getWidth() * InteractionConfig.PLANTED_X_MIN),
								(int) (getHeight() * InteractionConfig.PLANTED_Y_MIN),
								(int) (getWidth()
										* (InteractionConfig.PLANTED_X_MAX - InteractionConfig.PLANTED_X_MIN)),
								(int) (getHeight()
										* (InteractionConfig.PLANTED_Y_MAX - InteractionConfig.PLANTED_Y_MIN)),
								this);
					}
				}

				// 식물이 뱉은 스위치 손잡이
				if (wallIndex == 0 && gameState.isPlantWatered() && !gameState.hasCollected(ItemType.SWITCH_HANDLE)) {
					g.drawImage(switchHandle.getImage(), (int) (getWidth() * InteractionConfig.SWITCH_X_MIN),
							(int) (getHeight() * InteractionConfig.SWITCH_Y_MIN),
							(int) (getWidth() * (InteractionConfig.SWITCH_X_MAX - InteractionConfig.SWITCH_X_MIN)),
							(int) (getHeight() * (InteractionConfig.SWITCH_Y_MAX - InteractionConfig.SWITCH_Y_MIN)),
							this);
				}

				// 설치한 손잡이: 불을 켜면 위로, 끄면 아래로
				if (wallIndex == 2 && gameState.isLeverPlaced()) {
					ImageIcon lever = dark ? switchOff : switchOn;
					int x = (int) Math.round(getWidth() * InteractionConfig.LIGHT_SWITCH_X_MIN);
					int y = (int) Math.round(getHeight() * InteractionConfig.LIGHT_SWITCH_Y_MIN);
					int width = (int) Math.round(getWidth() * InteractionConfig.LIGHT_SWITCH_X_MAX) - x;
					int height = (int) Math.round(getHeight() * InteractionConfig.LIGHT_SWITCH_Y_MAX) - y;

					g.drawImage(lever.getImage(), x, y, width, height, this);
				}

				// 회로를 연결하면 방 조명과 관계없이 금고에 불이 들어옴
				if (wallIndex == 3 && gameState.isCircuitCombined()) {
					int x = (int) Math.round(getWidth() * InteractionConfig.SAFE_X_MIN);
					int y = (int) Math.round(getHeight() * InteractionConfig.SAFE_Y_MIN);
					int width = (int) Math.round(getWidth() * InteractionConfig.SAFE_X_MAX) - x;
					int height = (int) Math.round(getHeight() * InteractionConfig.SAFE_Y_MAX) - y;

					g.drawImage(safePower.getImage(), x, y, width, height, this);
				}

				// 회로 기판 (발견 이후)
				if (wallIndex == 3 && dark && gameState.isCircuitRevealed()) {
					g.drawImage(circuit.getImage(), (int) (getWidth() * InteractionConfig.CIRCUIT_X_MIN),
							(int) (getHeight() * InteractionConfig.CIRCUIT_Y_MIN),
							(int) (getWidth() * (InteractionConfig.CIRCUIT_X_MAX - InteractionConfig.CIRCUIT_X_MIN)),
							(int) (getHeight() * (InteractionConfig.CIRCUIT_Y_MAX - InteractionConfig.CIRCUIT_Y_MIN)),
							this);
				}
			}
		};

		// 아이템 & 맵 상호작용 배치

		label.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {

				if (gameState.isInputLocked()) {
					return;
				}

				// 우클릭: 아이템 선택 취소
				if (SwingUtilities.isRightMouseButton(e)) {
					inventoryPanel.clearSelection();
					return;
				}

				if (!SwingUtilities.isLeftMouseButton(e)) {
					return;
				}

				int x = e.getX();
				int width = label.getWidth();

				// 벽 전환
				if (x < width * InteractionConfig.PRVIOUS_WALL_X_MAX) {
					previousWall();
					return;
				}

				if (x > width * InteractionConfig.NEXT_WALL_X_MAX) {
					nextWall();
					return;
				}

				// 거울
				if (wallIndex == 0 && InteractionConfig.isInside(e, InteractionConfig.getBounds("MIRROR"))) {
					if (gameState.isFirstMirror()) {
						gameState.setFirstMirror(false);
						showDialogs(1000, new Runnable() {
							@Override
							public void run() {
								onMirrorClick.run();
							}
						}, "잠깐, 거울 속에…", "다른 방이 보여.", "어? 손이 들어가.", "그럼 저쪽 물건도…", "꺼낼 수 있을까?");
					} else {
						onMirrorClick.run();
					}
					return;
				}

				// 사다리 획득
				if (interactionManager.getLadder(wallIndex == 0
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("LADDER_PICKUP")))) {
					showDialog("사다리네. 챙겨 두자.");
					label.repaint();
					return;
				}

				// 사다리 설치
				if (interactionManager.placeLadder(wallIndex == 3
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("LADDER_PLACED")))) {
					showDialog("됐다. 이제 환풍구에 손이 닿네.");
					label.repaint();
					return;
				}

				// 케이블타이 제거
				boolean tieClicked = wallIndex == 3
						&& (InteractionConfig.isInside(e, InteractionConfig.getBounds("TIE_UP"))
								|| InteractionConfig.isInside(e, InteractionConfig.getBounds("TIE_LOW")));

				if (interactionManager.cutTie(tieClicked)) {
					showDialog("끊었다. 이제 열리려나?");
					label.repaint();
					return;
				}

				// 환풍구
				boolean ventClicked = wallIndex == 3
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("VENT"));

				if (ventClicked) {

					if (!gameState.isLadderPlaced()) {
						showDialog("너무 높아. 뭘 딛고 올라서야겠어.");

					} else if (!gameState.isTieCut()) {
						showDialog("케이블 타이네. 가위로 자르면…");

					} else if (interactionManager.openVent(true)) {
						showDialog("생각보다 쉽게 열리네.");

					} else if (!gameState.isVentLightened()) {

						if (interactionManager.lightVent(true)) {
							showDialogs(1000, "휴대폰으로 비춰 보자.", "잠깐, 저 소리…", "빛을 피해 달아나나 봐.");
						} else {
							showDialogs(1000, "윽! 뭐가 달려들었어!", "휴대폰으로 비춰 봐야겠어.");
						}

					} else if (interactionManager.canEnterVent(true)) {
						showWall(4);
					}

					label.repaint();
					return;
				}

				// 화분에 식물 심기
				boolean potClicked = wallIndex == 0
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("POT"));

				if (potClicked && !gameState.isPlantPlanted()) {

					if (interactionManager.plantSeedling(true)) {
						showDialog("여기가 환풍구보단 낫겠지.");
						label.repaint();
					} else {
						showDialog("흙만 남았네. 뭘 좀 심어 볼까?");
					}
					return;
				}

				// 심은 식물에 물주기
				boolean plantedClicked = wallIndex == 0
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("PLANTED"));

				if (plantedClicked && gameState.isPlantPlanted() && !gameState.isPlantWatered()) {

					if (interactionManager.waterPlant(true)) {
						showDialogs(1000, "자, 물 좀 마셔.", "어? 뭘 뱉었어.");
						label.repaint();
					} else {
						showDialog("뭘 물고 있네. 컵에 물 좀 떠다 줄까?");
					}
					return;
				}

				// 세면대에서 물 받기
				if (wallIndex == 1 && InteractionConfig.isInside(e, InteractionConfig.getBounds("SINK"))) {

					if (interactionManager.fillCup(true)) {
						showDialog("이 정도면 충분하겠지.");
					} else {
						showDialog("물은 나오네. 뭘로 받아 가지?");
					}
					return;
				}

				// 스위치 손잡이 획득
				if (interactionManager.getSwitchHandle(
						wallIndex == 0 && InteractionConfig.isInside(e, InteractionConfig.getBounds("SWITCH")))) {
					showDialog("스위치 손잡이? 이걸 왜 물고 있었지?");
					label.repaint();
					return;
				}

				if (wallIndex == 2 && InteractionConfig.isInside(e, InteractionConfig.getBounds("LIGHT_SWITCH"))) {

					// 손잡이가 설치되지 않은 경우
					if (!gameState.isLeverPlaced()) {

						if (interactionManager.placeLever(true)) {
							showDialog("딱 맞네. 이제 불을 끌 수 있겠어.");
							label.repaint();
						} else {
							showDialog("손잡이가 빠졌어. 어디 떨어졌나?");
						}

						return;
					}

					// 손잡이가 설치된 경우: 조명 전환
					gameState.setLightsOff(!gameState.isLightsOff());
					showWall(currentwall);

					return;
				}

				// 액자 확대
				if (wallIndex == 2 && InteractionConfig.isInside(e, InteractionConfig.getBounds("PICTURE"))) {
					if (dialoguePopup != null) {
						dialoguePopup.setVisible(false);
					}
					cardLayout.show(WallPanel.this, "picture");
					return;
				}

				// 문 상호작용
				if (wallIndex == 2 && InteractionConfig.isInside(e, InteractionConfig.getBounds("DOOR"))) {

					if (gameState.isDoorOpened()) {
						showEnding();
						return;
					} else if (inventoryPanel.getSelectedItem() != ItemType.KEY) {
						if (gameState.isFirstDoor()) {
							gameState.setFirstDoor(false);
							showDialogs(1000, "비스듬한 흠집 세 줄…", "방금 이 문으로 들어왔잖아.");
							return;
						}
						showDialog("잠겼네. 열쇠가 필요해.");

					} else if (interactionManager.openDoor(true, keyPanel.getDepths())) {
						showDialogs(1000, "…돌아간다.", "이제 나갈 수 있겠지?");
						return;
					} else {
						showDialog("안 맞아. 열쇠 홈의 높이를 바꿔 볼까?");
						return;
					}

					return;
				}

				// 숨겨진 회로 발견
				if (wallIndex == 3 && dark && !gameState.isCircuitRevealed()
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("CIRCUIT_HINT"))) {

					gameState.setCircuitRevealed(true);
					showDialog("벽지 뒤에 회로 기판이 있었네.");
					label.repaint();
					return;
				}

				// 회로 기판 조작
				if (wallIndex == 3 && dark && gameState.isCircuitRevealed()
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("CIRCUIT"))) {

					openCircuitPanel();
					return;
				}

				// 금고 상호작용
				if (wallIndex == 3 && InteractionConfig.isInside(e, InteractionConfig.getBounds("SAFE"))) {

					if (gameState.hasCollected(ItemType.KEY)) {
						showDialog("더 꺼낼 건 없네.");
					} else if (gameState.isCircuitCombined()) {
						openSafePanel();
					} else {
						showDialog("먹통이야. 전기가 안 들어오나?");
					}

					return;
				}
			}
		});

		wall.add(label, BorderLayout.CENTER);
		return wall;
	}

	// 액자와 환풍구에서 사용하는 돌아가기 버튼
	private void drawBackButton(Graphics g, JLabel label) {
		int width = label.getWidth();
		int height = label.getHeight();

		g.drawImage(backImage.getImage(), (int) (width * InteractionConfig.BACK_X_MIN),
				(int) (height * InteractionConfig.BACK_Y_MIN),
				(int) (width * (InteractionConfig.BACK_X_MAX - InteractionConfig.BACK_X_MIN)),
				(int) (height * (InteractionConfig.BACK_Y_MAX - InteractionConfig.BACK_Y_MIN)), label);
	}

	// 액자 확대 화면
	private final JLabel pictureLabel = new JLabel() {
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(picture.getImage(), 0, 0, getWidth(), getHeight(), this);
			drawBackButton(g, this);
		}
	};

	// 문 너머의 다음 방
	private int endingAlpha = 0;
	private final JLabel endingLabel = new JLabel() {
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(ending.getImage(), 0, 0, getWidth(), getHeight(), this);

			if (endingAlpha == 0)
				return;

			// 다음 방이 비치도록 화면을 어둡게 하고 중앙에 엔딩 문구 표시
			g.setColor(new Color(15, 10, 16, endingAlpha * 2 / 3));
			g.fillRect(0, 0, getWidth(), getHeight());

			String text = "End...?";
			int size = Math.min(getWidth() / 8, getHeight() / 7);
			g.setFont(new Font(Font.SERIF, Font.PLAIN, size));
			FontMetrics metrics = g.getFontMetrics();
			int x = (getWidth() - metrics.stringWidth(text)) / 2;
			int y = (getHeight() + metrics.getAscent() - metrics.getDescent()) / 2;
			g.setColor(new Color(234, 217, 185, endingAlpha));
			g.drawString(text, x, y);

			// 엔딩 문구 아래에 종료 방법 표시
			String hint = "ESC를 눌러서 종료";
			g.setFont(getFont().deriveFont(Font.PLAIN, Math.max(14f, size / 5f)));
			int hintX = (getWidth() - g.getFontMetrics().stringWidth(hint)) / 2;
			g.drawString(hint, hintX, y + size * 3 / 5);
		}
	};

	// 환풍구 내부
	ImageIcon ventPlant = new ImageIcon(getClass().getResource("/assets/room/vent_plant.png"));
	ImageIcon ventNone = new ImageIcon(getClass().getResource("/assets/room/vent.png"));

	JLabel ventInside = new JLabel() {
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);

			ImageIcon image;

			if (gameState.hasCollected(ItemType.PLANT)) {
				image = ventNone;
			} else {
				image = ventPlant;
			}

			g.drawImage(image.getImage(), 0, 0, getWidth(), getHeight(), this);
			drawBackButton(g, this);
		}
	};

	public WallPanel(Runnable onMirrorClick, InventoryPanel inventoryPanel, GameState gameState,
			InteractionManager interactionManager) {
		dialogueCloseTimer.setRepeats(false);
		this.onMirrorClick = onMirrorClick;
		this.inventoryPanel = inventoryPanel;
		this.gameState = gameState;
		this.interactionManager = interactionManager;
		cardLayout = new CardLayout();
		walls = new JPanel[4];
		walls_dark = new JPanel[4];

		setLayout(cardLayout);

		// 벽 이미지 cardLayout에 등록
		for (int i = 0; i < walls.length; ++i) {
			walls[i] = createWall(i, false);
			add(walls[i], "wall" + i);

			walls_dark[i] = createWall(i, true);
			add(walls_dark[i], "wall" + i + "_dark");
		}

		keyPanel = new KeyPanel(new Runnable() {
			@Override
			public void run() {
				showWall(currentwall);
			}
		});

		circuitPanel = new CircuitPanel(new Runnable() {
			@Override
			public void run() {
				showWall(currentwall);
			}
		}, gameState);

		safePanel = new SafePanel(new Runnable() {
			@Override
			public void run() {
				showWall(currentwall);
			}
		}, gameState, interactionManager);

		pictureLabel.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				if (gameState.isInputLocked() || !SwingUtilities.isLeftMouseButton(e)) {
					return;
				}

				// 확대하기 전의 벽과 조명 상태로 복귀
				if (InteractionConfig.isInside(e, InteractionConfig.getBounds("BACK"))) {
					showWall(currentwall);
				}
			}
		});

		ventInside.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {

				if (gameState.isInputLocked()) {
					return;
				}

				// 우클릭: 아이템 선택 취소
				if (SwingUtilities.isRightMouseButton(e)) {
					inventoryPanel.clearSelection();
					return;
				}

				if (!SwingUtilities.isLeftMouseButton(e)) {
					return;
				}

				// 환풍구 나가기
				if (InteractionConfig.isInside(e, InteractionConfig.getBounds("BACK"))) {
					showWall(3);
					return;
				}

				// 환풍구 내부 식물 획득
				if (interactionManager.getPlant(InteractionConfig.isInside(e, InteractionConfig.getBounds("PLANT")))) {

					showDialog("이런 데서 어떻게 자랐지?");
					ventInside.repaint();
					return;
				}
			}
		});

		add(ventInside, "wall4");
		add(pictureLabel, "picture");
		add(endingLabel, "ending");
		add(keyPanel, "key");
		add(circuitPanel, "circuit");
		add(safePanel, "safe");
	}

	// 열린 문을 다시 클릭하면 인벤토리를 숨기고 다음 방에서 종료
	private void showEnding() {
		if (dialoguePopup != null) {
			dialoguePopup.setVisible(false);
		}
		gameState.setInputLocked(true);
		inventoryPanel.setVisible(false);
		cardLayout.show(this, "ending");

		// 인벤토리가 사라지고 다음 방이 화면을 채운 뒤 대사 출력
		SwingUtilities.invokeLater(() -> showDialogs(1000, this::showLastLine, "…방이 또 있어?", "저 문에도 흠집이 세 줄…",
				"그 사람도 여기까지 왔을까?", "저 의자에 앉으면…", "거울이 정면에 보이겠네.", "그런데 왜 천을 덮어 놨지?", "똑. 똑. 똑.", "…누구세요?", "똑. 똑. 똑.",
				"편지에 적힌 그 소리…", "잠깐, 문 쪽이 아니야."));
	}

	// 잠시 방을 바라본 뒤 마지막 독백 출력
	private void showLastLine() {
		// 연속 대사가 끝나도 엔딩에서는 조작할 수 없도록 유지
		gameState.setInputLocked(true);
		Timer pause = new Timer(1000, e -> {
			showDialog("…거울 안쪽에서 들려.");
			showEndingText();
		});
		pause.setRepeats(false);
		pause.start();
	}

	// 마지막 독백이 사라지고 1초 뒤부터 엔딩 문구를 서서히 표시
	private void showEndingText() {
		Timer fade = new Timer(40, null);
		fade.setInitialDelay(dialogueCloseTimer.getInitialDelay() + 1000);
		fade.addActionListener(e -> {
			endingAlpha = Math.min(255, endingAlpha + 8);
			endingLabel.repaint();
			if (endingAlpha == 255)
				fade.stop();
		});
		fade.start();
	}

	// 거울 화면 열기
	public void openMirrorPanel(MirrorView view) {
		if (mirrorView != null)
			return;

		mirrorView = view;
		add(mirrorView, "mirror");
		cardLayout.show(this, "mirror");

		mirrorView.open();
	}

	// 기존 방으로 돌아가기
	public void closeMirrorPanel() {
		showWall(currentwall);

		remove(mirrorView);
		mirrorView = null;
	}

	// 열쇠 조작 화면 열기
	public void openKeyPanel() {
		if (gameState.isInputLocked() || mirrorView != null) {
			return;
		}

		cardLayout.show(this, "key");
	}

	// 회로 퍼즐 화면 열기
	public void openCircuitPanel() {
		if (gameState.isInputLocked()) {
			return;
		}

		cardLayout.show(this, "circuit");
	}

	// 금고 조작 화면 열기
	public void openSafePanel() {
		if (gameState.isInputLocked()) {
			return;
		}

		cardLayout.show(this, "safe");
	}

	// 벽 보이기
	public void showWall(int index) {

		if (index == 4) {
			cardLayout.show(this, "wall4");
		} else if (gameState.isLightsOff()) {
			cardLayout.show(this, "wall" + index + "_dark");
		} else {
			cardLayout.show(this, "wall" + index);
		}

		currentwall = index;

		if (!gameState.isIntro1Shown() && index == 2) {
			gameState.setIntro1Shown(true);
			// 없으면 해당 패널 표시 이전에 출력되려해서 오류남
			SwingUtilities.invokeLater(new Runnable() {
				@Override
				public void run() {
					showDialogs(1000, "편지에 적힌 그 방이네.", "뭐라도 남아 있을 텐데…", "잠깐.", "저 문이 왜 내 앞에 있지?");
				}
			});
		}

		if (!gameState.isIntro2Shown() && index == 0) {
			gameState.setIntro2Shown(true);
			showDialogs(1000, "문이 없어.", "왜 거울이 있지?", "분명 여기로 들어왔는데…");
		}
	}

	// 다음 벽으로 넘기기
	public void nextWall() {
		if (currentwall != 4) {
			showWall((currentwall + 1) % walls.length);
		}
	}

	// 이전 벽으로 넘기기
	public void previousWall() {
		if (currentwall != 4) {
			showWall((currentwall - 1 + walls.length) % walls.length);
		}
	}

	// 단일 대사는 마지막으로 표시한 시점부터 1.5초 뒤에 닫기
	public void showDialog(String message) {
		showDialoguePopup(message);
		dialogueCloseTimer.restart();
	}

	// 단일 대사와 연속 대사에서 공통으로 사용하는 대사창
	private void showDialoguePopup(String message) {

		if (dialoguePopup != null) {
			dialoguePopup.setVisible(false);
		}

		dialoguePopup = new JPopupMenu();
		dialoguePopup.setOpaque(false);
		dialoguePopup.setBorder(BorderFactory.createEmptyBorder());
		dialoguePopup.setBackground(new Color(0, 0, 0, 0));
		dialoguePopup.setLightWeightPopupEnabled(true);
		dialoguePopup.setBorderPainted(false);

		JLabel text = new JLabel(message);
		text.setFont(text.getFont().deriveFont(text.getFont().getSize2D() + 12f));
		text.setOpaque(true);
		text.setBackground(new Color(49, 36, 34));
		text.setForeground(new Color(250, 235, 206));
		text.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

		dialoguePopup.add(text);

		int x = (getWidth() - dialoguePopup.getPreferredSize().width) / 2;
		int y = getHeight() - dialoguePopup.getPreferredSize().height - 40;

		dialoguePopup.show(this, x, y);
	}

	// 연속되는 대사 출력 (오버로딩)
	public void showDialogs(int delay, String... messages) {
		showDialogs(delay, null, messages);
	}

	// 연속되는 대사 출력 : Runnable을 받아 대사 출력 종료 후에 실행
	public void showDialogs(int delay, Runnable onComplete, String... messages) {
		if (dialogueTimer != null && dialogueTimer.isRunning()) {
			return;
		}
		if (messages.length == 0) {
			if (onComplete != null) {
				onComplete.run();
			}
			return;
		}

		gameState.setInputLocked(true);

		// 단일 대사의 타이머가 연속 대사를 닫지 않도록 중지
		dialogueCloseTimer.stop();
		final int[] index = { 0 };
		showDialoguePopup(messages[index[0]++]);

		dialogueTimer = new Timer(delay, null);

		dialogueTimer.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				if (index[0] < messages.length) {
					showDialoguePopup(messages[index[0]++]);
				} else {
					dialogueTimer.stop();

					if (dialoguePopup != null) {
						dialoguePopup.setVisible(false);
					}

					gameState.setInputLocked(false);

					if (onComplete != null) {
						onComplete.run();
					}
				}
			}
		});

		dialogueTimer.start();
	}
}
