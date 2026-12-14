package kr.realitylink.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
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

	// 3번 벽 액자 범위
	private static final double[] PICTURE_BOUNDS = { 140.0 / 1200, 441.0 / 1200, 126.0 / 620, 365.0 / 620 };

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
				    g.drawImage(circuit.getImage(),
				            (int) (getWidth() * InteractionConfig.CIRCUIT_X_MIN),
				            (int) (getHeight() * InteractionConfig.CIRCUIT_Y_MIN),
				            (int) (getWidth() * (InteractionConfig.CIRCUIT_X_MAX
				                    - InteractionConfig.CIRCUIT_X_MIN)),
				            (int) (getHeight() * (InteractionConfig.CIRCUIT_Y_MAX
				                    - InteractionConfig.CIRCUIT_Y_MIN)),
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
						showDialogs(1500, new Runnable() {
							@Override
							public void run() {
								onMirrorClick.run();
							}
						}, "이건… 거울이 맞나?", "전혀 다른 곳이 비치고 있잖아.", "잠깐, 손이 통과했어…?", "그럼 저쪽에 있는 물건도 가져올 수 있는 건가?",
								"마침 조사 내용을 기록할 메모장이 필요했는데…", "책이나 수첩 같은 게 있으면 한번 가져와 볼까?");
					} else {
						onMirrorClick.run();
					}
					return;
				}

				// 사다리 획득
				if (interactionManager.getLadder(wallIndex == 0
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("LADDER_PICKUP")))) {
					showDialog("사다리를 획득했다. 이거면 높은데에도 손이 닿겠어.");
					label.repaint();
					return;
				}

				// 사다리 설치
				if (interactionManager.placeLadder(wallIndex == 3
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("LADDER_PLACED")))) {
					showDialog("사다리를 설치했다. 이젠 환풍구에도 손이 닿겠지.");
					label.repaint();
					return;
				}

				// 케이블타이 제거
				boolean tieClicked = wallIndex == 3
						&& (InteractionConfig.isInside(e, InteractionConfig.getBounds("TIE_UP"))
								|| InteractionConfig.isInside(e, InteractionConfig.getBounds("TIE_LOW")));

				if (interactionManager.cutTie(tieClicked)) {
					showDialog("가위로 환풍구를 막고있던 케이블타이를 제거했다.");
					label.repaint();
					return;
				}

				// 환풍구
				boolean ventClicked = wallIndex == 3
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("VENT"));

				if (ventClicked) {

					if (!gameState.isLadderPlaced()) {
						showDialog("너무 높아서 손이 닿지 않는다.");

					} else if (!gameState.isTieCut()) {
						showDialog("케이블타이가 방해된다. 가위가 있었다면...");

					} else if (interactionManager.openVent(true)) {
						showDialog("열었다!");

					} else if (!gameState.isVentLightened()) {

						if (interactionManager.lightVent(true)) {
							showDialogs(1500, "휴대폰으로 안쪽을 비추었다.", "뭔가 달아나는 소리가 들리는 듯 하다.", "날 공격하던 그 녀석들인가?");
						} else {
							showDialogs(1500, "안쪽은 너무 어두워 보지는 못했지만 무엇인가에 공격당해 황급히 물러났다.",
									"휴대폰이라도 있으면 안쪽을 비출 수 있을 것 같은데...");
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
						showDialog("화분에 식물을 심었다.");
						label.repaint();
					} else {
						showDialog("뭔가 심을 수 있을 것 같다.");
					}
					return;
				}

				// 심은 식물에 물주기
				boolean plantedClicked = wallIndex == 0
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("PLANTED"));

				if (plantedClicked && gameState.isPlantPlanted() && !gameState.isPlantWatered()) {

					if (interactionManager.waterPlant(true)) {
						showDialogs(1500, "식물에 물을 주었다.", "반짝이던 무언가를 뱉어냈다.");
						label.repaint();
					} else {
						showDialog("입에 뭔가 있는거 같은데, 컵으로 물이라도 줘볼까?");
					}
					return;
				}

				// 세면대에서 물 받기
				if (wallIndex == 1 && InteractionConfig.isInside(e, InteractionConfig.getBounds("SINK"))) {

					if (interactionManager.fillCup(true)) {
						showDialog("컵에 물을 받았다.");
					} else {
						showDialog("세수라도 좀 할까...");
					}
					return;
				}

				// 스위치 손잡이 획득
				if (interactionManager.getSwitchHandle(
						wallIndex == 0 && InteractionConfig.isInside(e, InteractionConfig.getBounds("SWITCH")))) {
					showDialog("스위치 손잡이를 획득했다.");
					label.repaint();
					return;
				}

				if (wallIndex == 2 && InteractionConfig.isInside(e, InteractionConfig.getBounds("LIGHT_SWITCH"))) {

					// 손잡이가 설치되지 않은 경우
					if (!gameState.isLeverPlaced()) {

						if (interactionManager.placeLever(true)) {
							showDialog("스위치 손잡이를 스위치에 부착했다.");
							label.repaint();
						} else {
							showDialog("손잡이가 없네...? 씁...");
						}

						return;
					}

					// 손잡이가 설치된 경우: 조명 전환
					gameState.setLightsOff(!gameState.isLightsOff());

					showWall(currentwall);

					if (gameState.isLightsOff()) {
						showDialog("불이 꺼졌다.");
					} else {
						showDialog("불이 켜졌다.");
					}

					return;
				}

				// 액자 확대
				if (wallIndex == 2 && InteractionConfig.isInside(e, PICTURE_BOUNDS)) {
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
							showDialogs(1500, "흠집까지 똑같아…", "설마 정말로 이 문으로 들어왔던 건가?");
							return;
						}
						showDialog("문이 잠겨 있다. 열쇠가 필요할 것 같다.");

					} else if (interactionManager.openDoor(true, keyPanel.getDepths())) {
						showDialog("철컥. 문이 열렸다. 문을 눌러 들어가자.");
						return;
					} else {
						showDialog("열쇠가 맞지 않는다. 홈의 모양이 다른 것 같다.");
						return;
					}

					return;
				}

				// 숨겨진 회로 발견
				if (wallIndex == 3 && dark && !gameState.isCircuitRevealed()
						&& InteractionConfig.isInside(e, InteractionConfig.getBounds("CIRCUIT_HINT"))) {

					gameState.setCircuitRevealed(true);
					showDialog("벽에 숨겨진 회로 기판을 발견했다.");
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
						showDialog("금고 안에는 더 이상 아무것도 없다.");
					} else if (gameState.isCircuitCombined()) {
						openSafePanel();
					} else {
						showDialog("전원이 들어오지 않는 것 같다.");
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

		g.drawImage(backImage.getImage(),
				(int) (width * InteractionConfig.BACK_X_MIN),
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
	private final JLabel endingLabel = new JLabel() {
		@Override
		protected void paintComponent(Graphics g) {
			super.paintComponent(g);
			g.drawImage(ending.getImage(), 0, 0, getWidth(), getHeight(), this);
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

					showDialog("식물을 뜯어냈다.");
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
					showDialogs(1500, "실종자의 마지막 행적이 확인된 곳이 여기인가…", "뭐라도 발견할 수 있으면 좋겠는데.", "......?",
							"이 문 뭔가 익숙한데? 왜지?");
				}
			});
		}

		if (!gameState.isIntro2Shown() && index == 0) {
			gameState.setIntro2Shown(true);
			showDialogs(1500, "잠깐만.", "내가 들어온 문은 어디 가고 웬 거울이 여기…?", "분명 이쪽으로 들어왔는데...");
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

	// 대사 출력
	public void showDialog(String message) {

		if (dialoguePopup != null) {
			dialoguePopup.setVisible(false);
		}

		dialoguePopup = new JPopupMenu();
		dialoguePopup.setOpaque(false);
		dialoguePopup.setBorder(null);
		dialoguePopup.setBackground(new Color(0, 0, 0, 0));
		dialoguePopup.setLightWeightPopupEnabled(true);
		dialoguePopup.setBorderPainted(false);

		JLabel text = new JLabel(message);
		text.setOpaque(true);
		text.setBackground(Color.BLACK);
		text.setForeground(Color.WHITE);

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

		final int[] index = { 0 };
		showDialog(messages[index[0]++]);

		dialogueTimer = new Timer(delay, null);

		dialogueTimer.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {

				if (index[0] < messages.length) {
					showDialog(messages[index[0]++]);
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
