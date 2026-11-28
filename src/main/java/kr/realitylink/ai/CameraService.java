
package kr.realitylink.ai;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;

import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

// OpenCV 카메라 영상 관리
public final class CameraService {

    private Thread cameraThread;
    private volatile boolean stopRequested; // 카메라 종료 요청
    private volatile BufferedImage latest; // 최신 카메라 영상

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
            VideoCapture capture = null;
            Mat mat = null;

            try {
                // OpenCV 라이브러리 불러오기
                nu.pattern.OpenCV.loadLocally();

                capture = new VideoCapture();
                mat = new Mat();

                // 카메라 연결
                if (!capture.open(index, backend))
                    return;

                // 카메라 해상도 설정
                capture.set(Videoio.CAP_PROP_FRAME_WIDTH, 640);
                capture.set(Videoio.CAP_PROP_FRAME_HEIGHT, 480);

                // 최신 영상 저장
                while (!stopRequested) {
                    if (!capture.read(mat) || mat.empty())
                        break;

                    latest = toImage(mat);
                }

            } finally {
                // 카메라 및 이미지 자원 해제
                if (mat != null) mat.release();
                if (capture != null) capture.release();

                latest = null;
                finished.run();
            }
        });

        cameraThread.setDaemon(true);
        cameraThread.start();
    }

    // 카메라 종료 요청
    public void stop() {
        stopRequested = true;
    }

    // OpenCV 이미지를 Java 이미지로 변환
    private static BufferedImage toImage(Mat mat) {
        BufferedImage image = new BufferedImage(
            mat.cols(), mat.rows(), BufferedImage.TYPE_3BYTE_BGR);

        byte[] data = ((DataBufferByte)
            image.getRaster().getDataBuffer()).getData();

        mat.get(0, 0, data);

        return image;
    }
}
