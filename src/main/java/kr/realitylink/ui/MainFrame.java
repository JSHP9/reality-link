
package kr.realitylink.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.GraphicsDevice;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;

import javax.swing.ImageIcon;
import javax.swing.JFrame;
import javax.swing.JPanel;

import kr.realitylink.common.ItemAcquiredListener;
import kr.realitylink.common.ItemType;
import kr.realitylink.game.GameState;
import kr.realitylink.game.InteractionManager;
import kr.realitylink.mirror.MirrorView;
import kr.realitylink.mirror.MirrorScanner;

public class MainFrame extends JFrame {
    private MirrorScanner scanner;
    private InventoryPanel inventoryPanel;
    private GameState gameState;
    private InteractionManager interactionManager;
    private WallPanel wallPanel;

    public MainFrame() {
        setTitle("REALITY LINK");
        setIconImage(new ImageIcon(getClass().getResource("/assets/icon.png")).getImage());
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 인벤토리 및 게임 상태 초기화
        inventoryPanel = new InventoryPanel();
        gameState = new GameState();
        interactionManager = new InteractionManager(inventoryPanel, gameState);

        // 게임 화면 구성
        JPanel gamePanel = new JPanel(new BorderLayout());
        wallPanel = new WallPanel(this::openMirror, inventoryPanel, gameState, interactionManager);

        inventoryPanel.setOnKeyUse(new Runnable() {
            @Override
            public void run() {
                wallPanel.openKeyPanel();
            }
        });

        gamePanel.add(wallPanel, BorderLayout.CENTER);
        gamePanel.add(inventoryPanel, BorderLayout.EAST);

        // 프롤로그, 시작 화면, 게임 화면 전환
        CardLayout screenLayout = new CardLayout();
        JPanel screenPanel = new JPanel(screenLayout);

        ProloguePanel prologuePanel = new ProloguePanel(() -> {
            screenLayout.show(screenPanel, "start");
        });

        StartPanel startPanel = new StartPanel(() -> {
            wallPanel.showWall(2);
            screenLayout.show(screenPanel, "game");
        });

        screenPanel.add(prologuePanel, "prologue");
        screenPanel.add(startPanel, "start");
        screenPanel.add(gamePanel, "game");
        add(screenPanel, BorderLayout.CENTER);

        // 게임 실행 시 편지부터 표시
        screenLayout.show(screenPanel, "prologue");

        // 대사나 아이템 팝업이 떠 있어도 ESC로 게임 종료
        KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        KeyEventDispatcher exitOnEsc = e -> {
            if (isActive() && e.getID() == KeyEvent.KEY_PRESSED && e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                dispatchEvent(new WindowEvent(this, WindowEvent.WINDOW_CLOSING));
                return true;
            }
            return false;
        };
        keyboard.addKeyEventDispatcher(exitOnEsc);

        // 종료 시 전체 화면을 해제하고 AI 자원 정리
        GraphicsDevice screen = getGraphicsConfiguration().getDevice();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                keyboard.removeKeyEventDispatcher(exitOnEsc);
                screen.setFullScreenWindow(null);
                if (scanner != null) {
                    scanner.close();
                }
            }
        });

        // 제목 표시줄과 작업 표시줄 없이 전체 화면으로 시작
        screen.setFullScreenWindow(this);
    }

    private void openMirror() {
        // 게임에서 거울을 처음 열 때 생성
        if (scanner == null) {
            scanner = new MirrorScanner(Path.of("models", "mobilenetv2-12.onnx"));
        }

        // 기존 AI 거울 창 실행
        MirrorView view = new MirrorView(
            scanner,
            item -> interactionManager.getItem(true, item),
            () -> wallPanel.closeMirrorPanel()
        );

        wallPanel.openMirrorPanel(view);
    }
}
