
import contextlib
import sys
from pathlib import Path
import cv2
import numpy as np
from ultralytics import YOLO, settings


PROJECT_DIR = Path(__file__).resolve().parent
MODEL_PATH = PROJECT_DIR / "yolov8s.pt"

TARGET_CLASSES = [41, 67, 73, 76]  # 컵, 휴대폰, 책, 가위
CONFIDENCE = 0.25


def detect(image_path, model_path):

    # 이미지 파일 읽기
    frame = cv2.imdecode(
        np.frombuffer(image_path.read_bytes(), dtype=np.uint8),
        cv2.IMREAD_COLOR
    )

    # YOLO로 물체 최대 1개 탐지
    model = YOLO(str(model_path))
    results = model.predict(
        source=frame,
        conf=CONFIDENCE,
        classes=TARGET_CLASSES,
        max_det=1,
        device="cpu",
        verbose=False
    )

    # 인식한 물체가 없으면 -1 반환
    if len(results[0].boxes) == 0:
        return -1

    # 인식한 물체의 클래스 번호 반환
    box = results[0].boxes[0]
    return int(box.cls.item())


if __name__ == "__main__":

    # Java가 전달한 이미지 경로와 모델 경로
    image_path = Path(sys.argv[1])
    model_path = Path(sys.argv[2]) if len(sys.argv) == 3 else MODEL_PATH

    # YOLO 실행 로그가 탐지 결과에 섞이지 않도록 처리
    with contextlib.redirect_stdout(sys.stderr):
        settings.update({"sync": False})
        class_id = detect(image_path, model_path)

    # 탐지 결과를 Java에 전달
    print(class_id)
