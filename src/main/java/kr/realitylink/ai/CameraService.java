package kr.realitylink.ai;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import org.opencv.core.Mat;
import org.opencv.videoio.VideoCapture;
import org.opencv.videoio.Videoio;

// 카메라 영상 관리
public class CameraService {

    private Thread cameraThread;
    private volatile boolean stopRequested;
    private volatile BufferedImage latest;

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

            nu.pattern.OpenCV.loadLocally();

            VideoCapture capture = new VideoCapture();
            Mat mat = new Mat();

            try {
                if (!capture.open(index, backend))
                    return;

                capture.set(Videoio.CAP_PROP_FRAME_WIDTH, 640);
                capture.set(Videoio.CAP_PROP_FRAME_HEIGHT, 480);

                // 카메라 영상 읽기
                while (!stopRequested) {
                    if (!capture.read(mat) || mat.empty())
                        break;

                    latest = toImage(mat);
                }

            } finally {
                // 카메라 자원 해제
                mat.release();
                capture.release();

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
    private BufferedImage toImage(Mat mat) {

        BufferedImage image = new BufferedImage(
            mat.cols(), mat.rows(), BufferedImage.TYPE_3BYTE_BGR);

        DataBufferByte buffer =
            (DataBufferByte) image.getRaster().getDataBuffer();

        byte[] data = buffer.getData();
        mat.get(0, 0, data);

        return image;
    }
}
