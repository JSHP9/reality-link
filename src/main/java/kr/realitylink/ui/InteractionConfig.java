package kr.realitylink.ui;

import java.awt.Component;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;

public class InteractionConfig {
	// 벽 이동 버튼
	public static final double NEXT_WALL_X_MAX = 0.95;
	public static final double PRVIOUS_WALL_X_MAX = 0.05;

	// 환풍구 나가기 버튼
	public static final double VENT_EXIT_Y_MIN = 0.88;

	// 거울
	public static final double MIRROR_X_MIN = 0.33083333;
	public static final double MIRROR_X_MAX = 0.56333333;

	public static final double MIRROR_Y_MIN = 0.09516129;
	public static final double MIRROR_Y_MAX = 0.88387097;

	// 사다리(획득 시)
	public static final double LADDER_PICKUP_X_MIN = 0.72333333;
	public static final double LADDER_PICKUP_X_MAX = 0.84000000;

	public static final double LADDER_PICKUP_Y_MIN = 0.39032258;
	public static final double LADDER_PICKUP_Y_MAX = 0.90806452;

	// 사다리(설치 시)
	public static final double LADDER_PLACED_X_MIN = 0.72333333;
	public static final double LADDER_PLACED_X_MAX = 0.84000000;

	public static final double LADDER_PLACED_Y_MIN = 0.40967742;
	public static final double LADDER_PLACED_Y_MAX = 0.92741935;

	// 환풍구
	public static final double VENT_X_MIN = 0.67666667;
	public static final double VENT_X_MAX = 0.88666667;

	public static final double VENT_Y_MIN = 0.11290323;
	public static final double VENT_Y_MAX = 0.40322581;

	// 위쪽 케이블 타이
	public static final double TIE_UP_X_MIN = 0.66416667;
	public static final double TIE_UP_X_MAX = 0.89916667;

	public static final double TIE_UP_Y_MIN = 0.15645161;
	public static final double TIE_UP_Y_MAX = 0.19193548;

	// 아래쪽 케이블 타이
	public static final double TIE_LOW_X_MIN = 0.66416667;
	public static final double TIE_LOW_X_MAX = 0.89916667;

	public static final double TIE_LOW_Y_MIN = 0.32096774;
	public static final double TIE_LOW_Y_MAX = 0.35645161;

	// 환풍구 - 식물
	public static final double PLANT_X_MIN = 0.10833333;
	public static final double PLANT_X_MAX = 0.42500000;

	public static final double PLANT_Y_MIN = 0.14032258;
	public static final double PLANT_Y_MAX = 0.79354839;

	// 화분
	public static final double POT_X_MIN = 0.14250000;
	public static final double POT_X_MAX = 0.25916667;
	
	public static final double POT_Y_MIN = 0.43064516;
	public static final double POT_Y_MAX = 0.58870968;

	// 화분 - 식물
	public static final double PLANTED_X_MIN = 0.11750000;
	public static final double PLANTED_X_MAX = 0.28416667;
	
	public static final double PLANTED_Y_MIN = 0.14838710;
	public static final double PLANTED_Y_MAX = 0.45806452;
	
	//세면대
	public static final double SINK_X_MIN = 0.61083333;
	public static final double SINK_X_MAX = 0.83916667;
	
	public static final double SINK_Y_MIN = 0.47419355;
	public static final double SINK_Y_MAX = 0.89516129;
	
	// 식물이 뱉은 스위치 손잡이
	public static final double SWITCH_X_MIN = 0.31250000;
	public static final double SWITCH_X_MAX = 0.39916667;
	
	public static final double SWITCH_Y_MIN = 0.87258065;
	public static final double SWITCH_Y_MAX = 0.97258065;
	
	// 스위치
	public static final double LIGHT_SWITCH_X_MIN = 0.43333333;
	public static final double LIGHT_SWITCH_X_MAX = 0.48333333;
	
	public static final double LIGHT_SWITCH_Y_MIN = 0.42096774;
	public static final double LIGHT_SWITCH_Y_MAX = 0.58709677;
	
	// 3번 벽 액자
	public static final double PICTURE_X_MIN = 140.0 / 1200;
	public static final double PICTURE_X_MAX = 441.0 / 1200;
	public static final double PICTURE_Y_MIN = 149.0 / 620;
	public static final double PICTURE_Y_MAX = 342.0 / 620;

	// 문
	public static final double DOOR_X_MIN = 0.57750000;
	public static final double DOOR_X_MAX = 0.77916667;

	public static final double DOOR_Y_MIN = 0.10322581;
	public static final double DOOR_Y_MAX = 0.86612903;
	
	// 열쇠 홈
	public static final double KEY_GROOVE_WIDTH = 37.0 / 418;
	
	private static final double[] KEY_GROOVE_X = {
		    171.0 / 418,
		    217.0 / 418,
		    263.0 / 418,
		    310.0 / 418
		};
	
	private static final double KEY_GROOVE_Y_MIN = 0.28;
	private static final double KEY_GROOVE_Y_MAX = 0.63;
	
	// 새어나오는 빛 (전기 패널)
	public static final double CIRCUIT_HINT_X_MIN = 0.44250000;
	public static final double CIRCUIT_HINT_X_MAX = 0.52333333;
	public static final double CIRCUIT_HINT_Y_MIN = 0.40806452;
	public static final double CIRCUIT_HINT_Y_MAX = 0.54193548;
	
	// 전기 패널
	public static final double CIRCUIT_X_MIN = 0.43000000;
	public static final double CIRCUIT_X_MAX = 0.53500000;
	public static final double CIRCUIT_Y_MIN = 0.36451613;
	public static final double CIRCUIT_Y_MAX = 0.58387097;
	
	// 금고
	public static final double SAFE_X_MIN = 0.20416667;
	public static final double SAFE_X_MAX = 0.34000000;
	public static final double SAFE_Y_MIN = 0.57258065;
	public static final double SAFE_Y_MAX = 0.88225806;
	
	// 금고 원본 이미지 크기
	public static final double SAFE_IMAGE_WIDTH = 1040.0;
	public static final double SAFE_IMAGE_HEIGHT = 840.0;

	// 열린 금고 원본 이미지 크기
	public static final double SAFE_OPENED_WIDTH = 1040.0;
	public static final double SAFE_OPENED_HEIGHT = 840.0;

	// 금고 디스플레이
	public static final double SAFE_DISPLAY_X_MIN = 357.0 / SAFE_IMAGE_WIDTH;
	public static final double SAFE_DISPLAY_X_MAX = 727.0 / SAFE_IMAGE_WIDTH;
	public static final double SAFE_DISPLAY_Y_MIN = 146.0 / SAFE_IMAGE_HEIGHT;
	public static final double SAFE_DISPLAY_Y_MAX = 276.0 / SAFE_IMAGE_HEIGHT;

	// 금고 키패드 버튼
	private static final double[] SAFE_BUTTON_X = {
	    370.0 / SAFE_IMAGE_WIDTH,
	    488.0 / SAFE_IMAGE_WIDTH,
	    606.0 / SAFE_IMAGE_WIDTH
	};

	private static final double[] SAFE_BUTTON_Y = {
	    294.0 / SAFE_IMAGE_HEIGHT,
	    402.0 / SAFE_IMAGE_HEIGHT,
	    510.0 / SAFE_IMAGE_HEIGHT,
	    618.0 / SAFE_IMAGE_HEIGHT
	};

	private static final double SAFE_BUTTON_WIDTH = 108.0 / SAFE_IMAGE_WIDTH;
	private static final double SAFE_BUTTON_HEIGHT = 100.0 / SAFE_IMAGE_HEIGHT;

	// 금고 내부 열쇠
	public static final double SAFE_KEY_X_MIN = 0.38461538;
	public static final double SAFE_KEY_X_MAX = 0.72115385;
	public static final double SAFE_KEY_Y_MIN = 0.57380952;
	public static final double SAFE_KEY_Y_MAX = 0.74761905;

	// 인벤토리 배경의 기준 크기와 슬롯 위치
	public static final int INVENTORY_WIDTH = 100;
	public static final int INVENTORY_HEIGHT = 560;
	private static final int FIRST_SLOT_CENTER_Y = 50;
	private static final double SLOT_GAP = 92.5;
	public static final int SLOT_SIZE = 50;

	// 아이템 팝업 사용 버튼
	public static final double ITEM_USE_X_MIN = 0.302;
	public static final double ITEM_USE_X_MAX = 0.608;
	public static final double ITEM_USE_Y_MIN = 0.773;
	public static final double ITEM_USE_Y_MAX = 0.932;

	// 회로판 양쪽 여백의 합
	private static final int CIRCUIT_MARGIN = 80;

	// 공용 돌아가기 버튼
	public static final double BACK_X_MIN = 0.92;
	public static final double BACK_X_MAX = 0.97;
	public static final double BACK_Y_MIN = 0.875;
	public static final double BACK_Y_MAX = 0.97;
	
	// 범위를 문자열로 반환하는 메서드
	public static double[] getBounds(String object) {
		try {
			return new double[] {
					InteractionConfig.class.getField(object + "_X_MIN").getDouble(null),
					InteractionConfig.class.getField(object + "_X_MAX").getDouble(null),
					InteractionConfig.class.getField(object + "_Y_MIN").getDouble(null),
					InteractionConfig.class.getField(object + "_Y_MAX").getDouble(null)
			};
		} catch (ReflectiveOperationException e) {
			// 찾을 수 없을 경우 에러 메세지
			throw new IllegalArgumentException("좌표를 찾을 수 없음: " + object, e);
		}
	}
	
	// 마우스가 범위내에 있는지 감지하는 메서드
	public static boolean isInside(MouseEvent e, double[] bounds) {
		int x = e.getX();
	    int y = e.getY();
	    int width = e.getComponent().getWidth();
	    int height = e.getComponent().getHeight();
	    
		return x >= width * bounds[0]
	            && x <= width * bounds[1]
	            && y >= height * bounds[2]
	            && y <= height * bounds[3];
	}
	
	// 인벤토리 크기에 맞춰 아이템을 표시하고 선택할 범위 계산
	public static Rectangle getInventorySlotBounds(int index, Component label) {
		double scaleX = (double) label.getWidth() / INVENTORY_WIDTH;
		double scaleY = (double) label.getHeight() / INVENTORY_HEIGHT;
		int size = (int) Math.round(SLOT_SIZE * Math.min(scaleX, scaleY));
		int x = (label.getWidth() - size) / 2;
		int y = (int) Math.round((FIRST_SLOT_CENTER_Y + index * SLOT_GAP) * scaleY - size / 2.0);
		return new Rectangle(x, y, size, size);
	}

	// 타일이 같은 크기로 나뉘도록 회로판을 화면 중앙에 배치
	public static Rectangle getCircuitBoardBounds(int width, int height, int gridSize) {
		int cellSize = Math.max(0, Math.min(width, height) - CIRCUIT_MARGIN) / gridSize;
		int size = cellSize * gridSize;
		return new Rectangle((width - size) / 2, (height - size) / 2, size, size);
	}

	// (index + 1)번 홈 범위를 반환하는 메서드
	public static double[] getKeyGrooveBounds(int index) {

	    return new double[] {
	        KEY_GROOVE_X[index],
	        KEY_GROOVE_X[index] + KEY_GROOVE_WIDTH,
	        KEY_GROOVE_Y_MIN,
	        KEY_GROOVE_Y_MAX
	    };
	}
	
	// index번 금고 키패드 버튼 범위를 반환하는 메서드
	public static double[] getSafeButtonBounds(int index) {

	    return new double[] {
	        SAFE_BUTTON_X[index % 3],
	        SAFE_BUTTON_X[index % 3] + SAFE_BUTTON_WIDTH,
	        SAFE_BUTTON_Y[index / 3],
	        SAFE_BUTTON_Y[index / 3] + SAFE_BUTTON_HEIGHT
	    };
	}
}
