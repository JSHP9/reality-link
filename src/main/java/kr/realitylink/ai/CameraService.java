package kr.realitylink.ai;

import java.awt.image.BufferedImage;
import org.opencv.core.Mat;
import org.opencv.highgui.HighGui;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;
import nu.pattern.OpenCV;

// 카메라 영상 관리
public class CameraService {

    private Thread cameraThread;
    private boolean stopRequested;
    private BufferedImage latest;

    public boolean isRunning() {
        return cameraThread != null && cameraThread.isAlive();
    }

    public BufferedImage latest() {
        return latest;
    }

    // 카메라 실행
    public void start(int index, int backend, Runnable finished) {
        if (isRunning())
            return;

        stopRequested = false;

        cameraThread = new Thread(() -> {
            // opencv 라이브러리 불러옴
            OpenCV.loadLocally();

            VideoCapture capture = new VideoCapture();
            Mat mat = new Mat(); // opencv 이미지 저장 객체

            try {
                if (!capture.open(index, backend))
                    return;

                capture.set(Videoio.CAP_PROP_FRAME_WIDTH, 640);
                capture.set(Videoio.CAP_PROP_FRAME_HEIGHT, 480);

                // 카메라 영상 읽기
                while (!stopRequested) {
                    if (!capture.read(mat) || mat.empty())
                        break;

                    // opencv 이미지를 java 이미지로 변환
                    latest = (BufferedImage) HighGui.toBufferedImage(mat);
                }

            } finally {
                // 카메라 해제
                mat.release();
                capture.release();
                latest = null;
                finished.run();
            }
        });

        cameraThread.start();
    }

    // 카메라 종료
    public void stop() {
        stopRequested = true;
    }
}
