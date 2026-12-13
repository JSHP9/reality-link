package kr.realitylink.ui;

import java.awt.event.MouseEvent;

public class InteractionConfig {
	// 벽 이동 버튼
	public static final double NEXT_WALL_X_MAX = 0.95;
	public static final double PRVIOUS_WALL_X_MAX = 0.05;

	// 환풍구 나가기 버튼
	public static final double VENT_EXIT_Y_MIN = 0.88;

	// 거울
	public static final double MIRROR_X_MIN = 0.37;
	public static final double MIRROR_X_MAX = 0.56;

	public static final double MIRROR_Y_MIN = 0.16;
	public static final double MIRROR_Y_MAX = 0.66;

	// 사다리(획득 시)
	public static final double LADDER_PICKUP_X_MIN = 0.66;
	public static final double LADDER_PICKUP_X_MAX = 0.87;

	public static final double LADDER_PICKUP_Y_MIN = 0.39;
	public static final double LADDER_PICKUP_Y_MAX = 1.00;

	// 사다리(설치 시)
	public static final double LADDER_PLACED_X_MIN = 0.64;
	public static final double LADDER_PLACED_X_MAX = 0.85;

	public static final double LADDER_PLACED_Y_MIN = 0.39;
	public static final double LADDER_PLACED_Y_MAX = 1.00;

	// 환풍구
	public static final double VENT_X_MIN = 0.66;
	public static final double VENT_X_MAX = 0.87;

	public static final double VENT_Y_MIN = 0.08;
	public static final double VENT_Y_MAX = 0.42;

	// 위쪽 케이블 타이
	public static final double TIE_UP_X_MIN = 0.64;
	public static final double TIE_UP_X_MAX = 0.88;

	public static final double TIE_UP_Y_MIN = 0.11;
	public static final double TIE_UP_Y_MAX = 0.18;

	// 아래쪽 케이블 타이
	public static final double TIE_LOW_X_MIN = 0.64;
	public static final double TIE_LOW_X_MAX = 0.88;

	public static final double TIE_LOW_Y_MIN = 0.29;
	public static final double TIE_LOW_Y_MAX = 0.36;

	// 환풍구 - 식물
	public static final double PLANT_X_MIN = 0.10;
	public static final double PLANT_X_MAX = 0.51;

	public static final double PLANT_Y_MIN = 0.02;
	public static final double PLANT_Y_MAX = 0.56;

	// 화분
	public static final double POT_X_MIN = 0.125;
	public static final double POT_X_MAX = 0.255;
	
	public static final double POT_Y_MIN = 0.49;
	public static final double POT_Y_MAX = 0.65;

	// 화분 - 식물
	public static final double PLANTED_X_MIN = 0.14;
	public static final double PLANTED_X_MAX = 0.25;
	
	public static final double PLANTED_Y_MIN = 0.22;
	public static final double PLANTED_Y_MAX = 0.53;
	
	//세면대
	public static final double SINK_X_MIN = 0.59;
	public static final double SINK_X_MAX = 0.83;
	
	public static final double SINK_Y_MIN = 0.66;
	public static final double SINK_Y_MAX = 0.99;
	
	// 식물이 뱉은 스위치 손잡이
	public static final double SWITCH_X_MIN = 0.32;
	public static final double SWITCH_X_MAX = 0.40;
	
	public static final double SWITCH_Y_MIN = 0.82;
	public static final double SWITCH_Y_MAX = 0.92;
	
	// 스위치
	public static final double LIGHT_SWITCH_X_MIN = 0.435;
	public static final double LIGHT_SWITCH_X_MAX = 0.512;
	
	public static final double LIGHT_SWITCH_Y_MIN = 0.429;
	public static final double LIGHT_SWITCH_Y_MAX = 0.721;
	
	// 문
	public static final double DOOR_X_MIN = 0.548;
	public static final double DOOR_X_MAX = 0.827;

	public static final double DOOR_Y_MIN = 0.243;
	public static final double DOOR_Y_MAX = 0.991;
	
	// 열쇠 홈
	private static final double KEY_GROOVE_WIDTH = 37.0 / 418;
	
	private static final double[] KEY_GROOVE_X = {
		    171.0 / 418,
		    217.0 / 418,
		    263.0 / 418,
		    310.0 / 418
		};
	
	private static final double KEY_GROOVE_Y_MIN = 0.28;
	private static final double KEY_GROOVE_Y_MAX = 0.63;
	
	// 새어나오는 빛 (전기 패널)
	public static final double CIRCUIT_HINT_X_MIN = 0.44;
	public static final double CIRCUIT_HINT_X_MAX = 0.52;
	public static final double CIRCUIT_HINT_Y_MIN = 0.30;
	public static final double CIRCUIT_HINT_Y_MAX = 0.44;
	
	// 전기 패널
	public static final double CIRCUIT_X_MIN = 0.412;
	public static final double CIRCUIT_X_MAX = 0.547;
	public static final double CIRCUIT_Y_MIN = 0.224;
	public static final double CIRCUIT_Y_MAX = 0.524;
	
	// 금고
	public static final double SAFE_X_MIN = 0.163;
	public static final double SAFE_X_MAX = 0.401;
	public static final double SAFE_Y_MIN = 0.662;
	public static final double SAFE_Y_MAX = 0.991;
	
	// 금고 원본 이미지 크기
	public static final double SAFE_IMAGE_WIDTH = 660.0;
	public static final double SAFE_IMAGE_HEIGHT = 784.0;

	// 열린 금고 원본 이미지 크기
	public static final double SAFE_OPENED_WIDTH = 1032.0;
	public static final double SAFE_OPENED_HEIGHT = 941.0;

	// 금고 디스플레이
	public static final double SAFE_DISPLAY_X_MIN = 143.0 / SAFE_IMAGE_WIDTH;
	public static final double SAFE_DISPLAY_X_MAX = 511.0 / SAFE_IMAGE_WIDTH;
	public static final double SAFE_DISPLAY_Y_MIN = 125.0 / SAFE_IMAGE_HEIGHT;
	public static final double SAFE_DISPLAY_Y_MAX = 272.0 / SAFE_IMAGE_HEIGHT;

	// 금고 키패드 버튼
	private static final double[] SAFE_BUTTON_X = {
	    143.0 / SAFE_IMAGE_WIDTH,
	    252.0 / SAFE_IMAGE_WIDTH,
	    361.0 / SAFE_IMAGE_WIDTH
	};

	private static final double[] SAFE_BUTTON_Y = {
	    306.0 / SAFE_IMAGE_HEIGHT,
	    412.0 / SAFE_IMAGE_HEIGHT,
	    518.0 / SAFE_IMAGE_HEIGHT,
	    625.0 / SAFE_IMAGE_HEIGHT
	};

	private static final double SAFE_BUTTON_WIDTH = 104.0 / SAFE_IMAGE_WIDTH;
	private static final double SAFE_BUTTON_HEIGHT = 102.0 / SAFE_IMAGE_HEIGHT;

	// 금고 내부 열쇠
	public static final double SAFE_KEY_X_MIN = 0.48;
	public static final double SAFE_KEY_X_MAX = 0.80;
	public static final double SAFE_KEY_Y_MIN = 0.55;
	public static final double SAFE_KEY_Y_MAX = 0.75;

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
