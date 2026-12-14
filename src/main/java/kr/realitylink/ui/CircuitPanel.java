package kr.realitylink.ui;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;
import java.util.Queue;

import javax.swing.ImageIcon;
import javax.swing.JPanel;

import kr.realitylink.game.GameState;

public class CircuitPanel extends JPanel {

    // 전원이 들어오지 않은 타일과 전원이 들어온 타일 이미지
    private final Image[] tileImages = new Image[4];
    private final Image[] tilePoweredImages = new Image[4];

    // 전기 패널 뒤에 보이는 벽지
    private final ImageIcon background = new ImageIcon(
            getClass().getResource("/assets/room/circuit_background.png"));

    // 돌아가기 버튼 이미지
    private final ImageIcon backImage = new ImageIcon(
            getClass().getResource("/assets/objects/back.png"));

    // 타일 한 칸의 크기 및 회로 시작 좌표
    private int cellSize;
    private int startX;
    private int startY;

    // 이전 화면으로 돌아가기 위한 Runnable 및 게임 진행 상태
    private final Runnable onBack;
    private final GameState gameState;

    // 타일 종류
    private static final int STRAIGHT = 0;
    private static final int CORNER = 1;
    private static final int START = 2;
    private static final int END = 3;

    // 타일 연결 방향
    private static final int UP = 0;
    private static final int RIGHT = 1;
    private static final int DOWN = 2;
    private static final int LEFT = 3;

    // 타일 정보 데이터
    private final int[][] tileTypes = {
        {START,    STRAIGHT, CORNER,   CORNER,   STRAIGHT},
        {CORNER,   STRAIGHT, STRAIGHT, CORNER,   CORNER},
        {STRAIGHT, CORNER,   CORNER,   CORNER,   STRAIGHT},
        {CORNER,   CORNER,   STRAIGHT, STRAIGHT, CORNER},
        {STRAIGHT, CORNER,   STRAIGHT, CORNER,   END}
    };

    // 각 타일의 초기 회전 상태 (0~3, 시계 방향으로 90도씩 회전)
    private final int[][] rotations = {
        {0, 0, 3, 1, 2},
        {2, 1, 1, 3, 0},
        {1, 2, 3, 0, 1},
        {3, 0, 2, 1, 2},
        {0, 1, 3, 2, 0}
    };

    // 시작점에서 연결된 타일 기록 (점등 여부에도 사용)
    private boolean[][] visited;

    // 회로 연결 완료 여부
    private boolean solved = false;

    public CircuitPanel(Runnable onBack, GameState gameState) {

        this.onBack = onBack;
        this.gameState = gameState;

        // 전원이 들어오지 않은 타일 이미지 불러오기
        tileImages[STRAIGHT] = new ImageIcon(
                getClass().getResource("/assets/circuit/straight.png")).getImage();

        tileImages[CORNER] = new ImageIcon(
                getClass().getResource("/assets/circuit/corner.png")).getImage();

        tileImages[START] = new ImageIcon(
                getClass().getResource("/assets/circuit/start.png")).getImage();

        tileImages[END] = new ImageIcon(
                getClass().getResource("/assets/circuit/end.png")).getImage();

        // 전원이 들어온 타일 이미지 불러오기
        tilePoweredImages[STRAIGHT] = new ImageIcon(
                getClass().getResource("/assets/circuit/straight_on.png")).getImage();

        tilePoweredImages[CORNER] = new ImageIcon(
                getClass().getResource("/assets/circuit/corner_on.png")).getImage();

        tilePoweredImages[START] = new ImageIcon(
                getClass().getResource("/assets/circuit/start_on.png")).getImage();

        tilePoweredImages[END] = new ImageIcon(
                getClass().getResource("/assets/circuit/end_on.png")).getImage();

        // 회로 화면 클릭 감지
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleClick(e);
            }
        });

        // 최초 화면의 회로 연결 상태 확인
        isConnected();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int width = getWidth();
        int height = getHeight();

        g.drawImage(background.getImage(), 0, 0, width, height, this);

        // 가로, 세로 중 짧은 쪽을 기준으로 타일 크기 계산 (여백 80px)
        cellSize = (Math.min(width, height) - 80) / 5;

        // 패널 크기가 너무 작은 경우 출력하지 않음
        if (cellSize <= 0) {
            return;
        }

        // 회로를 화면 중앙에 배치
        startX = (width - cellSize * 5) / 2;
        startY = (height - cellSize * 5) / 2;

        // 회로 타일 25개 출력
        for (int row = 0; row < tileTypes.length; row++) {
            for (int col = 0; col < tileTypes[row].length; col++) {

                // 행과 열을 기준으로 타일 출력 좌표 계산
                int x = startX + col * cellSize;
                int y = startY + row * cellSize;

                int type = tileTypes[row][col];
                int rotation = rotations[row][col];

                // 다른 타일에 회전이 적용되지 않도록 Graphics 복사
                Graphics2D g2 = (Graphics2D) g.create();

                // 타일 회전
                if (type != START && type != END) {
                    g2.rotate(
                            Math.toRadians(rotation * 90),
                            x + cellSize / 2.0,
                            y + cellSize / 2.0
                    );
                }

                // 회로 연결 상태에 따른 이미지 출력
                if (visited[row][col]) {
                    g2.drawImage(tilePoweredImages[type],
                            x, y, cellSize, cellSize, this);
                } else {
                    g2.drawImage(tileImages[type],
                            x, y, cellSize, cellSize, this);
                }

                // 복사한 Graphics 해제
                g2.dispose();

                // 타일 테두리
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, cellSize, cellSize);
            }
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

    // 해당 타일이 지정한 방향으로 연결되어 있는지 확인
    private boolean hasConnection(int row, int col, int direction) {

        int type = tileTypes[row][col];
        int rotation = rotations[row][col];

        // 회전된 방향을 타일의 기본 방향으로 환산
        int originalDir = (direction - rotation + 4) % 4;

        switch (type) {

            // 직선 타일 (위, 아래 연결)
            case STRAIGHT:
                return originalDir == UP || originalDir == DOWN;

            // 꺾인 타일 (위, 오른쪽 연결)
            case CORNER:
                return originalDir == UP || originalDir == RIGHT;

            // 시작점 (오른쪽 고정)
            case START:
                return direction == RIGHT;

            // 끝점 (왼쪽 고정)
            case END:
                return direction == LEFT;

            default:
                return false;
        }
    }

    // 현재 타일과 인접한 타일의 연결 여부 확인
    private boolean canConnect(int row, int col, int direction) {

        // 연결 방향에 따른 다음 타일 좌표 계산
        int nextRow = row;
        int nextCol = col;

        if (direction == UP) {
            nextRow--;
        } else if (direction == RIGHT) {
            nextCol++;
        } else if (direction == DOWN) {
            nextRow++;
        } else if (direction == LEFT) {
            nextCol--;
        } else {
            return false;
        }

        // 다음 타일이 회로 범위를 벗어난 경우
        if (nextRow < 0 || nextRow >= tileTypes.length ||
                nextCol < 0 || nextCol >= tileTypes[0].length) {
            return false;
        }

        // 인접한 타일에서 현재 타일을 바라보는 방향
        int opposite = (direction + 2) % 4;

        // 양쪽 타일의 연결 방향이 서로 맞아야 연결 가능
        return hasConnection(row, col, direction)
                && hasConnection(nextRow, nextCol, opposite);
    }

    // 시작점에서 끝점까지 연결되어 있는지 확인 (BFS)
    private boolean isConnected() {

        // 이전 연결 기록 초기화
        visited = new boolean[tileTypes.length][tileTypes[0].length];

        // 연결된 타일을 순서대로 탐색하기 위한 큐
        Queue<int[]> queue = new ArrayDeque<>();

        // 시작점(0, 0)을 큐에 추가하고 방문 처리
        queue.offer(new int[] {0, 0});
        visited[0][0] = true;

        // 더 이상 탐색할 타일이 없을 때까지 반복
        while (!queue.isEmpty()) {

            // 큐에서 탐색할 타일 하나 꺼내기
            int[] current = queue.poll();

            int row = current[0];
            int col = current[1];

            // 끝점까지 연결된 경우 성공
            if (tileTypes[row][col] == END) {
                return true;
            }

            // 현재 타일의 상하좌우 연결 확인
            for (int direction = 0; direction < 4; direction++) {

                // 연결되지 않은 방향은 건너뜀
                if (!canConnect(row, col, direction)) {
                    continue;
                }

                // 연결된 다음 타일의 좌표 계산
                int nextRow = row;
                int nextCol = col;

                if (direction == UP) {
                    nextRow--;
                } else if (direction == RIGHT) {
                    nextCol++;
                } else if (direction == DOWN) {
                    nextRow++;
                } else if (direction == LEFT) {
                    nextCol--;
                }

                // 이미 탐색한 타일은 다시 탐색하지 않음
                if (visited[nextRow][nextCol]) {
                    continue;
                }

                // 다음 타일 방문 처리 및 큐에 추가
                visited[nextRow][nextCol] = true;
                queue.offer(new int[] {nextRow, nextCol});
            }
        }

        // 끝점에 도달하지 못한 경우 실패
        return false;
    }

    // 타일 회전 및 회로 연결 상태 갱신
    private void rotateTile(int row, int col) {

        // 회로 연결 완료 이후에는 회전 불가
        if (solved) {
            return;
        }

        // 시작점과 끝점은 회전 불가
        if (tileTypes[row][col] == START ||
                tileTypes[row][col] == END) {
            return;
        }

        // 시계 방향으로 90도 회전 (3 다음에는 0으로 돌아감)
        rotations[row][col] = (rotations[row][col] + 1) % 4;

        System.out.println("회전 좌표: " + row + ", " + col);
        System.out.println("회전 상태: " + rotations[row][col]);

        // 회전 이후 연결 상태 확인
        boolean connected = isConnected();

        System.out.println("회로 연결 여부: " + connected);

        // 끝점까지 연결된 경우 금고 전원 활성화
        if (isConnected()) {
            solved = true;
            gameState.setCircuitCombined(true);
        }

        // 변경된 회전 및 점등 상태 출력
        repaint();
    }

    // 마우스 클릭 위치에 따른 상호작용 처리
    private void handleClick(MouseEvent e) {

        int x = e.getX();
        int y = e.getY();

        // 돌아가기 버튼 클릭 검사
        if (InteractionConfig.isInside(e,
                InteractionConfig.getBounds("BACK"))) {

            if (onBack != null) {
                onBack.run();
            }

            return;
        }

        // 회로 영역 클릭 검사
        if (cellSize <= 0 ||
                x < startX || x >= startX + cellSize * 5 ||
                y < startY || y >= startY + cellSize * 5) {
            return;
        }

        // 클릭한 좌표를 타일의 행과 열로 변환
        int row = (y - startY) / cellSize;
        int col = (x - startX) / cellSize;

        rotateTile(row, col);
    }
}